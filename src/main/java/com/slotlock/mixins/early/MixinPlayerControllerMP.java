package com.slotlock.mixins.early;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.slotlock.SlotLockState;

@Mixin(PlayerControllerMP.class)
public abstract class MixinPlayerControllerMP {

    @Inject(method = "windowClick", at = @At("HEAD"), cancellable = true)
    private void slotlock$onWindowClick(int windowId, int slotId, int mouseButton, int mode, EntityPlayer player,
        CallbackInfoReturnable<ItemStack> cir) {
        if (player == null) {
            return;
        }
        Container container = player.openContainer;
        if (container == null || (container.windowId != windowId && windowId == 0)) {
            container = player.inventoryContainer;
        }
        if (SlotLockState.isWindowClickBlocked(player, container, slotId, mouseButton, mode)) {
            cir.setReturnValue(null);
        }
    }
}
