package com.imeetake.network;

import com.imeetake.controller.EntityTwirlManager;
import com.imeetake.rendering.TrailSystem;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

import static com.imeetake.ElytraTrailsClient.getConfig;
import static com.imeetake.network.ClientPlayerConfigStore.CLIENT_PLAYER_CONFIGS;
import static com.imeetake.network.ClientPlayerConfigStore.getLocalPlayerConfigToSend;

public class RegisterPacketsClient {
    private static int pendingConfigRequestTicks = -1;

    public static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(TwirlStateS2CPayload.ID, (payload, context) ->
                EntityTwirlManager.setEntityTwirlState(payload.entityId(), payload.twirlState()));
        event.register(PlayerConfigS2CPayload.ID, (payload, context) ->
        {
            TrailSystem.getTrailManager().removeTrail(payload.entityId());
            ClientPlayerConfigStore.putSafeInitial(payload.entityId(), payload.configTag());
        });
        event.register(RemoveFromStoreS2CPayload.ID, (payload, context) ->
        {
            if (CLIENT_PLAYER_CONFIGS.containsKey(payload.entityId())) {
                ClientPlayerConfigStore.CLIENT_PLAYER_CONFIGS.remove(payload.entityId());
            }
            TrailSystem.getWingtipSampler().removeFromEmfCache(payload.entityId());
        });
        event.register(LegacyPlayerConfigS2CPayload.ID, (payload, context) -> {
        });
    }

    public static void initClient() {
        NeoForge.EVENT_BUS.addListener(RegisterPacketsClient::onClientLoggingIn);
        NeoForge.EVENT_BUS.addListener(RegisterPacketsClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(RegisterPacketsClient::onClientLoggingOut);
    }

    private static void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
        if (getConfig().shareTrail || !getConfig().showTrailToOtherPlayers) {
            ClientNetworkSender.send(new PlayerConfigC2SPayload(getLocalPlayerConfigToSend().toTag()));
        }

        pendingConfigRequestTicks = 10;
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        if (pendingConfigRequestTicks > 0) {
            pendingConfigRequestTicks--;
            if (pendingConfigRequestTicks == 0) {
                if(Minecraft.getInstance().level != null)
                {
                    ClientNetworkSender.send(new GetAllRequestC2SPayload());
                }
            }
        }
    }

    private static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        TrailSystem.getWingtipSampler().removeAllEmfCache();
        CLIENT_PLAYER_CONFIGS.clear();
    }
}
