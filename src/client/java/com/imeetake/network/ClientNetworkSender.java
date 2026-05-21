package com.imeetake.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class ClientNetworkSender {
    public static boolean canSend(CustomPacketPayload.Type<?> type) {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        return listener != null && NetworkRegistry.hasChannel(listener.getConnection(), ConnectionProtocol.PLAY, type.id());
    }

    public static void send(CustomPacketPayload payload) {
        if (canSend(payload.type())) {
            ClientPacketDistributor.sendToServer(payload);
        }
    }

    private ClientNetworkSender() {
    }
}
