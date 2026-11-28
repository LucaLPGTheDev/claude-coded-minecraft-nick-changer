package com.scriptedsmp.nick.mixin;

import com.scriptedsmp.nick.NickStore;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void nick$getName(CallbackInfoReturnable<Component> cir) {
        if ((Object) this instanceof ServerPlayer sp) {
            String nick = NickStore.get(sp.getUUID());
            if (nick != null) cir.setReturnValue(Component.literal(nick));
        }
    }
}
