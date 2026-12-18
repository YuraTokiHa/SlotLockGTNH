package com.slotlock.mixins.late;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cleanroommc.bogosorter.common.network.CHotbarSwap;
import com.cleanroommc.bogosorter.common.network.IPacket;
import com.cleanroommc.bogosorter.common.network.NetworkHandler;
import com.slotlock.SlotLockState;

@Mixin(value = NetworkHandler.class, remap = false)
public abstract class MixinBogoSorterNetwork {

    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void slotlock$onSendToServer(IPacket packet, CallbackInfo ci) {
        if (SlotLockState.isHotbarLocked() && packet instanceof CHotbarSwap) {
            ci.cancel();
        }
    }
}
