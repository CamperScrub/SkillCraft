package com.camperscrub.skillcraft.event;

import com.camperscrub.skillcraft.feedback.ActionBar;
import com.camperscrub.skillcraft.feedback.TreeMessages;
import com.camperscrub.skillcraft.network.BuyNodePayload;
import com.camperscrub.skillcraft.network.BuyNodesPayload;
import com.camperscrub.skillcraft.network.RespecPayload;
import com.camperscrub.skillcraft.network.TogglePerkPayload;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.BuyResult;
import com.camperscrub.skillcraft.tree.RespecResult;
import com.camperscrub.skillcraft.tree.TreeService;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Connects the tree service to the client's buy, respec and toggle packets. */
public final class TreeEventHandler {

    private final TreeService trees;
    private final ActionBar actionBar;

    public TreeEventHandler(TreeService trees, ActionBar actionBar) {
        this.trees = trees;
        this.actionBar = actionBar;
    }

    public void register() {
        // Registered here, in common code, so both sides know them.
        PayloadTypeRegistry.serverboundPlay().register(BuyNodePayload.TYPE, BuyNodePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RespecPayload.TYPE, RespecPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TogglePerkPayload.TYPE, TogglePerkPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(BuyNodesPayload.TYPE, BuyNodesPayload.CODEC);
        // Fabric runs play payload handlers on the server thread. An unknown skill id is ignored.
        ServerPlayNetworking.registerGlobalReceiver(BuyNodePayload.TYPE, (payload, context) ->
                Skill.byId(payload.skillId()).ifPresent(skill -> buy(context.player(), skill, payload.nodeId())));
        ServerPlayNetworking.registerGlobalReceiver(RespecPayload.TYPE, (payload, context) ->
                Skill.byId(payload.skillId()).ifPresent(skill -> respec(context.player(), skill)));
        ServerPlayNetworking.registerGlobalReceiver(BuyNodesPayload.TYPE, (payload, context) ->
                Skill.byId(payload.skillId()).ifPresent(skill -> buyAll(context.player(), skill, payload.nodeIds())));
        ServerPlayNetworking.registerGlobalReceiver(TogglePerkPayload.TYPE, (payload, context) ->
                Skill.byId(payload.skillId()).ifPresent(skill -> toggle(context.player(), skill, payload.nodeId())));
    }

    /** The tree screen's confirmed ranks, bought in order until one fails. */
    private void buyAll(ServerPlayer player, Skill skill, List<String> nodeIds) {
        for (String nodeId : nodeIds) {
            BuyResult result = trees.buy(player, skill, nodeId);
            if (!result.ok()) {
                showProblem(player, skill, nodeId, result);
                return;
            }
        }
    }

    private void toggle(ServerPlayer player, Skill skill, String nodeId) {
        actionBar.show(player, TreeMessages.toggle(skill, nodeId, trees.toggle(player, skill, nodeId)));
    }

    private void buy(ServerPlayer player, Skill skill, String nodeId) {
        showProblem(player, skill, nodeId, trees.buy(player, skill, nodeId));
    }

    /**
     * Buying from the tree screen is silent: the screen already shows the new rank. Only a
     * purchase the server turned down (the screen was out of date) gets an action bar message,
     * and an already maxed node doesn't count.
     */
    private void showProblem(ServerPlayer player, Skill skill, String nodeId, BuyResult result) {
        if (!result.ok() && result != BuyResult.MAX_RANK) {
            actionBar.show(player, TreeMessages.buy(trees, player, skill, nodeId, result));
        }
    }

    private void respec(ServerPlayer player, Skill skill) {
        int refunded = trees.pointsSpent(player, skill);
        RespecResult result = trees.respec(player, skill);
        actionBar.show(player, TreeMessages.respec(skill, result, refunded));
    }
}
