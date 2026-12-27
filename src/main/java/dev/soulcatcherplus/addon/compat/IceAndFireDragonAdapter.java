// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import com.iafabric.entity.EntityDragonBase;
import dev.soulcatcherplus.api.SoulAdapter;
import dev.soulcatcherplus.companion.CompanionBrain;
import dev.soulcatcherplus.data.SoulEntry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/** Color and growth stage identify forms; each stored form retains its captured age. */
public final class IceAndFireDragonAdapter implements SoulAdapter {
    private static final int TICKS_PER_DAY = 24000, DAYS_PER_STAGE = 25, MAX_STAGE = 5;
    private static final int WANDER = 0, ESCORT = 2;
    // DragonAIEscort uses 30 blocks of distance or 8 blocks of elevation.
    private static final double MAX_TAKEOFF_DISTANCE = 30, TAKEOFF_HEIGHT = 8;
    private static final double TAKEOFF_FRACTION = 0.75;
    private static final double FLIGHT_FOLLOW_DISTANCE = 4;

    @Override public double followRange(Mob mob) { return 100; }

    @Override public CompoundTag variantData(CompoundTag snapshot) {
        CompoundTag form = new CompoundTag();
        form.putInt("Variant", snapshot.getInt("Variant"));
        int days = Math.max(0, snapshot.getInt("AgeTicks")) / TICKS_PER_DAY;
        form.putInt("DragonStage", Math.min(MAX_STAGE, days / DAYS_PER_STAGE + 1));
        return form;
    }

    @Override public CompoundTag previewData(CompoundTag snapshot) {
        CompoundTag preview = SoulAdapter.super.previewData(snapshot);
        for (String key : new String[]{"AgeTicks", "Gender"})
            if (snapshot.contains(key)) preview.put(key, snapshot.get(key).copy());
        return preview;
    }

    @Override public void prepareSummon(Mob mob, ServerPlayer owner) {
        EntityDragonBase dragon = (EntityDragonBase) mob;
        dragon.setModelDead(false);
        dragon.modelDeadProgress = 0;
        dragon.setDeathStage(0);
        dragon.setBreathingFire(false);
        dragon.setInSittingPose(false);
        dragon.setCommand(WANDER);
        dragon.hasHomePosition = false;
        dragon.setCrystalBound(false);
        // A previously tamed captured dragon must not retain another player's owner.
        if (dragon.isTame()) dragon.setOwnerUUID(owner.getUUID());
    }

    @Override public void tick(Mob mob, ServerPlayer owner) {
        EntityDragonBase dragon = (EntityDragonBase) mob;
        CompanionBrain.Mode mode = CompanionBrain.mode(mob);
        if (mode != CompanionBrain.Mode.FOLLOW && mode != CompanionBrain.Mode.AGGRESSIVE) {
            if (dragon.getCommand() == ESCORT) {
                dragon.setCommand(WANDER);
                if (dragon.getOwner() == null && canEscort(dragon)) dragon.flightManager.setFlightTarget(null);
            }
            return;
        }

        // Ice and Fire puts wandering dragons to sleep even while a soul follow goal is active.
        if (dragon.getCommand() != ESCORT) dragon.setCommand(ESCORT);
        if (dragon.isSleeping()) dragon.setInSittingPose(false);
        dragon.lookingForRoostAIFlag = false;

        if (canEscort(dragon)) followByAir(dragon, owner);
    }

    private static void followByAir(EntityDragonBase dragon, ServerPlayer owner) {
        double distanceSq = dragon.distanceToSqr(owner);
        if (distanceSq <= FLIGHT_FOLLOW_DISTANCE * FLIGHT_FOLLOW_DISTANCE) return;
        if (!dragon.isFlying() && !dragon.isHovering()) {
            // The soul follow goal takes movement priority over DragonAIEscort, even for tamed dragons.
            double threshold = takeoffDistance(dragon);
            if (distanceSq <= threshold * threshold && owner.getY() - dragon.getY() <= TAKEOFF_HEIGHT) return;
            if (dragon.isChained() || !dragon.isAllowedToTriggerFlight()) return;
            dragon.setHovering(true);
            dragon.hoverTicks = 0;
            dragon.flyTicks = 0;
        }

        // Only wild dragons lack a native escort destination. Give them room to climb before closing in.
        if (dragon.getOwner() == null) {
            dragon.flightManager.setFlightTarget(dragon.isHovering() && owner.onGround()
                ? owner.position().add(0, TAKEOFF_HEIGHT, 0) : owner.getEyePosition());
        }
    }

    private static double takeoffDistance(EntityDragonBase dragon) {
        // CompanionBrain checks for teleport before ticking the adapter. Leave room to start climbing.
        SoulEntry entry = CompanionBrain.activeEntry(dragon);
        int distance = entry == null ? SoulEntry.AUTO_DISTANCE : entry.followTeleportDistance();
        if (distance == SoulEntry.AUTO_DISTANCE) distance = SoulEntry.DEFAULT_FOLLOW_TELEPORT;
        return Math.min(MAX_TAKEOFF_DISTANCE, distance * TAKEOFF_FRACTION);
    }

    private static boolean canEscort(EntityDragonBase dragon) {
        return dragon.flightManager != null && dragon.getTarget() == null
            && !dragon.isVehicle() && !dragon.isPassenger();
    }

    @Override public void configureCompanion(Mob mob) {
        SoulAdapter.super.configureCompanion(mob);
        // Preserve the captured size after summon and on chunk/world reload.
        ((EntityDragonBase) mob).setAgingDisabled(true);
    }
}
