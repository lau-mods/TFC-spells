package net.claustra01.tfcspells.data;

import net.claustra01.tfcspells.TFCSpells;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class TFCSpellsBiomeTags {
    public static final TagKey<Biome> MOUNTAIN_TOWER_TERRAIN = tag(TFCSpells.MOD_ID, "mountain_tower_terrain");
    public static final TagKey<Biome> PYROMANCER_TERRAIN = tag(TFCSpells.MOD_ID, "pyromancer_terrain");
    public static final TagKey<Biome> EVOKER_TERRAIN = tag(TFCSpells.MOD_ID, "evoker_terrain");
    public static final TagKey<Biome> ICE_SPIDER_TERRAIN = tag(TFCSpells.MOD_ID, "ice_spider_terrain");
    public static final TagKey<Biome> ICEBREAKER_TERRAIN = tag(TFCSpells.MOD_ID, "icebreaker_terrain");
    public static final TagKey<Biome> CATACOMBS_TERRAIN = tag(TFCSpells.MOD_ID, "catacombs_terrain");

    private TFCSpellsBiomeTags() {
    }

    public static TagKey<Biome> ironsStructure(String path) {
        return tag("irons_spellbooks", "has_structure/" + path);
    }

    public static TagKey<Biome> common(String path) {
        return tag("c", path);
    }

    private static TagKey<Biome> tag(String namespace, String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
