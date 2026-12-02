package com.camperscrub.skillcraft.command;

import com.camperscrub.skillcraft.config.ConfigSync;
import com.camperscrub.skillcraft.SkillCraft;
import com.camperscrub.skillcraft.data.PlayerSkills;
import com.camperscrub.skillcraft.feedback.SkillStyle;
import com.camperscrub.skillcraft.feedback.TreeMessages;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.BuyResult;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.RespecResult;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import com.camperscrub.skillcraft.tree.TreeService;
import com.camperscrub.skillcraft.xp.XpAward;
import com.camperscrub.skillcraft.xp.XpCurve;
import com.camperscrub.skillcraft.xp.XpService;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/** /skillcraft: operator-only commands for testing, including buying tree nodes until the tree screen exists. */
public final class SkillCraftCommand {

    private static final DynamicCommandExceptionType UNKNOWN_SKILL =
            new DynamicCommandExceptionType(id -> Component.literal("Unknown skill: " + id));

    private final XpService xpService;
    private final XpCurve curve;
    private final TreeService trees;

    public SkillCraftCommand(XpService xpService, XpCurve curve, TreeService trees) {
        this.xpService = xpService;
        this.curve = curve;
        this.trees = trees;
    }

    public void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> dispatcher.register(
                literal("skillcraft")
                        .requires(PermissionPredicates.require(SkillCraft.id("command/debug"), PermissionLevel.GAMEMASTERS))
                        .then(literal("show").executes(this::show))
                        .then(literal("reload").executes(this::reload))
                        .then(literal("addxp")
                                .then(argument("skill", StringArgumentType.word()).suggests(this::suggestSkills)
                                        .then(argument("amount", LongArgumentType.longArg(0)).executes(this::addXp))))
                        .then(literal("setlevel")
                                .then(argument("skill", StringArgumentType.word()).suggests(this::suggestSkills)
                                        .then(argument("level", IntegerArgumentType.integer(0, curve.maxLevel()))
                                                .executes(this::setLevel))))
                        .then(literal("tree")
                                .then(argument("skill", StringArgumentType.word()).suggests(this::suggestSkills)
                                        .executes(this::showTree)
                                        .then(literal("buy")
                                                .then(argument("node", StringArgumentType.word())
                                                        .suggests(this::suggestNodes).executes(this::buyNode)))
                                        .then(literal("toggle")
                                                .then(argument("node", StringArgumentType.word())
                                                        .suggests(this::suggestSwitchable).executes(this::toggleNode)))
                                        .then(literal("respec").executes(this::respec))))));
    }

    private int show(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        PlayerSkills skills = xpService.skillsOf(player);
        for (Skill skill : Skill.values()) {
            long xp = skills.xp(skill);
            int level = curve.levelForXp(xp);
            context.getSource().sendSuccess(() -> Component.translatable(skill.translationKey())
                    .append(": level " + level + " (" + xp + " XP)"), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private int addXp(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Skill skill = skillArgument(context);
        long amount = LongArgumentType.getLong(context, "amount");

        XpAward award = xpService.award(player, skill, amount);
        context.getSource().sendSuccess(() -> Component.translatable(skill.translationKey())
                .append(" +" + award.gained() + " XP (now level " + award.newLevel() + ")"), false);
        return Command.SINGLE_SUCCESS;
    }

    private int setLevel(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Skill skill = skillArgument(context);
        int level = IntegerArgumentType.getInteger(context, "level");

        long target = curve.totalXpForLevel(level);
        long current = xpService.skillsOf(player).xp(skill);
        if (target >= current) {
            xpService.award(player, skill, target - current); // going up: behaves like real XP gain
        } else {
            xpService.setTotalXp(player, skill, target);      // going down: just set it
        }
        context.getSource().sendSuccess(() -> Component.translatable(skill.translationKey())
                .append(" set to level " + level), false);
        return Command.SINGLE_SUCCESS;
    }

    /** Lists every node with its rank, then the milestone track, then the unspent points. */
    private int showTree(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Skill skill = skillArgument(context);
        SkillTree tree = SkillTrees.of(skill);
        int level = trees.level(player, skill);

        context.getSource().sendSuccess(() -> SkillStyle.name(skill).append(" tree"), false);
        for (TreeNode node : tree.nodes()) {
            int rank = trees.rank(player, skill, node.id());
            String line = "  %s · %s %d/%d (level %d, %d × %d)".formatted(node.branch(), node.id(), rank,
                    node.maxRank(), node.minLevel(), node.maxRank(), node.costPerRank());
            ChatFormatting colour = rank == node.maxRank() ? ChatFormatting.GREEN
                    : rank > 0 ? ChatFormatting.YELLOW : ChatFormatting.GRAY;
            context.getSource().sendSuccess(() -> Component.literal(line).withStyle(colour), false);
        }
        for (Capstone capstone : tree.capstones()) {
            boolean unlocked = capstone.unlockedAt(level);
            context.getSource().sendSuccess(() -> Component.literal("  ✦ ")
                    .append(TreeMessages.nodeName(tree, capstone.id()))
                    .append(" (level " + capstone.level() + ")")
                    .withStyle(unlocked ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY), false);
        }
        int available = trees.pointsAvailable(player, skill);
        int spent = trees.pointsSpent(player, skill);
        context.getSource().sendSuccess(() -> Component.literal(
                "Points: %d unspent, %d spent of %d".formatted(available, spent, tree.totalCost())), false);
        return Command.SINGLE_SUCCESS;
    }

    private int buyNode(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Skill skill = skillArgument(context);
        String nodeId = StringArgumentType.getString(context, "node");

        BuyResult result = trees.buy(player, skill, nodeId);
        Component message = TreeMessages.buy(trees, player, skill, nodeId, result);
        if (result.ok()) {
            context.getSource().sendSuccess(() -> message, false);
            return Command.SINGLE_SUCCESS;
        }
        context.getSource().sendFailure(message);
        return 0;
    }

    private int toggleNode(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Skill skill = skillArgument(context);
        String nodeId = StringArgumentType.getString(context, "node");

        Optional<Boolean> on = trees.toggle(player, skill, nodeId);
        Component message = TreeMessages.toggle(skill, nodeId, on);
        if (on.isPresent()) {
            context.getSource().sendSuccess(() -> message, false);
            return Command.SINGLE_SUCCESS;
        }
        context.getSource().sendFailure(message);
        return 0;
    }

    private int respec(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        Skill skill = skillArgument(context);

        int refunded = trees.pointsSpent(player, skill);
        RespecResult result = trees.respec(player, skill);
        Component message = TreeMessages.respec(skill, result, refunded);
        if (result.ok()) {
            context.getSource().sendSuccess(() -> message, false);
            return Command.SINGLE_SUCCESS;
        }
        context.getSource().sendFailure(message);
        return 0;
    }

    /** Suggests the node ids of the skill typed before it; nothing if that isn't a skill yet. */
    private CompletableFuture<Suggestions> suggestNodes(CommandContext<CommandSourceStack> context,
                                                        SuggestionsBuilder builder) {
        String id = StringArgumentType.getString(context, "skill");
        return Skill.byId(id)
                .map(skill -> SharedSuggestionProvider.suggest(
                        SkillTrees.of(skill).nodes().stream().map(TreeNode::id), builder))
                .orElseGet(builder::buildFuture);
    }

    /** Suggests the nodes of the typed skill that can be switched off and on. */
    private CompletableFuture<Suggestions> suggestSwitchable(CommandContext<CommandSourceStack> context,
                                                             SuggestionsBuilder builder) {
        String id = StringArgumentType.getString(context, "skill");
        return Skill.byId(id)
                .map(skill -> SharedSuggestionProvider.suggest(SkillTrees.of(skill).nodes().stream()
                        .filter(TreeNode::switchable).map(TreeNode::id), builder))
                .orElseGet(builder::buildFuture);
    }

    private CompletableFuture<Suggestions> suggestSkills(CommandContext<CommandSourceStack> context,
                                                         SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(Arrays.stream(Skill.values()).map(Skill::id), builder);
    }

    private static Skill skillArgument(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String id = StringArgumentType.getString(context, "skill");
        return Skill.byId(id).orElseThrow(() -> UNKNOWN_SKILL.create(id));
    }

    /** Reads config/skillcraft.json again and sends it to every player. */
    private int reload(CommandContext<CommandSourceStack> context) {
        String problem = ConfigSync.reload(context.getSource().getServer());
        if (problem != null) {
            context.getSource().sendFailure(Component.literal("Couldn't read config/skillcraft.json, so the defaults are in use: " + problem));
            return 0;
        }
        context.getSource().sendSuccess(() -> Component.literal("Reloaded config/skillcraft.json"), true);
        return 1;
    }
}
