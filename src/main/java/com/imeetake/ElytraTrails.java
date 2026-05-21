package com.imeetake;

import com.imeetake.network.RegisterPackets;
import com.imeetake.network.ServerPlayerConfigStore;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ElytraTrails.MOD_ID)
public class ElytraTrails {
	public static final String MOD_ID = "elytratrails";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public ElytraTrails(IEventBus modBus, ModContainer container) {
		modBus.addListener(RegisterPackets::registerPayloadHandlers);
		modBus.addListener(ElytraTrails::addPackFinders);
		NeoForge.EVENT_BUS.addListener(ServerPlayerConfigStore::onPlayerLoggedOut);

		if (FMLEnvironment.getDist() == Dist.CLIENT) {
			ElytraTrailsClient.init(modBus, container);
		}
	}

	private static void addPackFinders(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.CLIENT_RESOURCES) return;

		event.addPackFinders(
				Identifier.fromNamespaceAndPath(MOD_ID, "resourcepacks/arrowtrails"),
				PackType.CLIENT_RESOURCES,
				Component.literal("Arrow Trails"),
				PackSource.BUILT_IN,
				false,
				Pack.Position.TOP
		);
		event.addPackFinders(
				Identifier.fromNamespaceAndPath(MOD_ID, "resourcepacks/allaytrails"),
				PackType.CLIENT_RESOURCES,
				Component.literal("Allay Trails"),
				PackSource.BUILT_IN,
				false,
				Pack.Position.TOP
		);
	}
}
