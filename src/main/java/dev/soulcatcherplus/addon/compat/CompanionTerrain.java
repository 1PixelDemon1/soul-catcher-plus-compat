// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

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
        var type = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (type == null) return null;
        String id = IntegrationSettings.idForMod(type.getNamespace());
        if (id == null) return null;
        if (id.equals("twilightforest") || id.equals("aquamirae") || id.equals("mowziesmobs") || id.equals("cataclysm")) return id;
        if (id.equals("mutantmonsters") && (type.getPath().equals("mutant_creeper") || type.getPath().equals("creeper_minion"))) return id;
        return null;
    }

    private static String attackIntegration(Entity source) {
        String saved = source.getPersistentData().getString(ATTACK_INTEGRATION);
        if (!saved.isEmpty()) return saved;
        String id = soulIntegration(source);
        if (id == null && source instanceof Projectile projectile) id = soulIntegration(projectile.getOwner());
        if (id == null && source.getPersistentData().getBoolean(LEGACY_PROTECTED_ATTACK)) {
            var type = ForgeRegistries.ENTITY_TYPES.getKey(source.getType());
            if (type != null) id = IntegrationSettings.idForMod(type.getNamespace());
        }
        return id;
    }

    public static boolean protectsTerrain(Entity source) {
        if (source == null) return false;
        String id = attackIntegration(source);
        if (id != null) return IntegrationSettings.enabled(id);
        // Keep old unattributed projectiles safe unless an installed integration was switched off.
        return source.getPersistentData().getBoolean(LEGACY_PROTECTED_ATTACK)
            && !IntegrationSettings.hasDisabledInstalledIntegration();
    }

    public static void protectAttack(Entity attack, Entity source) {
        if (source == null) return;
        String id = attackIntegration(source);
        if (id != null && IntegrationSettings.enabled(id)) attack.getPersistentData().putString(ATTACK_INTEGRATION, id);
        else if (id == null && protectsTerrain(source)) attack.getPersistentData().putBoolean(LEGACY_PROTECTED_ATTACK, true);
    }

    @SubscribeEvent
    public static void rememberProjectileSource(EntityJoinLevelEvent event) {
        // Projectiles can outlive their shooter or have their owner changed by reflection.
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Projectile projectile) {
            protectAttack(projectile, projectile.getOwner());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void griefing(EntityMobGriefingEvent event) {
        if (protectsTerrain(event.getEntity())) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void explosion(ExplosionEvent.Detonate event) {
        var explosion = event.getExplosion();
        if (protectsTerrain(explosion.getDirectSourceEntity()) || protectsTerrain(explosion.getIndirectSourceEntity())) {
            event.getAffectedBlocks().clear();
        }
    }

    private CompanionTerrain() {}
}
