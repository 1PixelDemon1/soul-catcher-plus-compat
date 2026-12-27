// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton")
public abstract class MutantSkeletonDeathMixin {
    @Redirect(method = "die", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), require = 0)
    private boolean soulcatcherplus$omitParts(Level world, Entity part) {
        return !CompanionBrain.isSoul((Entity)(Object)this) && world.addFreshEntity(part);
    }
}
