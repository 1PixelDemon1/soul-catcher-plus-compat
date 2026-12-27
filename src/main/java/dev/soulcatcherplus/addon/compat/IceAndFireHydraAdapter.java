// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import dev.soulcatcherplus.api.SoulAdapter;
import net.minecraft.nbt.CompoundTag;

/** Hydra heads are separate renderer layers and need their own saved visual state. */
public final class IceAndFireHydraAdapter implements SoulAdapter {
    @Override public CompoundTag previewData(CompoundTag snapshot) {
        CompoundTag preview = SoulAdapter.super.previewData(snapshot);
        preview.putInt("HeadCount", snapshot.contains("HeadCount") ? snapshot.getIntOr("HeadCount", 0) : 3);
        preview.putInt("SeveredHead", snapshot.contains("SeveredHead") ? snapshot.getIntOr("SeveredHead", 0) : -1);
        return preview;
    }
}
