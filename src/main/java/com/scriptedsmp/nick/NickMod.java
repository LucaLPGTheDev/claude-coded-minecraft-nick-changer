package com.scriptedsmp.nick;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class NickMod implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTING.register(s -> NickStore.load());
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, env) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("nick")
            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.argument("player", EntityArgument.player())
                .then(Commands.literal("reset").executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    NickStore.remove(p.getUUID());
                    refresh(p);
                    ctx.getSource().sendSuccess(() -> Component.literal("Nick reset for " + p.getGameProfile().name()), true);
                    return 1;
                }))
                .then(Commands.argument("name", StringArgumentType.greedyString()).executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    String nick = StringArgumentType.getString(ctx, "name").trim();
                    if (nick.isEmpty() || nick.length() > 16) {
                        ctx.getSource().sendFailure(Component.literal("Nick must be 1-16 characters."));
                        return 0;
                    }
                    NickStore.set(p.getUUID(), nick);
                    refresh(p);
                    ctx.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().name() + " is now " + nick), true);
                    return 1;
                }))));
    }

    public static void refresh(ServerPlayer p) {
        MinecraftServer server = p.level().getServer();
        server.getPlayerList().broadcastAll(new ClientboundPlayerInfoRemovePacket(List.of(p.getUUID())));
        server.getPlayerList().broadcastAll(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(p)));
        var chunkSource = p.level().getChunkSource();
        chunkSource.removeEntity(p);
        chunkSource.addEntity(p);
    }
}
