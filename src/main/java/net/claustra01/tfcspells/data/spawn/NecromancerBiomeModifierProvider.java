package net.claustra01.tfcspells.data.spawn;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;

import net.claustra01.tfcspells.TFCSpells;
import net.claustra01.tfcspells.spawn.NecromancerSpawnRegistration;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

public final class NecromancerBiomeModifierProvider implements DataProvider {
    private final Path output;

    public NecromancerBiomeModifierProvider(PackOutput output) {
        this.output = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve("tfcspells/neoforge/biome_modifier/necromancer_spawns.json");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        JsonObject json = new JsonObject();
        json.addProperty("type", NecromancerSpawnRegistration.ID.toString());
        json.addProperty("biomes", "#" + TFCSpells.MOD_ID + ":necromancer_spawns");
        return DataProvider.saveStable(cachedOutput, json, output);
    }

    @Override
    public String getName() {
        return "TFCSpells necromancer biome modifier";
    }
}
