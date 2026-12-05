// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class CataclysmCompat {
    private static final String TERRAIN_SAFE = "scp_compat_cataclysm_terrain_safe";

    public static boolean isOwner(Entity boss, Entity target) {
        return target instanceof PlayerEntity && CompanionBrain.isSoul(boss)
            && target.getUUID().equals(CompanionBrain.owner(boss));
    }

    private static boolean isIgnisFireball(Entity entity) {
        return isType(entity, "ignis_fireball") || isType(entity, "ignis_abyss_fireball");
    }

    private static boolean isType(Entity entity, String path) {
        if (entity == null) return false;
        ResourceLocation id = entity.getType().getRegistryName();
        return id != null && id.getNamespace().equals("cataclysm") && id.getPath().equals(path);
    }

    private static boolean hasSoulCaster(ProjectileEntity projectile) {
        Entity caster = projectile.getOwner();
        return caster != null && CompanionBrain.isSoul(caster);
    }

    public static boolean protectsTerrain(ProjectileEntity projectile) {
        return projectile.getPersistentData().getBoolean(TERRAIN_SAFE) || hasSoulCaster(projectile);
    }

    @SubscribeEvent
    public static void rememberCaster(EntityJoinWorldEvent event) {
        if (event.getWorld().isClientSide || !(event.getEntity() instanceof ProjectileEntity projectile)) return;
        if ((isIgnisFireball(projectile) || isType(projectile, "lava_bomb")) && hasSoulCaster(projectile))
            projectile.getPersistentData().putBoolean(TERRAIN_SAFE, true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void suppressFire(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getExploder() instanceof ProjectileEntity projectile
                && isIgnisFireball(projectile) && protectsTerrain(projectile)) {
            // 1.16 uses this same list to place fire, even with Explosion.Mode.NONE.
            event.getAffectedBlocks().clear();
        }
    }

    private CataclysmCompat() {}
}
