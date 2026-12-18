package com.slotlock.mixins.late;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cleanroommc.bogosorter.ClientEventHandler;
import com.cleanroommc.bogosorter.common.sort.GuiSortingContext;
import com.cleanroommc.bogosorter.common.sort.SlotGroup;
import com.cleanroommc.bogosorter.mixins.early.minecraft.SlotAccessor;
import com.slotlock.SlotLockState;

@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class MixinBogoSorterClient {

    @Inject(method = "doSort", at = @At("HEAD"), cancellable = true, remap = false)
    private static void slotlock$onDoSort(Container container, SlotAccessor slot, int slotNumber,
        CallbackInfoReturnable<Boolean> cir) {
        if (!SlotLockState.isHotbarLocked() && !SlotLockState.isOffhandLocked()) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || container == null) {
            return;
        }
        int targetIndex = slot != null ? slot.getSlotNumber() : slotNumber;
        if (targetIndex >= 0 && targetIndex < container.inventorySlots.size()) {
            Slot targetSlot = (Slot) container.inventorySlots.get(targetIndex);
            if (SlotLockState.isSlotLocked(player, targetSlot)) {
                cir.setReturnValue(false);
                return;
            }
        }
        if (SlotLockState.isHotbarLocked() && targetIndex >= 0) {
            GuiSortingContext ctx = GuiSortingContext.getOrCreate(container);
            SlotGroup group = ctx.getSlotGroup(targetIndex);
            if (group != null && group.isHotbar()) {
                cir.setReturnValue(false);
            }
        }
    }
}
