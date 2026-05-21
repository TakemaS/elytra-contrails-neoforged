package com.imeetake.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.concurrent.ConcurrentHashMap;

import static com.imeetake.network.RegisterPackets.sendToPlayer;

public class ServerPlayerConfigStore {
    public static final ConcurrentHashMap<Integer, CompoundTag> SERVER_PLAYER_CONFIGS = new ConcurrentHashMap<>();

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RemoveFromStoreS2CPayload serverPayload = new RemoveFromStoreS2CPayload(player.getId());
            for (ServerPlayer serverPlayer : player.level().getServer().getPlayerList().getPlayers()) {
                sendToPlayer(serverPlayer, serverPayload);
            }
            SERVER_PLAYER_CONFIGS.remove(player.getId());
        }
    }
}
