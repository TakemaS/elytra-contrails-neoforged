package com.imeetake.rendering;

import com.imeetake.ElytraTrailsClient;
import com.imeetake.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public class TrailSystem {

    private static final WingTipSampler sampler = new WingTipSampler();
    private static final TrailManager manager = new TrailManager(sampler);
    private static final TrailRenderer renderer = new TrailRenderer(manager);

    public static void init() {
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterEntities event) -> {
            ModConfig config = ElytraTrailsClient.getConfig();
            if (!config.enableAllTrails) return;
            renderer.renderAllTrails(
                    event.getPoseStack(),
                    Minecraft.getInstance().gameRenderer.getMainCamera(),
                    event.getLevelRenderer().submitNodeStorage,
                    sampler.gatheredTrailsThisFrame
            );
        });
    }

    public static TrailManager getTrailManager() {
        return manager;
    }

    public static WingTipSampler getWingtipSampler() {
        return sampler;
    }
}
