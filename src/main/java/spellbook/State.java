package spellbook;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Saved with the world, so it survives restarts. */
public class State extends SavedData {
    public record Spot(String dimension, double x, double y, double z) {}

    public boolean bookExists = false;
    public final Map<UUID, Spot> kneeling = new HashMap<>();

    public static State get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(new SavedData.Factory<>(State::new, State::load, null), "spellbook");
    }

    private static State load(CompoundTag tag, HolderLookup.Provider registries) {
        State s = new State();
        s.bookExists = tag.getBoolean("bookExists");
        for (Tag t : tag.getList("kneeling", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            s.kneeling.put(c.getUUID("id"), new Spot(c.getString("dim"), c.getDouble("x"), c.getDouble("y"), c.getDouble("z")));
        }
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("bookExists", bookExists);
        ListTag list = new ListTag();
        kneeling.forEach((id, p) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", id);
            c.putString("dim", p.dimension());
            c.putDouble("x", p.x());
            c.putDouble("y", p.y());
            c.putDouble("z", p.z());
            list.add(c);
        });
        tag.put("kneeling", list);
        return tag;
    }
}
