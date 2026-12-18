package com.slotlock;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.slotlock.compat.BackhandBridge;

public final class SlotLockState {

    public static final int HOTBAR_SIZE = 9;

    private static boolean hotbarLocked;
    private static boolean offhandLocked;

    private SlotLockState() {}

    public static boolean isHotbarLocked() {
        return hotbarLocked;
    }

    public static boolean isOffhandLocked() {
        return offhandLocked;
    }

    public static void setHotbarLocked(boolean locked) {
        hotbarLocked = locked;
    }

    public static void setOffhandLocked(boolean locked) {
        offhandLocked = locked;
    }

    public static boolean toggleHotbarLocked() {
        hotbarLocked = !hotbarLocked;
        return hotbarLocked;
    }

    public static boolean toggleOffhandLocked() {
        offhandLocked = !offhandLocked;
        return offhandLocked;
    }

    public static void reset() {
        hotbarLocked = false;
        offhandLocked = false;
    }

    public static boolean isHotbarIndex(int slotIndex) {
        return slotIndex >= 0 && slotIndex < HOTBAR_SIZE;
    }

    public static boolean isInventoryIndexLocked(int slotIndex, int offhandSlotIndex) {
        if (hotbarLocked && isHotbarIndex(slotIndex)) {
            return true;
        }
        return offhandLocked && offhandSlotIndex >= 0 && slotIndex == offhandSlotIndex;
    }

    public static boolean isSwapOffhandBlocked() {
        return hotbarLocked || offhandLocked;
    }

    public static boolean isDropBlocked(int currentItem, int offhandSlotIndex) {
        return isInventoryIndexLocked(currentItem, offhandSlotIndex);
    }

    public static boolean isSlotLocked(EntityPlayer player, Slot slot) {
        if ((!hotbarLocked && !offhandLocked) || player == null || slot == null) {
            return false;
        }
        if (hotbarLocked && slot.inventory == player.inventory && isHotbarIndex(slot.getSlotIndex())) {
            return true;
        }
        return offhandLocked && BackhandBridge.isOffhandSlot(player, slot);
    }

    public static boolean isWindowClickBlocked(EntityPlayer player, Container container, int slotId, int mouseButton,
        int mode) {
        if ((!hotbarLocked && !offhandLocked) || player == null || container == null) {
            return false;
        }

        // Mode 2: number-key (1-9) swap with hotbar slot mouseButton (0-8)
        if (mode == 2 && hotbarLocked && isHotbarIndex(mouseButton)) {
            return true;
        }

        // Direct interaction with a locked slot (click, shift-click, number swap, drop, drag, etc.)
        if (slotId >= 0 && slotId < container.inventorySlots.size()) {
            Slot targetSlot = (Slot) container.inventorySlots.get(slotId);
            if (isSlotLocked(player, targetSlot)) {
                return true;
            }
        }

        // Mode 6: double-click collect-all can pull matching stacks out of locked slots
        if (mode == 6) {
            ItemStack cursor = player.inventory.getItemStack();
            if (cursor != null && cursor.stackSize < cursor.getMaxStackSize()) {
                for (Object obj : container.inventorySlots) {
                    Slot s = (Slot) obj;
                    if (isSlotLocked(player, s) && s.getHasStack() && canStackTogether(cursor, s.getStack())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static boolean canStackTogether(ItemStack a, ItemStack b) {
        return a != null && b != null
            && a.getItem() == b.getItem()
            && (!a.getHasSubtypes() || a.getItemDamage() == b.getItemDamage())
            && ItemStack.areItemStackTagsEqual(a, b);
    }
}
