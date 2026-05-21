package com.imeetake;

import com.imeetake.compat.Compatibility;
import com.imeetake.config.ConfigManager;
import com.imeetake.config.ConfigScreenBuilder;
import com.imeetake.config.FallbackConfigMessageScreen;
import com.imeetake.config.ModConfig;
import com.imeetake.config.pack.TrailPackConfigManager;
import com.imeetake.controller.ContinuousTwirlController;
import com.imeetake.controller.TwirlController;
import com.imeetake.handler.CommandHandler;
import com.imeetake.handler.ParticleHandler;
import com.imeetake.network.RegisterPacketsClient;
import com.imeetake.rendering.TrailPipelines;
import com.imeetake.rendering.TrailSystem;
import com.imeetake.rendering.TrailTextureRegistry;
import com.imeetake.util.TimeUtil;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStartedEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import static com.imeetake.compat.ModStatuses.CLOTH_LOADED;
import static com.imeetake.compat.ModStatuses.EMF_LOADED;
import static com.imeetake.compat.emf.EmfTrailSpawnerRegistry.onResourceReload;
import static com.imeetake.network.ClientPlayerConfigStore.refreshLocalConfigs;

@SuppressWarnings("deprecation")
public class ElytraTrailsClient {
    private static ModConfig modConfig;

    public static void init(IEventBus modBus, ModContainer container) {
        modBus.addListener(ElytraTrailsClient::registerReloadListeners);
        modBus.addListener(ElytraTrailsClient::registerRenderPipelines);
        modBus.addListener(ElytraTrailsKeybind::registerKeyMappings);
        modBus.addListener(RegisterPacketsClient::registerPayloadHandlers);
        NeoForge.EVENT_BUS.addListener(ElytraTrailsClient::onClientStarted);
        container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) ElytraTrailsClient::buildConfigScreen);

        ConfigManager.load();
        refreshConfig();
        TimeUtil.init();
        ElytraTrailsKeybind.init();
        TrailSystem.init();
        ParticleHandler.init();
        RegisterPacketsClient.initClient();
        CommandHandler.init();
        ContinuousTwirlController.setDurations();
        TwirlController.setDurations();
        TrailPackConfigManager.setDefaultSampleSettings();
    }

    private static void onClientStarted(ClientStartedEvent event) {
        refreshLocalConfigs();
    }

    private static Screen buildConfigScreen(ModContainer container, Screen parent) {
        if (CLOTH_LOADED) {
            return ConfigScreenBuilder.buildConfigScreen(parent, modConfig);
        }
        return new FallbackConfigMessageScreen(parent);
    }

    private static void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
        TrailPipelines.registerPipelines(event);
        Compatibility.init();
    }

    private static void registerReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(
                Objects.requireNonNull(Identifier.tryParse("elytratrails:trail_pack_configs")),
                new SimplePreparableReloadListener<ResourceManager>() {
                    @Override
                    protected @NotNull ResourceManager prepare(@NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
                        return manager;
                    }

                    @Override
                    protected void apply(@NotNull ResourceManager manager, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
                        TrailTextureRegistry.reloadNow(resourceManager);

                        TrailSystem.getWingtipSampler().removeAllEmfCache();
                        if (EMF_LOADED) {
                            onResourceReload();
                        }
                        TrailPackConfigManager.reload(resourceManager);
                        TrailPackConfigManager.reloadPresets(resourceManager);
                    }
                }
        );
    }

    public static ModConfig getConfig() {
        return modConfig;
    }

    public static void setConfig(ModConfig modConfig) {
        ConfigManager.save(modConfig);
    }

    public static void refreshConfig() {
        modConfig = ConfigManager.getConfig();
    }
}
