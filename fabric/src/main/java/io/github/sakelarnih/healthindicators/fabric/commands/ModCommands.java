package io.github.sakelarnih.healthindicators.fabric.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.sakelarnih.healthindicators.HealthIndicatorsCommon;
import io.github.sakelarnih.healthindicators.RenderTracker;
import io.github.sakelarnih.healthindicators.config.ModConfig;
import io.github.sakelarnih.healthindicators.enums.HealthDisplayTypeEnum;
import io.github.sakelarnih.healthindicators.util.ConfigUtils;
import io.github.sakelarnih.healthindicators.util.Util;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import java.util.Objects;

public class ModCommands {
    @Environment(EnvType.CLIENT)
    public static void registerCommands(){
        ClientCommandRegistrationCallback.EVENT.register(ModCommands::configCommands);
        ClientCommandRegistrationCallback.EVENT.register(ModCommands::openModMenuCommand);
    }


    private static void configCommands(CommandDispatcher<FabricClientCommandSource> fabricClientCommandSourceCommandDispatcher, CommandBuildContext commandBuildContext) {
        fabricClientCommandSourceCommandDispatcher.register(ClientCommands.literal("healthindicators")
            .then(ClientCommands.literal("offset")
                .then(ClientCommands.argument("offset", DoubleArgumentType.doubleArg())
                    .executes(context -> {
                        ModConfig.HANDLER.instance().display_offset = DoubleArgumentType.getDouble(context, "offset");
                        ModConfig.HANDLER.save();
                        ConfigUtils.sendMessage(context.getSource().getPlayer(), Component.literal("Set heart offset to " + Util.truncate(ModConfig.HANDLER.instance().display_offset,2)));
                        return 1;
                    })))

            .then(ClientCommands.literal("indicator-type")
                        .then(ClientCommands.literal("heart")
                                .executes(context -> {
                                    ModConfig.HANDLER.instance().indicator_type = HealthDisplayTypeEnum.HEARTS;
                                    ModConfig.HANDLER.save();
                                    ConfigUtils.sendMessage(context.getSource().getPlayer(), Component.literal("Set display type to " + ModConfig.HANDLER.instance().indicator_type));
                                    return 1;
                                }))
                        .then(ClientCommands.literal("number")
                                .executes(context -> {
                                    ModConfig.HANDLER.instance().indicator_type = HealthDisplayTypeEnum.NUMBER;
                                    ModConfig.HANDLER.save();
                                    ConfigUtils.sendMessage(context.getSource().getPlayer(), Component.literal("Set display type to " + ModConfig.HANDLER.instance().indicator_type));
                                    return 1;
                                })))

                .then(ClientCommands.literal("monitor")
                .then(ClientCommands.argument("entity_name", StringArgumentType.string())
                        .executes(context -> {
                            if(Util.getEntityFromName(context.getSource().getLevel(), StringArgumentType.getString(context, "entity_name")) != null) {
                                ConfigUtils.sendMessage(context.getSource().getPlayer(), Component.literal("Now monitoring " + StringArgumentType.getString(context, "entity_name")));
                                RenderTracker.setTrackedEntity((LivingEntity) Util.getEntityFromName(context.getSource().getLevel(), StringArgumentType.getString(context, "entity_name")));
                            }
                            else ConfigUtils.sendMessage(context.getSource().getPlayer(), (Component.literal("There is no entity named " + StringArgumentType.getString(context, "entity_name") + " in the world. It may have died or gone out of render distance.")));
                            return 0;
                        })))

            .then(ClientCommands.literal("stop-monitoring")
                .executes(context -> {
                    RenderTracker.setTrackedEntity(null);
                    ConfigUtils.sendMessage(context.getSource().getPlayer(), (Component.literal("Stopped monitoring ")));
                    return 0;
                }))
        );
    }

    private static void openModMenuCommand(CommandDispatcher<FabricClientCommandSource> fabricClientCommandSourceCommandDispatcher, CommandBuildContext commandBuildContext) {
        fabricClientCommandSourceCommandDispatcher.register(ClientCommands.literal("healthindicators")
            .executes(context -> {
                HealthIndicatorsCommon.openConfig();
                return 1;
        }));
    }
}
