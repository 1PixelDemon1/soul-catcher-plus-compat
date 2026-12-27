// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

/** Blocks terrain damage from supported companion integrations and their attacks. */
public final class CompanionTerrain {
    // Older builds stored a boolean without the originating integration.
    private static final String LEGACY_PROTECTED_ATTACK = "scp_compat_twilight_protected_attack";
    private static final String ATTACK_INTEGRATION = "scp_compat_attack_integration";

    public static boolean isProtectedSoul(Entity entity) {
        String id = soulIntegration(entity);
        return id != null && IntegrationSettings.enabled(id);
    }

    private static String soulIntegration(Entity entity) {
        if (entity == null || !CompanionBrain.isSoul(entity)) return null;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (type == null) return null;
        String id = IntegrationSettings.idForMod(type.getNamespace());
        if (id == null) return null;
        if (id.equals("twilightforest") || id.equals("aquamirae") || id.equals("iceandfire")) return id;
        if (id.equals("mutantmonsters") && (type.getPath().equals("mutant_creeper") || type.getPath().equals("creeper_minion"))) return id;
        return null;
    }

    private static String attackIntegration(Entity source) {
        String saved = dev.soulcatcherplus.SoulData.of(source).getString(ATTACK_INTEGRATION);
        if (!saved.isEmpty()) return saved;
        String id = soulIntegration(source);
        if (id == null && source instanceof Projectile projectile) id = soulIntegration(projectile.getOwner());
        if (id == null && dev.soulcatcherplus.SoulData.of(source).getBoolean(LEGACY_PROTECTED_ATTACK)) {
            var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(source.getType());
            if (type != null) id = IntegrationSettings.idForMod(type.getNamespace());
        }
        return id;
    }

    public static boolean protectsTerrain(Entity source) {
        if (source == null) return false;
        String id = attackIntegration(source);
        if (id != null) return IntegrationSettings.enabled(id);
        // Keep old unattributed projectiles safe unless an installed integration was switched off.
        return dev.soulcatcherplus.SoulData.of(source).getBoolean(LEGACY_PROTECTED_ATTACK)
            && !IntegrationSettings.hasDisabledInstalledIntegration();
    }

    public static void protectAttack(Entity attack, Entity source) {
        if (source == null) return;
        String id = attackIntegration(source);
        if (id != null && IntegrationSettings.enabled(id)) dev.soulcatcherplus.SoulData.of(attack).putString(ATTACK_INTEGRATION, id);
        else if (id == null && protectsTerrain(source)) dev.soulcatcherplus.SoulData.of(attack).putBoolean(LEGACY_PROTECTED_ATTACK, true);
    }

    private CompanionTerrain() {}
}
