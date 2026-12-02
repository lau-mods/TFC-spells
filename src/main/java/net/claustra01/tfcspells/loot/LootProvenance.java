package net.claustra01.tfcspells.loot;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootTable;

public final class LootProvenance {
    private LootProvenance() {
    }

    /**
     * Reads the source JSON of a loot table. Loot generation itself never copies this file;
     * the raw form is used only to recover the enchantment function that produced a stack.
     */
    @Nullable
    public static JsonObject rawTable(MinecraftServer server, ResourceKey<LootTable> table) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(
                table.location().getNamespace(), "loot_table/" + table.location().getPath() + ".json");
        return server.getResourceManager().getResource(file)
                .map(LootProvenance::read)
                .orElse(null);
    }

    /**
     * Returns the enchantment function that generated the item when exactly one entry for
     * that item exists in the source table. Several entries make the provenance ambiguous.
     */
    @Nullable
    public static JsonObject enchantSource(MinecraftServer server, ResourceKey<LootTable> table, Item item) {
        JsonObject source = rawTable(server, table);
        if (source == null || !source.has("pools")) {
            return null;
        }
        String itemId = BuiltInRegistries.ITEM.getKey(item).toString();
        List<JsonObject> entries = new ArrayList<>();
        for (JsonElement pool : source.getAsJsonArray("pools")) {
            if (!pool.getAsJsonObject().has("entries")) {
                continue;
            }
            for (JsonElement entry : pool.getAsJsonObject().getAsJsonArray("entries")) {
                JsonObject object = entry.getAsJsonObject();
                if (object.has("name") && object.get("name").getAsString().equals(itemId)) {
                    entries.add(object);
                }
            }
        }
        if (entries.size() != 1 || !entries.getFirst().has("functions")) {
            return null;
        }
        for (JsonElement function : entries.getFirst().getAsJsonArray("functions")) {
            JsonObject object = function.getAsJsonObject();
            if (object.has("function") && isEnchantFunction(object.get("function").getAsString())) {
                return object;
            }
        }
        return null;
    }

    private static boolean isEnchantFunction(String function) {
        return function.equals("minecraft:enchant_with_levels")
                || function.equals("minecraft:enchant_randomly")
                || function.equals("minecraft:set_enchantments");
    }

    @Nullable
    private static JsonObject read(Resource resource) {
        try (Reader reader = resource.openAsReader()) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException | RuntimeException exception) {
            return null;
        }
    }
}
