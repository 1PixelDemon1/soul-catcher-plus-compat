// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Combined development addon; all third-party creature mods remain optional. */
@Mod(CompatAddon.ID)
public final class CompatAddon {
    public static final String ID = "soulcatcherplus_compat";

    public CompatAddon() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            MinecraftForge.EVENT_BUS.register(CompanionTerrain.class);
            if (ModList.get().isLoaded("twilightforest")) TwilightForestCompat.register();
            if (ModList.get().isLoaded("iceandfire")) IceAndFireCompat.register();
            if (ModList.get().isLoaded("cataclysm")) MinecraftForge.EVENT_BUS.register(CataclysmCompat.class);
            org.apache.logging.log4j.LogManager.getLogger().info("Soul Catcher Plus integration addon initialized");
        });
    }
}
