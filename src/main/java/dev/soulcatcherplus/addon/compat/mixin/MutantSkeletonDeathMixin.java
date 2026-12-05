// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "chumbanotz.mutantbeasts.entity.mutant.MutantSkeletonEntity", remap = false)
public abstract class MutantSkeletonDeathMixin {
    @Redirect(method = {"die", "func_70645_a"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/World;addFreshEntity(Lnet/minecraft/entity/Entity;)Z"), remap = false, require = 0)
    private boolean soulcatcherplus$omitPartsOfficial(World world, Entity part) {
        return soulcatcherplus$spawnPart(world, part);
    }

    @Redirect(method = {"die", "func_70645_a"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/World;func_217376_c(Lnet/minecraft/entity/Entity;)Z"), remap = false, require = 0)
    private boolean soulcatcherplus$omitPartsSrg(World world, Entity part) {
        return soulcatcherplus$spawnPart(world, part);
    }

    @Unique
    private boolean soulcatcherplus$spawnPart(World world, Entity part) {
        return !CompanionBrain.isSoul((Entity)(Object)this) && world.addFreshEntity(part);
    }
}
