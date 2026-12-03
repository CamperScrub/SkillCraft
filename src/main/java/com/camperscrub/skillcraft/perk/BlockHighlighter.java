package com.camperscrub.skillcraft.perk;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Outlines blocks through walls for a player while something is on: Ore Sense while Super Breaker
 * runs, Dowsing while a shovel is out. The server finds the blocks, so a modified client can't see
 * further than the perk allows; the client only draws what it's sent.
 *
 * <p>It scans straight away when the perk turns on, then once a second as the player moves, and
 * sends an empty list once when it turns off, which clears the outlines. Server thread only.
 */
public final class BlockHighlighter {

    public static final int REFRESH_TICKS = 20;

    private final Predicate<ServerPlayer> active;
    private final Function<ServerPlayer, List<BlockPos>> scan;
    private final BiConsumer<ServerPlayer, List<BlockPos>> send;
    private final Set<UUID> showing = new HashSet<>();

    /**
     * @param active whether the player should see the outlines right now
     * @param scan   the blocks to outline for the player
     * @param send   sends a list of blocks to the player's client
     */
    public BlockHighlighter(Predicate<ServerPlayer> active, Function<ServerPlayer, List<BlockPos>> scan,
                            BiConsumer<ServerPlayer, List<BlockPos>> send) {
        this.active = active;
        this.scan = scan;
        this.send = send;
    }

    public void register() {
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void tick(MinecraftServer server) {
        boolean refresh = server.getTickCount() % REFRESH_TICKS == 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();
            if (active.test(player)) {
                if (showing.add(id) || refresh) {
                    send.accept(player, scan.apply(player));
                }
            } else if (showing.remove(id)) {
                send.accept(player, List.of());
            }
        }
    }
}
