package com.imeetake.handler;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.imeetake.network.ClientNetworkSender;
import com.imeetake.network.GetAllRequestC2SPayload;
import com.imeetake.rendering.TrailSystem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

public class CommandHandler {
    public static void init() {
        NeoForge.EVENT_BUS.addListener(CommandHandler::registerCommands);
    }

    private static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("elytratrails")
                        .then(Commands.literal("clear")
                                .executes(CommandHandler::clearCommand))
                        .then(Commands.literal("getconfigs")
                                .executes(CommandHandler::requestTrailConfigs))
        );
    }

    private static int clearCommand(CommandContext<CommandSourceStack> context) {
        int trailcount = TrailSystem.getTrailManager().trailsNumber();
        int activetrailcount = TrailSystem.getTrailManager().activeTrailsNumber();
        TrailSystem.getTrailManager().removeAllTrails();

        context.getSource().sendSystemMessage(
                Component.literal("Cleared " + trailcount + " trails, " + activetrailcount + " of which were active.")
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int requestTrailConfigs(CommandContext<CommandSourceStack> context) {
        ClientNetworkSender.send(new GetAllRequestC2SPayload());
        return Command.SINGLE_SUCCESS;
    }
}
