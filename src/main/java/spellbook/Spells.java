package spellbook;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class Spells {
    public record Spell(String description, Consumer<ServerPlayer> action) {}
    public static final Map<String, Spell> ALL = new LinkedHashMap<>();

    private static void add(String name, String description, Consumer<ServerPlayer> action) {
        ALL.put(name, new Spell(description, action));
    }

    static {
        add("bibidi-boo", "Others lose 5 hearts", p -> wave(p));
        add("kneel", "Freezes all near you", p -> Kneel.cast(p));
        add("zoomara", "Run fast", p -> self(p, MobEffects.MOVEMENT_SPEED, 2, 30));
        add("leapio", "Jump high", p -> self(p, MobEffects.JUMP, 3, 30));
        add("digora", "Mine fast", p -> self(p, MobEffects.DIG_SPEED, 2, 60));
        add("brutus", "Hit harder", p -> self(p, MobEffects.DAMAGE_BOOST, 1, 45));
        add("mendara", "Regrow health", p -> self(p, MobEffects.REGENERATION, 2, 15));
        add("ironhide", "Take less damage", p -> self(p, MobEffects.DAMAGE_RESISTANCE, 1, 45));
        add("emberward", "Resist fire", p -> self(p, MobEffects.FIRE_RESISTANCE, 0, 120));
        add("gillia", "Breathe underwater", p -> self(p, MobEffects.WATER_BREATHING, 0, 120));
        add("vanisho", "Turn invisible", p -> self(p, MobEffects.INVISIBILITY, 0, 45));
        add("owlsight", "See in the dark", p -> self(p, MobEffects.NIGHT_VISION, 0, 180));
        add("featherin", "Fall slowly", p -> self(p, MobEffects.SLOW_FALLING, 0, 60));
        add("heartio", "Extra hearts", p -> self(p, MobEffects.HEALTH_BOOST, 4, 120));
        add("aegis", "Golden hearts", p -> self(p, MobEffects.ABSORPTION, 3, 90));
        add("fortuna", "Better luck", p -> self(p, MobEffects.LUCK, 2, 300));
        add("tidecall", "Ocean power", p -> self(p, MobEffects.CONDUIT_POWER, 0, 120));
        add("finnara", "Swim fast", p -> self(p, MobEffects.DOLPHINS_GRACE, 0, 90));
        add("herolia", "Villager discounts", p -> self(p, MobEffects.HERO_OF_THE_VILLAGE, 1, 300));
        add("satia", "Stay well fed", p -> self(p, MobEffects.SATURATION, 0, 5));
        add("mooshra", "Summons a mooshroom", p -> summon(p, EntityType.MOOSHROOM));
        add("sluggo", "Slow nearby foes", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 3))));
        add("venoma", "Poison nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1))));
        add("witherus", "Wither nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1))));
        add("feeblo", "Weaken nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 1))));
        add("noxia", "Blind nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0))));
        add("dizzia", "Dizzy nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 240, 0))));
        add("floatus", "Nearby float up", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 120, 0))));
        add("revealo", "Nearby glow", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0))));
        add("starvix", "Make nearby hungry", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 400, 2))));
        add("gloomra", "Darkness nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 240, 0))));
        add("tiredo", "Tire nearby", p -> others(p, 15, e -> e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 2))));
        add("wolfen", "Summons a wolf", p -> summon(p, EntityType.WOLF));
        add("meowra", "Summons a cat", p -> summon(p, EntityType.CAT));
        add("golemus", "Summons a iron golem", p -> summon(p, EntityType.IRON_GOLEM));
        add("frostling", "Summons a snow golem", p -> summon(p, EntityType.SNOW_GOLEM));
        add("moora", "Summons a cow", p -> summon(p, EntityType.COW));
        add("oinkus", "Summons a pig", p -> summon(p, EntityType.PIG));
        add("baaro", "Summons a sheep", p -> summon(p, EntityType.SHEEP));
        add("cluckio", "Summons a chicken", p -> summon(p, EntityType.CHICKEN));
        add("gallopo", "Summons a horse", p -> summon(p, EntityType.HORSE));
        add("buzzara", "Summons a bee", p -> summon(p, EntityType.BEE));
        add("hoppus", "Summons a rabbit", p -> summon(p, EntityType.RABBIT));
        add("foxara", "Summons a fox", p -> summon(p, EntityType.FOX));
        add("pandora", "Summons a panda", p -> summon(p, EntityType.PANDA));
        add("ribbito", "Summons a frog", p -> summon(p, EntityType.FROG));
        add("axolia", "Summons a axolotl", p -> summon(p, EntityType.AXOLOTL));
        add("breadus", "Get bread", p -> item(p, Items.BREAD, 8));
        add("applora", "Get a golden apple", p -> item(p, Items.GOLDEN_APPLE, 1));
        add("torchio", "Get torches", p -> item(p, Items.TORCH, 32));
        add("arrowra", "Get arrows", p -> item(p, Items.ARROW, 32));
        add("woodus", "Get logs", p -> item(p, Items.OAK_LOG, 16));
        add("stonera", "Get cobblestone", p -> item(p, Items.COBBLESTONE, 32));
        add("ferrum", "Get iron", p -> item(p, Items.IRON_INGOT, 3));
        add("aurum", "Get gold", p -> item(p, Items.GOLD_INGOT, 3));
        add("gemmora", "Get emeralds", p -> item(p, Items.EMERALD, 3));
        add("sparkium", "Get a diamond", p -> item(p, Items.DIAMOND, 1));
        add("pearlio", "Get ender pearls", p -> item(p, Items.ENDER_PEARL, 4));
        add("boomstick", "Get rockets", p -> item(p, Items.FIREWORK_ROCKET, 16));
        add("cakeora", "Get a cake", p -> item(p, Items.CAKE, 1));
        add("cookio", "Get cookies", p -> item(p, Items.COOKIE, 16));
        add("boatus", "Get a boat", p -> item(p, Items.OAK_BOAT, 1));
        add("bucketo", "Get water", p -> item(p, Items.WATER_BUCKET, 1));
        add("sunnaro", "Clear the weather", p -> p.serverLevel().getServer().overworld().setWeatherParameters(12000, 0, false, false));
        add("rainora", "Make it rain", p -> p.serverLevel().getServer().overworld().setWeatherParameters(0, 6000, true, false));
        add("tempest", "Start a storm", p -> p.serverLevel().getServer().overworld().setWeatherParameters(0, 6000, true, true));
        add("dawnus", "Turn to morning", p -> time(p, 1000));
        add("noonara", "Turn to noon", p -> time(p, 6000));
        add("duskio", "Turn to sunset", p -> time(p, 12000));
        add("moonrise", "Turn to midnight", p -> time(p, 18000));
        add("zappo", "Lightning where aimed", p -> EntityType.LIGHTNING_BOLT.spawn(p.serverLevel(), aim(p), MobSpawnType.COMMAND));
        add("thundara", "Lightning on foes", p -> others(p, 12, e -> EntityType.LIGHTNING_BOLT.spawn(p.serverLevel(), e.blockPosition(), MobSpawnType.COMMAND)));
        add("kaboomi", "Blast where aimed", p -> boom(p));
        add("blinkus", "Teleport where aimed", p -> { BlockPos t = aim(p).above(); p.teleportTo(t.getX() + 0.5, t.getY(), t.getZ() + 0.5); p.resetFallDistance(); });
        add("skylaunch", "Launch yourself up", p -> { fling(p, 0, 1.8, 0); self(p, MobEffects.SLOW_FALLING, 0, 15); });
        add("dashio", "Dash forward", p -> { Vec3 v = p.getLookAngle().scale(2.2); fling(p, v.x, 0.4, v.z); });
        add("repello", "Push foes away", p -> others(p, 10, e -> { Vec3 v = e.position().subtract(p.position()).normalize().scale(2); fling(e, v.x, 0.6, v.z); }));
        add("magneto", "Pull foes closer", p -> others(p, 20, e -> { Vec3 v = p.position().subtract(e.position()).normalize().scale(1.4); fling(e, v.x, 0.4, v.z); }));
        add("upsido", "Toss foes upward", p -> others(p, 12, e -> fling(e, 0, 1.4, 0)));
        add("infernus", "Set foes on fire", p -> others(p, 10, e -> e.igniteForSeconds(6)));
        add("glacio", "Freeze foes", p -> others(p, 10, e -> e.setTicksFrozen(600)));
        add("smitus", "Hurt nearby foes", p -> others(p, 8, e -> e.hurt(p.damageSources().magic(), 8)));
        add("swapio", "Swap with a creature", p -> swap(p));
        add("gatherum", "Pull dropped items", p -> { for (var i : p.serverLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(20))) i.teleportTo(p.getX(), p.getY(), p.getZ()); });
        add("quenchio", "Put out your fire", p -> p.clearFire());
        add("healara", "Full health", p -> p.setHealth(p.getMaxHealth()));
        add("feastio", "Full hunger", p -> { p.getFoodData().setFoodLevel(20); p.getFoodData().setSaturation(10); });
        add("purify", "Clear your effects", p -> p.removeAllEffects());
        add("wisdomus", "Gain 5 levels", p -> p.giveExperienceLevels(5));
        add("fixara", "Repair held items", p -> { p.getMainHandItem().setDamageValue(0); p.getOffhandItem().setDamageValue(0); });
        add("homeward", "Go to world spawn", p -> home(p));
        add("webbora", "Web where aimed", p -> place(p, aim(p).above(), Blocks.COBWEB));
        add("lumos", "Light where aimed", p -> place(p, aim(p).above(), Blocks.TORCH));
        add("bloomio", "Flowers around you", p -> { for (BlockPos b : BlockPos.betweenClosed(p.blockPosition().offset(-3, 0, -3), p.blockPosition().offset(3, 0, 3))) if (p.getRandom().nextInt(4) == 0) place(p, b.immutable(), Blocks.POPPY); });
        add("bridgeo", "Glass under feet", p -> { for (BlockPos b : BlockPos.betweenClosed(p.blockPosition().offset(-2, -1, -2), p.blockPosition().offset(2, -1, 2))) place(p, b.immutable(), Blocks.GLASS); });
        add("wallum", "Stone wall ahead", p -> wall(p));
        add("shellora", "Glass shield dome", p -> dome(p));
        add("snowfall", "Snow around you", p -> { for (BlockPos b : BlockPos.betweenClosed(p.blockPosition().offset(-4, 0, -4), p.blockPosition().offset(4, 0, 4))) place(p, b.immutable(), Blocks.SNOW); });
        add("confettio", "Firework sparkles", p -> p.serverLevel().sendParticles(ParticleTypes.FIREWORK, p.getX(), p.getY() + 2, p.getZ(), 200, 1, 1, 1, 0.2));
        add("heartburst", "A burst of hearts", p -> p.serverLevel().sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.5, p.getZ(), 40, 1.5, 1, 1.5, 0));
    }

    /** Every other player loses 5 full hearts. */
    private static void wave(ServerPlayer caster) {
        for (ServerPlayer p : List.copyOf(caster.server.getPlayerList().getPlayers())) {
            if (p == caster || p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
            if (p.getHealth() > 10) p.setHealth(p.getHealth() - 10);
            else p.hurt(p.damageSources().genericKill(), Float.MAX_VALUE);
        }
    }

    private static void self(ServerPlayer p, Holder<MobEffect> effect, int level, int seconds) {
        p.addEffect(new MobEffectInstance(effect, seconds * 20, level));
    }

    private static void others(ServerPlayer p, double radius, Consumer<LivingEntity> action) {
        p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(radius),
                e -> e != p && e.isAlive() && !e.isSpectator()).forEach(action);
    }

    private static void summon(ServerPlayer p, EntityType<?> type) {
        type.spawn(p.serverLevel(), p.blockPosition().relative(p.getDirection(), 2), MobSpawnType.COMMAND);
    }

    private static void item(ServerPlayer p, Item item, int count) {
        p.getInventory().placeItemBackInInventory(new ItemStack(item, count));
    }

    private static void time(ServerPlayer p, long time) {
        ServerLevel world = p.server.overworld();
        world.setDayTime(world.getDayTime() / 24000 * 24000 + 24000 + time);
    }

    private static BlockPos aim(ServerPlayer p) {
        return BlockPos.containing(p.pick(40, 1.0f, false).getLocation().subtract(p.getLookAngle().scale(0.05))).below();
    }

    private static void boom(ServerPlayer p) {
        Vec3 t = p.pick(40, 1.0f, false).getLocation();
        p.serverLevel().explode(p, t.x, t.y, t.z, 3.0f, Level.ExplosionInteraction.NONE);
    }

    private static void fling(Entity e, double x, double y, double z) {
        e.setDeltaMovement(x, y, z);
        e.hurtMarked = true;
    }

    private static void swap(ServerPlayer p) {
        p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(20), e -> e != p && e.isAlive())
                .stream().findFirst().ifPresent(e -> {
                    Vec3 mine = p.position();
                    p.teleportTo(e.getX(), e.getY(), e.getZ());
                    e.teleportTo(mine.x, mine.y, mine.z);
                });
    }

    private static void home(ServerPlayer p) {
        ServerLevel world = p.server.overworld();
        BlockPos s = world.getSharedSpawnPos();
        p.teleportTo(world, s.getX() + 0.5, s.getY() + 0.5, s.getZ() + 0.5, p.getYRot(), p.getXRot());
    }

    /** Only fills empty space, so spells never destroy builds. */
    private static void place(ServerPlayer p, BlockPos pos, Block block) {
        ServerLevel level = p.serverLevel();
        if (level.getBlockState(pos).isAir() && block.defaultBlockState().canSurvive(level, pos))
            level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    private static void wall(ServerPlayer p) {
        BlockPos middle = p.blockPosition().relative(p.getDirection(), 3);
        for (int side = -2; side <= 2; side++)
            for (int up = 0; up < 3; up++)
                place(p, middle.relative(p.getDirection().getClockWise(), side).above(up), Blocks.COBBLESTONE);
    }

    private static void dome(ServerPlayer p) {
        BlockPos c = p.blockPosition();
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-3, 0, -3), c.offset(3, 3, 3))) {
            double d = Math.sqrt(b.distSqr(c));
            if (d >= 2.5 && d < 3.5) place(p, b.immutable(), Blocks.GLASS);
        }
    }
}
