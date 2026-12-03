package net.claustra01.tfcspells.data;

import java.util.concurrent.CompletableFuture;

import net.claustra01.tfcspells.TFCSpells;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.data.tags.TagsProvider.TagAppender;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class StructureBiomeTagProvider extends TagsProvider<Biome> {
    public StructureBiomeTagProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, Registries.BIOME, lookupProvider, TFCSpells.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(TFCSpellsBiomeTags.PYROMANCER_TERRAIN)
                .addOptionalTag(TFCSpellsBiomeTags.common("is_hill").location())
                .addOptionalTag(TFCSpellsBiomeTags.common("is_plains").location())
                .addOptionalTag(TFCSpellsBiomeTags.common("is_swamp").location());
        tag(TFCSpellsBiomeTags.EVOKER_TERRAIN)
                .addOptionalTag(TFCSpellsBiomeTags.common("is_hill").location())
                .addOptionalTag(TFCSpellsBiomeTags.common("is_plains").location())
                .addOptionalTag(TFCSpellsBiomeTags.common("is_sandy").location())
                .addOptionalTag(TFCSpellsBiomeTags.common("is_badlands").location());
        tag(TFCSpellsBiomeTags.CATACOMBS_TERRAIN)
                .addOptionalTag(TFCSpellsBiomeTags.common("is_hill").location())
                .addOptionalTag(TFCSpellsBiomeTags.common("is_plains").location());

        addTfc(tag(TFCSpellsBiomeTags.MOUNTAIN_TOWER_TERRAIN),
                "collisional_mountains", "extreme_doline_mountains", "glacially_carved_mountains",
                "glaciated_mountains", "glaciated_shield_volcano", "glaciated_volcanic_mountains",
                "ice_sheet", "ice_sheet_edge", "ice_sheet_mountains", "ice_sheet_mountains_edge",
                "ice_sheet_shield_volcano", "ice_sheet_tuyas", "ice_sheet_tuyas_edge",
                "ice_sheet_volcanic_mountains", "mountains", "old_mountains", "patterned_ground",
                "stone_circles", "tuyas");
        addTfc(tag(TFCSpellsBiomeTags.ICE_SPIDER_TERRAIN),
                "drumlins", "glaciated_shield_volcano", "ice_sheet", "ice_sheet_edge",
                "ice_sheet_shield_volcano", "ice_sheet_shore", "ice_sheet_tuyas", "ice_sheet_tuyas_edge",
                "inverted_patterned_ground", "knob_and_kettle", "meltwater_lake", "patterned_ground",
                "stone_circles", "subglacial_lake", "tuyas");
        addTfc(tag(TFCSpellsBiomeTags.ICEBREAKER_TERRAIN),
                "ice_sheet", "ice_sheet_edge", "ice_sheet_mountains", "ice_sheet_mountains_edge",
                "ice_sheet_oceanic", "ice_sheet_oceanic_mountains", "ice_sheet_oceanic_mountains_edge",
                "ice_sheet_shield_volcano", "ice_sheet_shore", "ice_sheet_tuyas", "ice_sheet_tuyas_edge");

        tag(TFCSpellsBiomeTags.ironsStructure("mountain_tower"))
                .addOptionalTag(TFCSpellsBiomeTags.MOUNTAIN_TOWER_TERRAIN.location());
        tag(TFCSpellsBiomeTags.ironsStructure("mangrove_hut"))
                .addOptionalTag(TFCSpellsBiomeTags.common("is_swamp").location());
        tag(TFCSpellsBiomeTags.ironsStructure("pyromancer_tower"))
                .addOptionalTag(TFCSpellsBiomeTags.PYROMANCER_TERRAIN.location());
        tag(TFCSpellsBiomeTags.ironsStructure("evoker_fort"))
                .addOptionalTag(TFCSpellsBiomeTags.EVOKER_TERRAIN.location());
        tag(TFCSpellsBiomeTags.ironsStructure("ice_spider_den"))
                .addOptionalTag(TFCSpellsBiomeTags.ICE_SPIDER_TERRAIN.location());
        tag(TFCSpellsBiomeTags.ironsStructure("impaled_icebreaker"))
                .addOptionalTag(TFCSpellsBiomeTags.ICEBREAKER_TERRAIN.location());
        tag(TFCSpellsBiomeTags.ironsStructure("catacombs"))
                .addOptionalTag(TFCSpellsBiomeTags.CATACOMBS_TERRAIN.location());
    }

    private static ResourceLocation tfc(String path) {
        return ResourceLocation.fromNamespaceAndPath("tfc", path);
    }

    private static void addTfc(TagAppender<Biome> tag, String... paths) {
        for (String path : paths) {
            tag.addOptional(tfc(path));
        }
    }
}
