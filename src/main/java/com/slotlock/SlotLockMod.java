package com.slotlock;

import com.slotlock.client.SlotLockClient;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = SlotLockMod.MODID,
    name = "SlotLock",
    version = Tags.VERSION,
    acceptableRemoteVersions = "*")
public class SlotLockMod {

    public static final String MODID = "slotlock";

    @Mod.EventHandler
    public void onPreInit(FMLPreInitializationEvent event) {
        if (event.getSide().isClient()) {
            SlotLockClient.init(event.getModConfigurationDirectory());
        }
    }
}
