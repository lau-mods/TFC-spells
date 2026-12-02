package net.claustra01.tfcspells.data.spawn;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import net.claustra01.tfcspells.TFCSpells;
import net.claustra01.tfcspells.spawn.NecromancerSpawnTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Targets every TFC Overworld biome, the TFC equivalent of Iron's {@code #minecraft:is_overworld} target.
 * The burren group comes from TFC's {@code #tfc:is_burren} tag; the remaining terrain biome IDs are listed.
 */
public final class NecromancerBiomeTagProvider extends TagsProvider<Biome> {
    private static final List<String> TFC_OVERWORLD_BIOMES = List.of(
            "active_shield_volcano", "ancient_shield_volcano", "badlands",
            "buttes", "canyons", "cenote_canyons", "cenote_highlands",
            "cenote_hills", "cenote_plains", "cenote_plateau", "cenote_rolling_hills",
            "coastal_dunes", "collisional_mountains", "deep_ocean_atolls", "deep_ocean_trench",
            "deep_ocean", "doline_canyons", "doline_highlands", "doline_hills", "doline_plains",
            "doline_plateau", "doline_rolling_hills", "dormant_shield_volcano", "drumlins",
            "dune_sea", "embayments", "extinct_shield_volcano", "extreme_doline_mountains",
            "extreme_doline_plateau", "glacially_carved_mountains", "glacially_carved_oceanic_mountains",
            "glacially_carved_volcanic_mountains", "glacially_carved_volcanic_oceanic_mountains",
            "glaciated_mountains", "glaciated_oceanic_mountains", "glaciated_shield_volcano",
            "glaciated_volcanic_mountains", "glaciated_volcanic_oceanic_mountains", "grassy_dunes",
            "guano_island", "highlands", "hills", "hoodoos", "ice_sheet_edge",
            "ice_sheet_mountains_edge", "ice_sheet_mountains", "ice_sheet_oceanic_mountains_edge",
            "ice_sheet_oceanic_mountains", "ice_sheet_oceanic", "ice_sheet_shield_volcano",
            "ice_sheet_shore", "ice_sheet_tuyas_edge", "ice_sheet_tuyas",
            "ice_sheet_volcanic_mountains", "ice_sheet_volcanic_oceanic_mountains", "ice_sheet",
            "inverted_patterned_ground", "knob_and_kettle", "lake", "low_canyons", "lowlands",
            "meltwater_lake", "mesas", "mountain_lake", "mountains", "mud_flats", "ocean_atolls",
            "ocean_reef", "ocean_ridge", "ocean", "oceanic_mountain_lake", "oceanic_mountains",
            "oceanic_volcanic_arc", "old_mountain_lake", "old_mountains", "old_shield_volcano_shore",
            "patterned_ground", "plains", "plateau_lake", "plateau_wide", "plateau", "rift_lake",
            "rift_valley", "river_valley", "river", "rocky_plateau", "rocky_shores", "rolling_hills",
            "salt_flats", "salt_marsh", "sea_stacks", "setback_cliffs", "shield_volcano_shore",
            "shilin_canyons", "shilin_highlands", "shilin_hills", "shilin_plains", "shilin_plateau",
            "shore", "stair_step_canyons", "stone_circles", "subglacial_lake",
            "sunken_shield_volcano", "terrace_lower", "terrace_upper", "tidal_flats",
            "tower_karst_bay", "tower_karst_canyons", "tower_karst_highlands", "tower_karst_hills",
            "tower_karst_lake", "tower_karst_plains", "tuyas", "volcanic_island",
            "volcanic_mountain_islands", "volcanic_mountain_lake", "volcanic_mountains",
            "volcanic_oceanic_mountain_lake", "volcanic_oceanic_mountains", "whorled_canyons");

    public NecromancerBiomeTagProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, Registries.BIOME, lookupProvider, TFCSpells.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        Set<String> tfcBiomes = tfcBiomePaths();
        Set<String> nonBurrenBiomes = tfcBiomes.stream()
                .filter(path -> !path.startsWith("burren_"))
                .collect(Collectors.toSet());
        if (!new HashSet<>(TFC_OVERWORLD_BIOMES).equals(nonBurrenBiomes)) {
            throw new IllegalStateException("TFC biome list is out of date: " + tfcBiomes);
        }
        var tag = tag(NecromancerSpawnTag.BIOMES);
        tag.addOptionalTag(ResourceLocation.fromNamespaceAndPath("tfc", "is_burren"));
        for (String path : TFC_OVERWORLD_BIOMES) {
            tag.addOptional(ResourceLocation.fromNamespaceAndPath("tfc", path));
        }
    }

    private static Set<String> tfcBiomePaths() {
        var tfc = ModList.get().getModFileById("tfc");
        if (tfc == null) {
            throw new IllegalStateException("TFC is not loaded");
        }
        Path directory = tfc.getFile().findResource("data", "tfc", "worldgen", "biome");
        try (var files = Files.list(directory)) {
            return files.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - ".json".length()))
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public String getName() {
        return "TFCSpells necromancer spawn tags";
    }
}
