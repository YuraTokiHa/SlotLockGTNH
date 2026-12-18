package com.slotlock.mixins;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import cpw.mods.fml.relauncher.FMLLaunchHandler;

@LateMixin
public final class SlotLockLateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.slotlock.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        if (!FMLLaunchHandler.side().isClient()) {
            return Collections.emptyList();
        }
        List<String> mixins = new ArrayList<>();
        if (loadedMods.contains("gtnhlib") && loadedMods.contains("backhand")) {
            mixins.add("MixinSyncedKeybind");
        }
        if (loadedMods.contains("bogosorter")) {
            mixins.add("MixinBogoSorterClient");
            mixins.add("MixinBogoSorterShortcut");
            mixins.add("MixinBogoSorterNetwork");
        }
        return mixins;
    }
}
