package com.imeetake.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Map;

public class RegisterPackets {
    public static void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToClient(TwirlStateS2CPayload.ID, TwirlStateS2CPayload.CODEC);
        registrar.playToServer(TwirlStateC2SPayload.ID, TwirlStateC2SPayload.CODEC, RegisterPackets::handleTwirlState);
        registrar.playToClient(PlayerConfigS2CPayload.ID, PlayerConfigS2CPayload.CODEC);
        registrar.playToServer(PlayerConfigC2SPayload.ID, PlayerConfigC2SPayload.CODEC, RegisterPackets::handlePlayerConfig);
        registrar.playToServer(GetAllRequestC2SPayload.ID, GetAllRequestC2SPayload.CODEC, RegisterPackets::handleGetAllRequest);
        registrar.playToClient(RemoveFromStoreS2CPayload.ID, RemoveFromStoreS2CPayload.CODEC);
        registrar.playToServer(RemoveFromStoreC2SPayload.ID, RemoveFromStoreC2SPayload.CODEC, RegisterPackets::handleRemoveFromStore);
        registrar.playToClient(LegacyPlayerConfigS2CPayload.ID, LegacyPlayerConfigS2CPayload.CODEC);
        registrar.playToServer(LegacyPlayerConfigC2SPayload.ID, LegacyPlayerConfigC2SPayload.CODEC, RegisterPackets::handleLegacyPlayerConfig);
    }

    private static void handleTwirlState(TwirlStateC2SPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            Entity entity = sender;
            TwirlStateS2CPayload serverPayload = new TwirlStateS2CPayload(entity.getId(), payload.twirlState());
            for (ServerPlayer player : sender.level().getServer().getPlayerList().getPlayers()) {
                sendToPlayer(player, serverPayload);
            }
        }
    }

    private static void handlePlayerConfig(PlayerConfigC2SPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            Entity entity = sender;
            ServerPlayerConfigStore.SERVER_PLAYER_CONFIGS.put(entity.getId(), payload.configTag());
            PlayerConfigS2CPayload serverPayload = new PlayerConfigS2CPayload(entity.getId(), payload.configTag());
            for (ServerPlayer player : sender.level().getServer().getPlayerList().getPlayers()) {
                sendToPlayer(player, serverPayload);
            }
        }
    }

    private static void handleLegacyPlayerConfig(LegacyPlayerConfigC2SPayload payload, IPayloadContext context) {
    }

    private static void handleGetAllRequest(GetAllRequestC2SPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            for(Map.Entry<Integer, CompoundTag> configPair : ServerPlayerConfigStore.SERVER_PLAYER_CONFIGS.entrySet())
            {
                PlayerConfigS2CPayload serverPayload = new PlayerConfigS2CPayload(configPair.getKey(), configPair.getValue());
                sendToPlayer(sender, serverPayload);
            }
        }
    }

    private static void handleRemoveFromStore(RemoveFromStoreC2SPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer sender) {
            ServerPlayerConfigStore.SERVER_PLAYER_CONFIGS.remove(sender.getId());
            for (ServerPlayer player : sender.level().getServer().getPlayerList().getPlayers())
            {
                RemoveFromStoreS2CPayload serverPayload = new RemoveFromStoreS2CPayload(sender.getId());
                sendToPlayer(player, serverPayload);
            }
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection.hasChannel(payload.type())) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }
}
