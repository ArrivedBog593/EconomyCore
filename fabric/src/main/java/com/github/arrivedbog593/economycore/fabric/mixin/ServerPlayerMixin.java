package com.github.arrivedbog593.economycore.fabric.mixin;

import com.github.arrivedbog593.economycore.platform.item.AdminKeyItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Asks the item in hand before a player drops it, as NeoForge does with
 * {@code onDroppedByPlayer}: the staff key refuses.
 */
@Mixin(ServerPlayer.class)
@SuppressWarnings("unused") // Applied by Mixin, from economycore.fabric.mixins.json.
abstract class ServerPlayerMixin {

    @Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true)
    private void economycore$askBeforeDropping(boolean wholeStack, CallbackInfoReturnable<Boolean> result) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        ItemStack held = self.getInventory().getSelected();
        if (held.getItem() instanceof AdminKeyItem key && !key.onDroppedByPlayer(held, self)) {
            // The client took it out of the hand before asking; put it back.
            self.inventoryMenu.sendAllDataToRemote();
            result.setReturnValue(false);
        }
    }
}
