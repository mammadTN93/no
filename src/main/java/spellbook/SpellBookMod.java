package spellbook;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SpellBookMod implements ModInitializer {
    private static final String MARK = "ritual_spellbook";

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Kneel.tick(server);
            if (server.getTickCount() % 10 == 0) checkRitual(server);
        });

        // Cast by typing the spell name in chat while holding the book
        ServerMessageEvents.CHAT_MESSAGE.register((message, player, params) -> {
            if (!holdsBook(player)) return;
            Spells.Spell spell = Spells.ALL.get(message.signedContent().trim().toLowerCase(Locale.ROOT));
            if (spell != null && player.isAlive()) player.server.execute(() -> spell.action().accept(player));
        });

        // Left click a kneeling creature while holding the book to free it
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClientSide && holdsBook(player) && entity instanceof LivingEntity living
                    && Kneel.release(((ServerLevel) world).getServer(), living)) {
                return InteractionResult.SUCCESS; // frees without hurting
            }
            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity.level() instanceof ServerLevel level) Kneel.release(level.getServer(), entity);
        });

        // A dropped book that is removed while still holding its item was destroyed (lava, fire, cactus...)
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof ItemEntity item && isBook(item.getItem())
                    && item.getRemovalReason() != null && item.getRemovalReason().shouldDestroy()) {
                State state = State.get(level.getServer());
                state.bookExists = false;
                state.setDirty();
            }
        });

        // Emergency reset for operators, if the book gets lost some other way
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(Commands.literal("spellbookreset").requires(s -> s.hasPermission(2)).executes(c -> {
                    State state = State.get(c.getSource().getServer());
                    state.bookExists = false;
                    state.setDirty();
                    c.getSource().sendSuccess(() -> Component.literal("The ritual can be used again."), true);
                    return 1;
                })));
    }

    private static boolean isBook(ItemStack stack) {
        return !stack.isEmpty() && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(MARK);
    }

    private static boolean holdsBook(Player player) {
        return isBook(player.getMainHandItem()) || isBook(player.getOffhandItem());
    }

    private static void checkRitual(MinecraftServer server) {
        State state = State.get(server);
        if (state.bookExists) return;
        for (ServerLevel level : server.getAllLevels()) {
            List<ItemEntity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) {
                if (e instanceof ItemEntity item && item.onGround() && item.getItem().is(Items.BOOK)
                        && isAltar(level, item.blockPosition().below())) found.add(item);
            }
            if (found.isEmpty()) continue;

            ItemEntity offering = found.get(0);
            BlockPos altar = offering.blockPosition().below();
            ItemStack rest = offering.getItem().copy();
            rest.shrink(1); // uses up one book only
            if (rest.isEmpty()) offering.discard();
            else offering.setItem(rest);

            EntityType.LIGHTNING_BOLT.spawn(level, altar.north(3), MobSpawnType.COMMAND);
            ItemEntity reward = new ItemEntity(level, altar.getX() + 0.5, altar.getY() + 1.5, altar.getZ() + 0.5, createBook());
            reward.setDeltaMovement(0, 0.2, 0);
            reward.setUnlimitedLifetime(); // never despawns
            level.addFreshEntity(reward);

            state.bookExists = true;
            state.setDirty();
            return;
        }
    }

    /** Iron block with a redstone torch on all four sides. */
    private static boolean isAltar(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).is(Blocks.IRON_BLOCK)) return false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState s = level.getBlockState(pos.relative(side));
            if (!s.is(Blocks.REDSTONE_TORCH) && !s.is(Blocks.REDSTONE_WALL_TORCH)) return false;
        }
        return true;
    }

    private static ItemStack createBook() {
        List<Filterable<Component>> pages = new ArrayList<>();
        StringBuilder page = new StringBuilder();
        int count = 0;
        for (Map.Entry<String, Spells.Spell> spell : Spells.ALL.entrySet()) {
            page.append("§5").append(spell.getKey()).append("§0\n")
                    .append(spell.getValue().description()).append("\n\n");
            if (++count % 3 == 0 || count == Spells.ALL.size()) {
                pages.add(Filterable.passThrough(Component.literal(page.toString())));
                page.setLength(0);
            }
        }
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(Filterable.passThrough("Spell Book"), "The Ritual", 0, pages, true));
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(MARK, true);
        book.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        book.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return book;
    }
}
