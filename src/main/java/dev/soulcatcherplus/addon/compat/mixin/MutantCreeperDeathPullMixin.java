// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "chumbanotz.mutantbeasts.entity.mutant.MutantCreeperEntity", remap = false)
public abstract class MutantCreeperDeathPullMixin {
    @ModifyArg(method = {"tickDeath()V", "func_70609_aI()V"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/World;getEntities(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/function/Predicate;)Ljava/util/List;"),
        index = 2, remap = false, require = 0)
    private Predicate<Entity> soulcatcherplus$excludePlayersOfficial(Predicate<Entity> selector) {
        return soulcatcherplus$excludePlayers(selector);
    }

    @ModifyArg(method = {"tickDeath()V", "func_70609_aI()V"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/World;func_175674_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/function/Predicate;)Ljava/util/List;"),
        index = 2, remap = false, require = 0)
    private Predicate<Entity> soulcatcherplus$excludePlayersSrg(Predicate<Entity> selector) {
        return soulcatcherplus$excludePlayers(selector);
    }

    @Unique
    private Predicate<Entity> soulcatcherplus$excludePlayers(Predicate<Entity> selector) {
        if (!CompanionBrain.isSoul((Entity)(Object)this)) return selector;
        return selector.and(target -> !(target instanceof PlayerEntity));
    }
}
