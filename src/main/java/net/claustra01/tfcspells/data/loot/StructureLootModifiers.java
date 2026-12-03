package net.claustra01.tfcspells.data.loot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import net.claustra01.tfcspells.TFCSpells;
import net.claustra01.tfcspells.loot.StructureRewardCatalog;
import net.claustra01.tfcspells.loot.StructureRewardLootModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

public final class StructureLootModifiers extends GlobalLootModifierProvider {
    public StructureLootModifiers(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, TFCSpells.MOD_ID);
    }

    @Override
    protected void start() {
        StructureRewardCatalog.tables().forEach((table, profile) -> {
            ResourceLocation id = table.location();
            var conditions = new LootItemCondition[] {LootTableIdCondition.builder(id).build()};
            add(id.getNamespace() + "/" + id.getPath(),
                    new StructureRewardLootModifier(conditions, profile, enchantments(id)));
        });
    }

    private Map<ResourceLocation, LootItemFunction> enchantments(ResourceLocation table) {
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        Map<ResourceLocation, LootItemFunction> result = new TreeMap<>();
        LootProvenance.enchantments(originalTable(table)).forEach((item, function) ->
                result.put(item, LootItemFunctions.ROOT_CODEC.parse(ops, function)
                        .getOrThrow(error -> new IllegalStateException(
                                "Invalid loot function for " + item + " in " + table + ": " + error))));
        return result;
    }

    private static JsonObject originalTable(ResourceLocation table) {
        var mod = ModList.get().getModFileById(table.getNamespace());
        if (mod == null) {
            throw new IllegalStateException("Missing source mod for " + table);
        }
        Path path = mod.getFile().findResource("data", table.getNamespace(), "loot_table", table.getPath() + ".json");
        try (var reader = Files.newBufferedReader(path)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read source loot table " + table, exception);
        }
    }
}
