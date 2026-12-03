package net.claustra01.tfcspells.spawn;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.HolderSetCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/**
 * Adds the Iron's Spells necromancer to TFC biomes that do not already contain it.
 * TFC's monster gating and spawn placement rules stay in charge of whether the spawn is allowed.
 */
public record NecromancerSpawnsBiomeModifier(HolderSet<Biome> biomes) implements BiomeModifier {
    public static final MapCodec<NecromancerSpawnsBiomeModifier> CODEC = HolderSetCodec
            .create(Registries.BIOME, RegistryFixedCodec.create(Registries.BIOME), false)
            .fieldOf("biomes")
            .xmap(NecromancerSpawnsBiomeModifier::new, NecromancerSpawnsBiomeModifier::biomes);
    private static final ResourceLocation NECROMANCER = ResourceLocation.fromNamespaceAndPath(
            "irons_spellbooks", "necromancer");

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !biomes.contains(biome)) {
            return;
        }

        EntityType<?> necromancer = BuiltInRegistries.ENTITY_TYPE.get(NECROMANCER);
        if (builder.getMobSpawnSettings().getSpawner(MobCategory.MONSTER).stream()
                .anyMatch(spawner -> spawner.type == necromancer)) {
            return;
        }
        builder.getMobSpawnSettings().addSpawn(
                MobCategory.MONSTER,
                new MobSpawnSettings.SpawnerData(necromancer, 18, 1, 1));
    }
}
