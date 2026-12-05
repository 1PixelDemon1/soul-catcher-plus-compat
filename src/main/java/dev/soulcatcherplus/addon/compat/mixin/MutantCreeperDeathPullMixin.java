// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.companion.CompanionBrain;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "fuzs.mutantmonsters.world.entity.mutant.MutantCreeper", remap = false)
public abstract class MutantCreeperDeathPullMixin {
    @ModifyArg(method = {"tickDeath()V", "m_6153_()V"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"),
        index = 2, remap = false, require = 0)
    private Predicate<Entity> soulcatcherplus$excludePlayersOfficial(Predicate<Entity> selector) {
        return soulcatcherplus$excludePlayers(selector);
    }

    @ModifyArg(method = {"tickDeath()V", "m_6153_()V"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;m_6249_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"),
        index = 2, remap = false, require = 0)
    private Predicate<Entity> soulcatcherplus$excludePlayersSrg(Predicate<Entity> selector) {
        return soulcatcherplus$excludePlayers(selector);
    }

    @Unique
    private Predicate<Entity> soulcatcherplus$excludePlayers(Predicate<Entity> selector) {
        if (!CompanionBrain.isSoul((Entity)(Object)this)) return selector;
        return selector.and(target -> !(target instanceof Player));
    }
}
