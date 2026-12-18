package com.slotlock.mixins.late;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.gtnewhorizon.gtnhlib.keybind.SyncedKeybind;
import com.slotlock.SlotLockState;

@Mixin(SyncedKeybind.class)
public abstract class MixinSyncedKeybind {

    @Redirect(
        method = "onClientTick",
        remap = false,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/settings/KeyBinding;getIsKeyPressed()Z",
            remap = true))
    private static boolean slotlock$blockBackhandSwapKey(KeyBinding instance) {
        boolean pressed = instance.getIsKeyPressed();
        if (pressed && SlotLockState.isSwapOffhandBlocked()
            && "backhand.swap_offhand".equals(instance.getKeyDescription())) {
            return false;
        }
        return pressed;
    }
}
