package net.claustra01.tfcspells.spawn;

import net.claustra01.tfcspells.TFCSpells;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class NecromancerSpawnTag {
    public static final TagKey<Biome> BIOMES = TagKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(TFCSpells.MOD_ID, "necromancer_spawns"));

    private NecromancerSpawnTag() {
    }
}
