package com.slotlock;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SlotLockConfigTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        SlotLockState.reset();
    }

    @Test
    public void missingConfigFileResetsStateToUnlocked() {
        SlotLockState.setHotbarLocked(true);
        SlotLockState.setOffhandLocked(true);

        Path missing = tempFolder.getRoot().toPath().resolve("nonexistent").resolve(SlotLockConfig.FILE_NAME);
        SlotLockConfig.load(missing);

        assertFalse(SlotLockState.isHotbarLocked());
        assertFalse(SlotLockState.isOffhandLocked());
    }

    @Test
    public void saveAndReloadPreservesAllStateCombinations() throws Exception {
        Path configPath = tempFolder.getRoot().toPath().resolve("nested").resolve(SlotLockConfig.FILE_NAME);
        Path tempSibling = configPath.resolveSibling(SlotLockConfig.FILE_NAME + ".tmp");

        boolean[][] cases = {
            { true, false },
            { false, true },
            { true, true },
            { false, false }
        };

        for (boolean[] pair : cases) {
            SlotLockState.setHotbarLocked(pair[0]);
            SlotLockState.setOffhandLocked(pair[1]);
            SlotLockConfig.save(configPath);

            assertTrue(Files.exists(configPath));
            assertFalse(Files.exists(tempSibling));

            SlotLockState.setHotbarLocked(!pair[0]);
            SlotLockState.setOffhandLocked(!pair[1]);
            SlotLockConfig.load(configPath);

            assertTrue(SlotLockState.isHotbarLocked() == pair[0]);
            assertTrue(SlotLockState.isOffhandLocked() == pair[1]);
        }
    }

    @Test
    public void invalidPropertyValuesDefaultToUnlockedWithoutCrashing() throws Exception {
        Path configPath = tempFolder.newFile(SlotLockConfig.FILE_NAME).toPath();
        Files.write(
            configPath,
            "hotbarLocked=not_a_bool\noffhandLocked=true\n".getBytes(StandardCharsets.UTF_8));

        SlotLockState.setHotbarLocked(true);
        SlotLockConfig.load(configPath);

        assertFalse(SlotLockState.isHotbarLocked());
        assertTrue(SlotLockState.isOffhandLocked());
    }
}
