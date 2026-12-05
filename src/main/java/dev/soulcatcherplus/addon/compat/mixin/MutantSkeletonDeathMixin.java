// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton", remap = false)
public abstract class MutantSkeletonDeathMixin {
    @Redirect(method = {"die", "m_6667_"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"), remap = false, require = 0)
    private boolean soulcatcherplus$omitPartsOfficial(Level world, Entity part) {
        return soulcatcherplus$spawnPart(world, part);
    }

    @Redirect(method = {"die", "m_6667_"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;m_7967_(Lnet/minecraft/world/entity/Entity;)Z"), remap = false, require = 0)
    private boolean soulcatcherplus$omitPartsSrg(Level world, Entity part) {
        return soulcatcherplus$spawnPart(world, part);
    }

    @Unique
    private boolean soulcatcherplus$spawnPart(Level world, Entity part) {
        return !CompanionBrain.isSoul((Entity)(Object)this) && world.addFreshEntity(part);
    }
}
