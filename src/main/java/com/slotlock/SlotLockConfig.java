package com.slotlock;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SlotLockConfig {

    private static final Logger LOGGER = LogManager.getLogger(SlotLockMod.MODID);

    public static final String FILE_NAME = "slotlock.properties";
    private static final String KEY_HOTBAR_LOCKED = "hotbarLocked";
    private static final String KEY_OFFHAND_LOCKED = "offhandLocked";

    private SlotLockConfig() {}

    public static void load(Path configPath) {
        if (configPath == null || !Files.exists(configPath)) {
            SlotLockState.reset();
            return;
        }

        Properties properties = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
            properties.load(reader);
            boolean hotbarLocked = Boolean.parseBoolean(properties.getProperty(KEY_HOTBAR_LOCKED, "false").trim());
            boolean offhandLocked = Boolean.parseBoolean(properties.getProperty(KEY_OFFHAND_LOCKED, "false").trim());
            SlotLockState.setHotbarLocked(hotbarLocked);
            SlotLockState.setOffhandLocked(offhandLocked);
        } catch (Exception e) {
            LOGGER.warn("Failed to load SlotLock state from {}", configPath, e);
            SlotLockState.reset();
        }
    }

    public static void save(Path configPath) {
        if (configPath == null) {
            return;
        }

        Properties properties = new Properties();
        properties.setProperty(KEY_HOTBAR_LOCKED, Boolean.toString(SlotLockState.isHotbarLocked()));
        properties.setProperty(KEY_OFFHAND_LOCKED, Boolean.toString(SlotLockState.isOffhandLocked()));

        Path tempPath = null;
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            tempPath = configPath.resolveSibling(configPath.getFileName().toString() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tempPath, StandardCharsets.UTF_8)) {
                properties.store(writer, "SlotLock persisted lock state");
            }

            try {
                Files.move(tempPath, configPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempPath, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to save SlotLock state to {}", configPath, e);
            if (tempPath != null) {
                try {
                    Files.deleteIfExists(tempPath);
                } catch (IOException ignored) {}
            }
        }
    }
}
