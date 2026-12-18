package com.slotlock.client;

import java.io.File;
import java.nio.file.Path;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;

import org.lwjgl.input.Keyboard;

import com.slotlock.SlotLockConfig;
import com.slotlock.SlotLockState;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class SlotLockClient {

    private static final String CATEGORY = "key.categories.slotlock";

    public static final KeyBinding KEY_LOCK_HOTBAR = new KeyBinding(
        "key.slotlock.hotbar",
        Keyboard.KEY_LBRACKET,
        CATEGORY);

    public static final KeyBinding KEY_LOCK_OFFHAND = new KeyBinding(
        "key.slotlock.offhand",
        Keyboard.KEY_RBRACKET,
        CATEGORY);

    private static Path configPath;

    private SlotLockClient() {}

    public static void init(File configDir) {
        if (configDir != null) {
            configPath = new File(configDir, SlotLockConfig.FILE_NAME).toPath();
            SlotLockConfig.load(configPath);
        }
        ClientRegistry.registerKeyBinding(KEY_LOCK_HOTBAR);
        ClientRegistry.registerKeyBinding(KEY_LOCK_OFFHAND);
        FMLCommonHandler.instance()
            .bus()
            .register(new SlotLockClient());
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.thePlayer == null) {
            return;
        }

        while (KEY_LOCK_HOTBAR.isPressed()) {
            boolean locked = SlotLockState.toggleHotbarLocked();
            SlotLockConfig.save(configPath);
            sendStatus(mc.thePlayer, locked ? "msg.slotlock.hotbar.locked" : "msg.slotlock.hotbar.unlocked");
        }

        while (KEY_LOCK_OFFHAND.isPressed()) {
            boolean locked = SlotLockState.toggleOffhandLocked();
            SlotLockConfig.save(configPath);
            sendStatus(mc.thePlayer, locked ? "msg.slotlock.offhand.locked" : "msg.slotlock.offhand.unlocked");
        }
    }

    private static void sendStatus(EntityPlayer player, String translationKey) {
        player.addChatMessage(new ChatComponentTranslation(translationKey));
    }
}
