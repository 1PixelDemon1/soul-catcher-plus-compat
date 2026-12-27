// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import dev.soulcatcherplus.addon.compat.CompanionTerrain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.entity.boss.IBossLootBuffer;

/** Twilight Forest's direct block writes that do not consult the mob griefing rule. */
@Pseudo
@Mixin(targets = {
    "twilightforest.entity.boss.AlphaYeti",
    "twilightforest.entity.boss.Hydra",
    "twilightforest.entity.boss.KnightPhantom",
    "twilightforest.entity.boss.Lich",
    "twilightforest.entity.boss.Minoshroom",
    "twilightforest.entity.boss.Naga",
    "twilightforest.entity.boss.PlateauBoss",
    "twilightforest.entity.boss.SnowQueen",
    "twilightforest.entity.boss.UrGhast",
    "twilightforest.entity.monster.RisingZombie",
    "twilightforest.entity.monster.Troll",
    "twilightforest.entity.monster.UnstableIceCore",
    "twilightforest.entity.ChainBlock",
    "twilightforest.entity.projectile.IceBomb",
    "twilightforest.entity.projectile.MoonwormShot",
    "twilightforest.entity.projectile.NatureBolt"
})
public abstract class TwilightTerrainMixin {
    @Inject(method = {"ripenBer", "transformBlock", "extinguishNearbyCandles",
        "doTerrainEffect", "affectBlocksInAABB", "destroyBlocksInAABB"},
        at = @At("HEAD"), cancellable = true, require = 0)
    private void soulcatcherplus$skipTerrainEffect(CallbackInfo callback) {
        if (CompanionTerrain.protectsTerrain((Entity)(Object)this)) callback.cancel();
    }

    @Redirect(method = "customServerAiStep", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"), require = 0)
    private boolean soulcatcherplus$protectNagaPath(Level level, BlockPos pos, boolean drops) {
        return !CompanionTerrain.protectsTerrain((Entity)(Object)this) && level.destroyBlock(pos, drops);
    }

    @Redirect(method = {"checkDespawn", "aiStep", "makeBlockFall", "hitNearbyEntities", "onHitBlock"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"), require = 0)
    private boolean soulcatcherplus$preventBlockUpdate(Level world, BlockPos pos, BlockState state) {
        return !CompanionTerrain.protectsTerrain((Entity)(Object)this) && world.setBlockAndUpdate(pos, state);
    }

    @Redirect(method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"), require = 0)
    private boolean soulcatcherplus$preventRockRemoval(Level world, BlockPos pos, boolean moving) {
        return !CompanionTerrain.protectsTerrain((Entity)(Object)this) && world.removeBlock(pos, moving);
    }

    @Redirect(method = "remove", at = @At(value = "INVOKE",
        target = "Ltwilightforest/entity/boss/IBossLootBuffer;depositDropsIntoChest(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/server/level/ServerLevel;)V"),
        require = 0)
    private <T extends LivingEntity & IBossLootBuffer> void soulcatcherplus$preventLootChest(T boss, BlockState chest,
            BlockPos pos, ServerLevel level) {
        if (!CompanionTerrain.protectsTerrain(boss)) IBossLootBuffer.depositDropsIntoChest(boss, chest, pos, level);
    }

    // The attack still spawns even though its source block stays in place.
    @ModifyArg(method = "makeBlockFall", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"),
        index = 0, require = 0)
    private Entity soulcatcherplus$protectFallingIce(Entity ice) {
        CompanionTerrain.protectAttack(ice, (Entity)(Object)this);
        // Wild ice starts in the vacated ceiling block. A soul's ice starts below it.
        if (CompanionTerrain.protectsTerrain(ice)) ice.setPos(ice.getX(), ice.getY() - 1, ice.getZ());
        return ice;
    }
}
