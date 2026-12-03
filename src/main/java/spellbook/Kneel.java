package spellbook;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Kneel {
    private static final double RADIUS = 50;
    private static final int SEARCH = 16; // how far to look for a safe block when in the air

    private static void apply(LivingEntity e) {
        give(e, MobEffects.BLINDNESS, 0);
        give(e, MobEffects.DIG_SLOWDOWN, 4);
        give(e, MobEffects.MOVEMENT_SLOWDOWN, 255);
        give(e, MobEffects.GLOWING, 0);
    }

    private static void give(LivingEntity e, Holder<MobEffect> effect, int level) {
        if (!e.hasEffect(effect)) e.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, level));
    }

    public static void cast(ServerPlayer caster) {
        ServerLevel level = caster.serverLevel();
        State state = State.get(caster.server);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(RADIUS),
                x -> x != caster && x.isAlive() && !x.isSpectator() && x.distanceTo(caster) <= RADIUS)) {
            e.stopRiding();
            Vec3 spot = e.position();
            if (!e.onGround()) {
                Vec3 safe = nearestSafe(level, e);
                if (safe != null) spot = safe;
            }
            e.setDeltaMovement(Vec3.ZERO);
            e.teleportTo(spot.x, spot.y, spot.z);
            e.resetFallDistance();
            apply(e);
            state.kneeling.put(e.getUUID(), new State.Spot(level.dimension().location().toString(), spot.x, spot.y, spot.z));
        }
        state.setDirty();
    }

    /** Closest place to stand on top of any solid block (full, slab, trapdoor...), never lava or water. */
    private static Vec3 nearestSafe(ServerLevel level, LivingEntity e) {
        Vec3 best = null;
        double bestDistance = Double.MAX_VALUE;
        BlockPos center = e.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-SEARCH, -SEARCH * 4, -SEARCH), center.offset(SEARCH, SEARCH, SEARCH))) {
            if (pos.getY() < level.getMinBuildHeight() || !level.isLoaded(pos)) continue;
            BlockState block = level.getBlockState(pos);
            if (!block.getFluidState().isEmpty() || block.is(Blocks.MAGMA_BLOCK) || block.is(Blocks.CACTUS)
                    || block.is(Blocks.CAMPFIRE) || block.is(Blocks.SOUL_CAMPFIRE)) continue;
            VoxelShape shape = block.getCollisionShape(level, pos);
            if (shape.isEmpty()) continue;
            Vec3 stand = new Vec3(pos.getX() + 0.5, pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y), pos.getZ() + 0.5);
            double d = stand.distanceToSqr(e.position());
            if (d >= bestDistance) continue;
            var box = e.getBoundingBox().move(stand.subtract(e.position())).deflate(0.001);
            if (!level.noCollision(e, box) || level.containsAnyLiquid(box)) continue;
            best = stand;
            bestDistance = d;
        }
        return best;
    }

    /** Runs every tick: holds kneeling creatures in place (this also stops jumping). */
    public static void tick(MinecraftServer server) {
        State state = State.get(server);
        if (state.kneeling.isEmpty()) return;
        for (ServerLevel level : server.getAllLevels()) {
            String dim = level.dimension().location().toString();
            state.kneeling.forEach((id, p) -> {
                if (!p.dimension().equals(dim)) return;
                Entity entity = level.getEntity(id);
                if (!(entity instanceof LivingEntity e) || !e.isAlive()) return;
                apply(e); // milk can't cure it
                if (e.distanceToSqr(p.x(), p.y(), p.z()) > 0.01) e.teleportTo(p.x(), p.y(), p.z());
                e.setDeltaMovement(Vec3.ZERO);
                e.resetFallDistance();
            });
        }
    }

    public static boolean release(MinecraftServer server, LivingEntity e) {
        State state = State.get(server);
        if (state.kneeling.remove(e.getUUID()) == null) return false;
        e.removeEffect(MobEffects.BLINDNESS);
        e.removeEffect(MobEffects.DIG_SLOWDOWN);
        e.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        e.removeEffect(MobEffects.GLOWING);
        state.setDirty();
        return true;
    }
}
