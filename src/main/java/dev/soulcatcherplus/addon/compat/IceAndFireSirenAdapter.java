// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import com.iafabric.entity.EntitySiren;
import dev.soulcatcherplus.api.SoulAdapter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

public final class IceAndFireSirenAdapter implements SoulAdapter {
    @Override public void prepareSummon(Mob mob, ServerPlayer owner) {
        EntitySiren siren = (EntitySiren)mob;
        siren.setAggressive(false);
        siren.setSinging(false);
    }
}
