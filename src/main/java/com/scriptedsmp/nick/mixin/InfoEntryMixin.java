package com.scriptedsmp.nick.mixin;

import com.mojang.authlib.GameProfile;
import com.scriptedsmp.nick.NickStore;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientboundPlayerInfoUpdatePacket.Entry.class)
public abstract class InfoEntryMixin {
    @Redirect(
        method = "<init>(Lnet/minecraft/server/level/ServerPlayer;)V",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/server/level/ServerPlayer;getGameProfile()Lcom/mojang/authlib/GameProfile;")
    )
    private static GameProfile nick$profile(ServerPlayer player) {
        GameProfile real = player.getGameProfile();
        String nick = NickStore.get(player.getUUID());
        if (nick == null) return real;
        return new GameProfile(real.id(), nick, real.properties());
    }
}
