package com.camperscrub.skillcraft.client;

import com.camperscrub.skillcraft.data.PlayerTrees;
import com.camperscrub.skillcraft.data.SkillAttachments;
import com.camperscrub.skillcraft.network.UltimineStatePayload;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.mining.Ultimine;
import com.camperscrub.skillcraft.skill.mining.UltimineShape;
import com.camperscrub.skillcraft.skill.mining.VeinOutline;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/**
 * The client half of Ultimine: the chosen shape (kept for the whole session), the scroll wheel that
 * changes it while the key is held, the outline of the blocks that will break, and the HUD line.
 * Tells the server the key state, shape and face whenever they change. Client thread only.
 */
public final class UltimineClient {

    private static final int OUTLINE_COLOUR = 0xDDFFE066;
    private static final float LINE_WIDTH = 2f;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREY = 0xFFAAAAAA;

    private static UltimineClient instance;

    private UltimineShape shape = UltimineShape.SHAPELESS;
    private boolean held;
    private List<BlockPos> preview = List.of();
    private Set<VeinOutline.Edge> edges = Set.of();
    private int limit;
    /** What the server was last told, so it hears only about changes. */
    private UltimineStatePayload sent = new UltimineStatePayload(false, 0, 0);

    public UltimineClient() {
        instance = this;
    }

    /** Hooks the outline into the frame. */
    public void register() {
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
            for (VeinOutline.Edge edge : edges) {
                Gizmos.line(Vec3.atLowerCornerOf(edge.from()), Vec3.atLowerCornerOf(edge.to()), OUTLINE_COLOUR, LINE_WIDTH)
                        .setAlwaysOnTop();
            }
        });
    }

    /** Called by the scroll mixin. @return true if the scroll was used here, so the hotbar mustn't move */
    public static boolean onScroll(double yOffset) {
        UltimineClient ultimine = instance;
        Minecraft client = Minecraft.getInstance();
        if (ultimine == null || !ultimine.held || yOffset == 0 || client.player == null
                || client.gui.screen() != null) {
            return false;
        }
        ultimine.shape = ultimine.shape.next(yOffset < 0 ? 1 : -1);
        return true;
    }

    /** Call every client tick with whether the Ultimine key is down. */
    public void tick(Minecraft client, boolean keyDown) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            held = false;
            clearPreview();
            sent = new UltimineStatePayload(false, 0, 0);
            return;
        }
        held = keyDown;
        BlockHitResult hit = client.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK
                ? block : null;
        Direction face = hit != null ? hit.getDirection() : Direction.UP;

        PlayerTrees trees = player.getAttachedOrElse(SkillAttachments.PLAYER_TREES, PlayerTrees.EMPTY);
        limit = Ultimine.blockLimit(trees.rank(MiningNodes.WIDER_REACH));
        updatePreview(client, player, hit, face);

        UltimineStatePayload now = held
                ? new UltimineStatePayload(true, shape.ordinal(), face.get3DDataValue())
                : new UltimineStatePayload(false, 0, 0);
        if (!now.equals(sent)) {
            sent = now;
            ClientPlayNetworking.send(now);
        }
    }

    private void updatePreview(Minecraft client, LocalPlayer player, BlockHitResult hit, Direction face) {
        ItemStack tool = player.getMainHandItem();
        if (!held || hit == null || !tool.is(ItemTags.PICKAXES)
                || !client.level.getBlockState(hit.getBlockPos()).is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            clearPreview();
            return;
        }
        Level level = client.level;
        BlockPos origin = hit.getBlockPos();
        BlockState originState = level.getBlockState(origin);
        preview = shape.blocks(origin, face, player.getDirection(), limit,
                pos -> canBreak(level, tool, pos),
                pos -> level.getBlockState(pos).is(originState.getBlock()) && canBreak(level, tool, pos));
        edges = VeinOutline.edges(Set.copyOf(preview));
    }

    /** Mirrors the server's rule, minus placed blocks, which only the server knows about. */
    private static boolean canBreak(Level level, ItemStack tool, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.isAir() && state.is(BlockTags.MINEABLE_WITH_PICKAXE) && !state.hasBlockEntity()
                && state.getDestroySpeed(level, pos) >= 0 && tool.isCorrectToolForDrops(state);
    }

    private void clearPreview() {
        preview = List.of();
        edges = Set.of();
    }

    /** The HUD: the shape and how many blocks will break, under the crosshair, while the key is held. */
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (!held || player == null || !player.getMainHandItem().is(ItemTags.PICKAXES)) {
            return;
        }
        Font font = client.font;
        int blocks = preview.isEmpty() ? limit : preview.size();
        Component line = Component.translatable("skillcraft.ultimine.hud",
                Component.translatable(shape.translationKey()), blocks);
        int x = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() / 2 + 14;
        graphics.centeredText(font, line, x, y, WHITE);
        graphics.centeredText(font, Component.translatable("skillcraft.ultimine.hint"), x, y + 11, GREY);
    }
}
