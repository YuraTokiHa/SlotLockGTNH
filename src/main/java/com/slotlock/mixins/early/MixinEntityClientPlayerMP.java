package com.slotlock.mixins.early;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.item.EntityItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.slotlock.SlotLockState;
import com.slotlock.compat.BackhandBridge;

@Mixin(EntityClientPlayerMP.class)
public abstract class MixinEntityClientPlayerMP {

    @Inject(method = "dropOneItem", at = @At("HEAD"), cancellable = true)
    private void slotlock$onDropOneItem(boolean dropAll, CallbackInfoReturnable<EntityItem> cir) {
        EntityClientPlayerMP self = (EntityClientPlayerMP) (Object) this;
        if (SlotLockState.isDropBlocked(self.inventory.currentItem, BackhandBridge.getOffhandSlotIndex(self))) {
            cir.setReturnValue(null);
        }
    }
}
