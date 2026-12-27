// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import dev.soulcatcherplus.api.SoulAdapter;
import dev.soulcatcherplus.api.SoulAdapters;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

final class CataclysmScyllaAdapter implements SoulAdapter {
    static void register() {
        ResourceLocation scylla = new ResourceLocation("cataclysm", "scylla");
        if (ForgeRegistries.ENTITY_TYPES.containsKey(scylla)) {
            SoulAdapters.register(scylla, new CataclysmScyllaAdapter());
        }
    }

    @Override public CompoundTag previewData(CompoundTag snapshot) {
        CompoundTag preview = SoulAdapter.super.previewData(snapshot);
        // Missing Act puts Scylla in her dormant anchor pose. Detached previews never tick awake.
        preview.putBoolean("Act", true);
        return preview;
    }
}
