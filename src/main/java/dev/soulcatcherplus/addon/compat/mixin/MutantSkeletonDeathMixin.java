// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "fuzs.mutantmonsters.common.world.entity.mutant.MutantSkeleton")
public abstract class MutantSkeletonDeathMixin {
    @Redirect(method = "die", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), require = 0)
    private boolean soulcatcherplus$omitParts(ServerLevel world, Entity part) {
        return !CompanionBrain.isSoul((Entity)(Object)this) && world.addFreshEntity(part);
    }
}
