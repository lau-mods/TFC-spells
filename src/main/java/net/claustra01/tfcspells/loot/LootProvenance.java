package net.claustra01.tfcspells.loot;

import java.io.IOException;
import java.io.Reader;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import javax.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.storage.loot.LootTable;

public final class LootProvenance {
    private static final Set<String> ENCHANTMENT_FUNCTIONS = Set.of(
            "minecraft:enchant_with_levels", "minecraft:enchant_randomly", "minecraft:set_enchantments");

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

    /** Collects the original function when every enchanted entry for an equipment item agrees. */
    public static Map<ResourceLocation, JsonObject> enchantments(JsonObject source) {
        Map<ResourceLocation, Set<JsonArray>> candidates = new TreeMap<>();
        for (JsonElement pool : source.getAsJsonArray("pools")) {
            pool.getAsJsonObject().getAsJsonArray("entries")
                    .forEach(entry -> collect(entry.getAsJsonObject(), candidates));
        }
        Map<ResourceLocation, JsonObject> result = new TreeMap<>();
        candidates.forEach((item, functions) -> {
            if (functions.size() == 1 && functions.iterator().next().size() == 1) {
                result.put(item, functions.iterator().next().get(0).getAsJsonObject());
            }
        });
        return result;
    }

    private static void collect(JsonObject entry, Map<ResourceLocation, Set<JsonArray>> candidates) {
        if (entry.has("children")) {
            entry.getAsJsonArray("children").forEach(child -> collect(child.getAsJsonObject(), candidates));
        }
        if (!entry.get("type").getAsString().equals("minecraft:item") || !entry.has("functions")) {
            return;
        }
        ResourceLocation item = ResourceLocation.parse(entry.get("name").getAsString());
        if (EquipmentRules.kind(BuiltInRegistries.ITEM.get(item)) == null) {
            return;
        }

        JsonArray functions = new JsonArray();
        for (JsonElement function : entry.getAsJsonArray("functions")) {
            JsonObject object = function.getAsJsonObject();
            if (ENCHANTMENT_FUNCTIONS.contains(object.get("function").getAsString())) {
                functions.add(object);
            }
        }
        if (!functions.isEmpty()) {
            candidates.computeIfAbsent(item, ignored -> new HashSet<>()).add(functions);
        }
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
