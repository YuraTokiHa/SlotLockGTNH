package com.slotlock.compat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;

import cpw.mods.fml.common.Loader;
import xonin.backhand.api.core.BackhandSlot;
import xonin.backhand.api.core.BackhandUtils;

public final class BackhandBridge {

    private static Boolean loaded;

    private BackhandBridge() {}

    public static boolean isLoaded() {
        if (loaded == null) {
            try {
                loaded = Loader.isModLoaded("backhand");
            } catch (Throwable ignored) {
                loaded = Boolean.FALSE;
            }
        }
        return loaded;
    }

    public static int getOffhandSlotIndex(EntityPlayer player) {
        if (!isLoaded() || player == null) {
            return -1;
        }
        return Impl.getOffhandSlotIndex(player);
    }

    public static boolean isOffhandSlot(EntityPlayer player, Slot slot) {
        if (!isLoaded() || player == null || slot == null) {
            return false;
        }
        return Impl.isOffhandSlot(player, slot);
    }

    private static final class Impl {

        private static int getOffhandSlotIndex(EntityPlayer player) {
            return BackhandUtils.getOffhandSlot(player);
        }

        private static boolean isOffhandSlot(EntityPlayer player, Slot slot) {
            if (slot instanceof BackhandSlot) {
                return true;
            }
            return slot.inventory == player.inventory && slot.getSlotIndex() == BackhandUtils.getOffhandSlot(player);
        }
    }
}
