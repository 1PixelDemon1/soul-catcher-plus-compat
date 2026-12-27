// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat.mixin;

import com.iafabric.entity.EntityDragonBase;
import dev.soulcatcherplus.addon.compat.IceAndFireCompat;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Suppress terrain mutations without changing charge radius or breath entity damage. */
@Pseudo
@Mixin(targets = "com.iafabric.entity.IafDragonDestructionManager")
public abstract class IceAndFireDragonDestructionMixin {
    // Block passes are separate from the native damage and status-effect loops.
    @Redirect(method = {"destroyAreaFire", "destroyAreaIce", "destroyAreaLightning",
            "destroyAreaFireCharge", "destroyAreaIceCharge", "destroyAreaLightningCharge"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;betweenClosedStream(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)Ljava/util/stream/Stream;"))
    private static Stream<BlockPos> terrain(BlockPos from, BlockPos to, Level world, BlockPos center, EntityDragonBase dragon) {
        return IceAndFireCompat.isSoul(dragon) ? Stream.empty() : BlockPos.betweenClosedStream(from, to);
    }

    @com.llamalad7.mixinextras.injector.v2.WrapWithCondition(
        method = {"destroyAreaFireCharge", "destroyAreaIceCharge", "destroyAreaLightningCharge"},
        at = @At(value = "INVOKE", target = "Lcom/iafabric/entity/IafDragonDestructionManager;destroyBlocks(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;IIID)V"))
    private static boolean allowChargeDamage(Level level, BlockPos pos, int x, int y, int z, double radius,
            Level world, BlockPos center, EntityDragonBase dragon) {
        return !IceAndFireCompat.isSoul(dragon);
    }
}
