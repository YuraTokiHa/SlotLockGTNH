package com.slotlock.mixins.late;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.cleanroommc.bogosorter.ShortcutHandler;
import com.slotlock.SlotLockState;
import com.slotlock.mixins.early.GuiContainerAccessor;

@Mixin(value = ShortcutHandler.class, remap = false)
public abstract class MixinBogoSorterShortcut {

    @Inject(
        method = {
            "moveSingleItem(Lnet/minecraft/client/gui/inventory/GuiContainer;Z)Z",
            "moveAllItems(Lnet/minecraft/client/gui/inventory/GuiContainer;Z)Z",
            "dropItems(Lnet/minecraft/client/gui/inventory/GuiContainer;Z)Z"
        },
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private static void slotlock$onClientShortcut(GuiContainer guiContainer, boolean flag,
        CallbackInfoReturnable<Boolean> cir) {
        if ((!SlotLockState.isHotbarLocked() && !SlotLockState.isOffhandLocked()) || guiContainer == null) {
            return;
        }
        Slot hoveredSlot = ((GuiContainerAccessor) guiContainer).slotlock$getTheSlot();
        if (SlotLockState.isSlotLocked(Minecraft.getMinecraft().thePlayer, hoveredSlot)) {
            cir.setReturnValue(false);
        }
    }
}
