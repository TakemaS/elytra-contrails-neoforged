package com.imeetake.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public class TimeUtil {

    private static long tickCounter = 0;

    public static void init() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.isPaused()) {
                return;
            }
            tickCounter++;
        });
    }

    public static long currentMillis() {
        return (long) (tickCounter * 1000 + (Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false) * 1000)) / 20;
    }

    public static long currentNanos() {
        return Util.NANOS_PER_MILLI * currentMillis();
    }
}
