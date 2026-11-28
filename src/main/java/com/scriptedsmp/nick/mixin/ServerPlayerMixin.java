package com.scriptedsmp.nick.mixin;

import com.scriptedsmp.nick.NickStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "getTabListDisplayName", at = @At("HEAD"), cancellable = true)
    private void nick$tab(CallbackInfoReturnable<Component> cir) {
        String nick = NickStore.get(((ServerPlayer) (Object) this).getUUID());
        if (nick != null) cir.setReturnValue(Component.literal(nick));
    }
}
