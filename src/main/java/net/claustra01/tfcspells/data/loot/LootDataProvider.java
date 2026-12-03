package net.claustra01.tfcspells.data.loot;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.claustra01.tfcspells.loot.LootProvenance;
import net.claustra01.tfcspells.loot.StructureRewardCatalog;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

public final class LootDataProvider implements DataProvider {
    private final PackOutput.PathProvider lootTables;
    private final PackOutput.PathProvider lootModifiers;

    public LootDataProvider(PackOutput output) {
        this.lootTables = output.createPathProvider(PackOutput.Target.DATA_PACK, "loot_table");
        this.lootModifiers = output.createPathProvider(PackOutput.Target.DATA_PACK, "loot_modifiers");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        writes.add(save(output, lootTables.json(id("tfcspells", "test/counts")), counts()));
        writes.add(save(output, lootTables.json(id("tfcspells", "test/shared_pool")), sharedPool()));
        writes.add(save(output, lootTables.json(id("tfcspells", "test/ordinary_parent")), parent()));
        writes.add(save(output, lootTables.json(id("tfcspells", "test/vault_parent")), parent()));
        writes.add(save(output, lootTables.json(id("tfcspells", "test/enchanted_sword")), enchantedSword(false)));
        writes.add(save(output, lootTables.json(id("tfcspells", "test/ambiguous_sword")), enchantedSword(true)));
        writes.add(save(output, lootModifiers.json(id("tfcspells", "structure_rewards")), modifier()));
        writes.add(save(output, lootModifiers.json(id("neoforge", "global_loot_modifiers")), globalModifiers()));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "TFCSpells loot data";
    }

    private static CompletableFuture<?> save(CachedOutput output, Path path, JsonObject json) {
        return DataProvider.saveStable(output, json, path);
    }

    private static JsonObject counts() {
        JsonObject first = new JsonObject();
        first.addProperty("type", "minecraft:item");
        first.addProperty("name", "minecraft:iron_ingot");
        JsonObject count = new JsonObject();
        count.addProperty("type", "minecraft:uniform");
        count.addProperty("min", 5.0);
        count.addProperty("max", 10.0);
        JsonObject setCount = new JsonObject();
        setCount.addProperty("function", "minecraft:set_count");
        setCount.add("count", count);
        first.add("functions", array(setCount));

        JsonObject gold = new JsonObject();
        gold.addProperty("type", "minecraft:item");
        gold.addProperty("name", "minecraft:gold_ingot");
        JsonObject empty = new JsonObject();
        empty.addProperty("type", "minecraft:empty");

        JsonObject firstPool = pool(1, array(first));
        firstPool.addProperty("bonus_rolls", 0);
        JsonObject secondPool = pool(1, array(empty, gold));
        return table(array(firstPool, secondPool));
    }

    private static JsonObject sharedPool() {
        JsonObject iron = new JsonObject();
        iron.addProperty("type", "minecraft:item");
        iron.addProperty("name", "minecraft:iron_ingot");
        JsonObject count = new JsonObject();
        count.addProperty("type", "minecraft:uniform");
        count.addProperty("min", 1.0);
        count.addProperty("max", 3.0);
        JsonObject setCount = new JsonObject();
        setCount.addProperty("function", "minecraft:set_count");
        setCount.add("count", count);
        iron.add("functions", array(setCount));
        JsonObject diamond = new JsonObject();
        diamond.addProperty("type", "minecraft:item");
        diamond.addProperty("name", "minecraft:diamond");
        JsonObject empty = new JsonObject();
        empty.addProperty("type", "minecraft:empty");
        return table(array(pool(1, array(iron, diamond, empty))));
    }

    private static JsonObject parent() {
        JsonObject nested = new JsonObject();
        nested.addProperty("type", "minecraft:loot_table");
        nested.addProperty("value", "tfcspells:test/shared_pool");
        return table(array(pool(1, array(nested))));
    }

    private static JsonObject enchantedSword(boolean ambiguous) {
        JsonObject sword = new JsonObject();
        sword.addProperty("type", "minecraft:item");
        sword.addProperty("name", "minecraft:iron_sword");
        JsonObject levels = new JsonObject();
        levels.addProperty("type", "minecraft:uniform");
        levels.addProperty("min", 5.0);
        levels.addProperty("max", 10.0);
        JsonObject enchant = new JsonObject();
        enchant.addProperty("function", "minecraft:enchant_with_levels");
        enchant.add("levels", levels);
        JsonArray options = new JsonArray();
        options.add("minecraft:sharpness");
        options.add("minecraft:unbreaking");
        options.add("minecraft:mending");
        enchant.add("options", options);
        enchant.addProperty("treasure", true);
        sword.add("functions", array(enchant));
        if (ambiguous) {
            JsonObject other = sword.deepCopy();
            other.getAsJsonArray("functions").get(0).getAsJsonObject().addProperty("levels", 30);
            return table(array(pool(1, array(sword, other))));
        }
        return table(array(pool(1, array(sword))));
    }

    private static JsonObject modifier() {
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "tfcspells:target_structure_reward");
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", "tfcspells:structure_rewards");
        modifier.add("conditions", array(condition));
        JsonObject enchantments = new JsonObject();
        StructureRewardCatalog.queriedLootTables().stream().map(key -> key.location()).sorted().forEach(table -> {
            JsonObject functions = new JsonObject();
            LootProvenance.enchantments(originalTable(table))
                    .forEach((item, function) -> functions.add(item.toString(), function));
            if (!functions.isEmpty()) {
                enchantments.add(table.toString(), functions);
            }
        });
        modifier.add("enchantments", enchantments);
        return modifier;
    }

    private static JsonObject originalTable(ResourceLocation table) {
        var mod = ModList.get().getModFileById(table.getNamespace());
        if (mod == null) {
            throw new IllegalStateException("Missing source mod for " + table);
        }
        Path path = mod.getFile().findResource("data", table.getNamespace(), "loot_table", table.getPath() + ".json");
        try (Reader reader = Files.newBufferedReader(path)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read source loot table " + table, exception);
        }
    }

    private static JsonObject globalModifiers() {
        JsonObject modifiers = new JsonObject();
        modifiers.addProperty("replace", false);
        JsonArray entries = new JsonArray();
        entries.add("tfcspells:structure_rewards");
        modifiers.add("entries", entries);
        return modifiers;
    }

    private static JsonObject table(JsonArray pools) {
        JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:chest");
        table.add("pools", pools);
        return table;
    }

    private static JsonObject pool(int rolls, JsonArray entries) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", rolls);
        pool.add("entries", entries);
        return pool;
    }

    private static JsonArray array(JsonObject... values) {
        JsonArray array = new JsonArray();
        for (JsonObject value : values) {
            array.add(value);
        }
        return array;
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
}
