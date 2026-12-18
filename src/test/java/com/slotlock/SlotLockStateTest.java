package com.slotlock;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class SlotLockStateTest {

    private static final int OFFHAND_INDEX = 36;

    @Before
    public void setUp() {
        SlotLockState.reset();
    }

    @Test
    public void toggleStatesIndependently() {
        assertFalse(SlotLockState.isHotbarLocked());
        assertFalse(SlotLockState.isOffhandLocked());

        assertTrue(SlotLockState.toggleHotbarLocked());
        assertTrue(SlotLockState.isHotbarLocked());
        assertFalse(SlotLockState.isOffhandLocked());

        assertTrue(SlotLockState.toggleOffhandLocked());
        assertTrue(SlotLockState.isHotbarLocked());
        assertTrue(SlotLockState.isOffhandLocked());

        assertFalse(SlotLockState.toggleHotbarLocked());
        assertFalse(SlotLockState.isHotbarLocked());
        assertTrue(SlotLockState.isOffhandLocked());

        assertFalse(SlotLockState.toggleOffhandLocked());
        assertFalse(SlotLockState.isOffhandLocked());
    }

    @Test
    public void hotbarIndicesCoverZeroToEightOnly() {
        SlotLockState.setHotbarLocked(true);

        assertFalse(SlotLockState.isInventoryIndexLocked(-1, OFFHAND_INDEX));
        for (int i = 0; i < 9; i++) {
            assertTrue("Hotbar slot " + i + " should be locked",
                SlotLockState.isInventoryIndexLocked(i, OFFHAND_INDEX));
        }
        assertFalse(SlotLockState.isInventoryIndexLocked(9, OFFHAND_INDEX));
        assertFalse(SlotLockState.isInventoryIndexLocked(35, OFFHAND_INDEX));
        assertFalse(SlotLockState.isInventoryIndexLocked(OFFHAND_INDEX, OFFHAND_INDEX));
    }

    @Test
    public void offhandLockOnlyLocksOffhandIndex() {
        SlotLockState.setOffhandLocked(true);

        for (int i = 0; i < 36; i++) {
            assertFalse(SlotLockState.isInventoryIndexLocked(i, OFFHAND_INDEX));
        }
        assertTrue(SlotLockState.isInventoryIndexLocked(OFFHAND_INDEX, OFFHAND_INDEX));
        assertFalse(SlotLockState.isInventoryIndexLocked(OFFHAND_INDEX, -1));
    }

    @Test
    public void swapOffhandBlockedWhenEitherLocked() {
        assertFalse(SlotLockState.isSwapOffhandBlocked());

        SlotLockState.setHotbarLocked(true);
        assertTrue(SlotLockState.isSwapOffhandBlocked());

        SlotLockState.setHotbarLocked(false);
        SlotLockState.setOffhandLocked(true);
        assertTrue(SlotLockState.isSwapOffhandBlocked());

        SlotLockState.setHotbarLocked(true);
        assertTrue(SlotLockState.isSwapOffhandBlocked());
    }

    @Test
    public void dropBlockedMatchesLockedSlots() {
        assertFalse(SlotLockState.isDropBlocked(0, OFFHAND_INDEX));

        SlotLockState.setHotbarLocked(true);
        assertTrue(SlotLockState.isDropBlocked(0, OFFHAND_INDEX));
        assertTrue(SlotLockState.isDropBlocked(8, OFFHAND_INDEX));
        assertFalse(SlotLockState.isDropBlocked(OFFHAND_INDEX, OFFHAND_INDEX));

        SlotLockState.setHotbarLocked(false);
        SlotLockState.setOffhandLocked(true);
        assertFalse(SlotLockState.isDropBlocked(0, OFFHAND_INDEX));
        assertTrue(SlotLockState.isDropBlocked(OFFHAND_INDEX, OFFHAND_INDEX));
    }
}
