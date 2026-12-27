// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.IceAndFireCompat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** TNT-fed worms attribute the explosion to the thrower, so inspect the worm at its call site. */
@Pseudo
@Mixin(targets = "com.iafabric.entity.EntityDeathWorm")
public abstract class IceAndFireDeathWormMixin {
    @Redirect(method = "aiStep", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion explode(Level world, Entity source, double x, double y, double z, float strength,
            Level.ExplosionInteraction mode) {
        boolean soul = IceAndFireCompat.isSoul((Entity)(Object)this);
        return world.explode(source, x, y, z, strength, soul ? Level.ExplosionInteraction.NONE : mode);
    }
}
