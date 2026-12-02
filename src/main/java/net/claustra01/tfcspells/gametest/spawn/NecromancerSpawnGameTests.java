package net.claustra01.tfcspells.gametest.spawn;

import java.util.List;
import java.util.function.Supplier;

import net.claustra01.tfcspells.spawn.NecromancerSpawnRegistration;
import net.claustra01.tfcspells.spawn.NecromancerSpawnTag;
import net.claustra01.tfcspells.spawn.NecromancerSpawnsBiomeModifier;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.config.ConfigBuilder;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.world.ChunkMapBridge;
import net.dries007.tfc.world.RandomStateExtension;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@GameTestHolder("tfcspells")
@PrefixGameTestTemplate(false)
public final class NecromancerSpawnGameTests {
    private static final String TEMPLATE = "empty";
    private static final ResourceLocation NECROMANCER = ResourceLocation.fromNamespaceAndPath(
            "irons_spellbooks", "necromancer");

    private NecromancerSpawnGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void general_biome_spawn_registration(GameTestHelper helper) {
        EntityType<?> necromancer = BuiltInRegistries.ENTITY_TYPE.get(NECROMANCER);
        helper.assertTrue(necromancer != null, "Iron's necromancer must be registered");
        helper.assertTrue(necromancer.getCategory() == MobCategory.MONSTER, "Necromancer must stay in the MONSTER category");
        helper.assertTrue(SpawnPlacements.getPlacementType(necromancer) == SpawnPlacementTypes.ON_GROUND,
                "Necromancer must use ON_GROUND placement");
        helper.assertTrue(SpawnPlacements.getHeightmapType(necromancer) == Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                "Necromancer must use MOTION_BLOCKING_NO_LEAVES");
        helper.assertTrue(necromancer.is(EntityTypeTags.UNDEAD), "Necromancer must stay in minecraft:undead");
        helper.assertTrue(necromancer.is(TFCTags.Entities.MONSTERS), "Necromancer must stay in tfc:monsters");

        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        HolderSet.Named<Biome> targetBiomes = biomes.getTag(NecromancerSpawnTag.BIOMES).orElseThrow();
        helper.assertTrue(targetBiomes.size() > 0, "The TFC necromancer spawn tag must not be empty");
        long tfcBiomeCount = biomes.keySet().stream().filter(id -> id.getNamespace().equals("tfc")).count();
        helper.assertTrue(targetBiomes.size() == tfcBiomeCount,
                "The tag must contain every TFC biome");
        for (String path : List.of("plains", "hills", "mountains", "lowlands", "badlands", "ocean", "river", "lake")) {
            Holder<Biome> biome = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, tfc(path)));
            helper.assertTrue(targetBiomes.contains(biome), path + " must be a TFC necromancer spawn biome");
            assertGeneralSpawn(helper, necromancer, biome, path);
        }

        Holder<Biome> vanillaPlains = biomes.getHolderOrThrow(Biomes.PLAINS);
        helper.assertFalse(targetBiomes.contains(vanillaPlains), "The TFC tag must not take over vanilla biomes");
        helper.assertTrue(spawnData(vanillaPlains, necromancer).size() == 1,
                "An already registered overworld biome must not gain a duplicate entry");

        BiomeModifier modifier = helper.getLevel().registryAccess()
                .registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
                .get(NecromancerSpawnRegistration.ID);
        helper.assertTrue(modifier instanceof NecromancerSpawnsBiomeModifier, "The dedicated necromancer biome modifier must be loaded");
        Holder<Biome> tfcPlains = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, tfc("plains")));
        helper.assertTrue(((NecromancerSpawnsBiomeModifier) modifier).biomes().contains(tfcPlains),
                "The loaded modifier must target the TFC biome tag");
        helper.assertFalse(((NecromancerSpawnsBiomeModifier) modifier).biomes().contains(vanillaPlains),
                "The loaded modifier must not target vanilla biomes");

        var builder = ModifiableBiomeInfo.BiomeInfo.Builder.copyOf(new ModifiableBiomeInfo.BiomeInfo(
                vanillaPlains.value().getModifiedClimateSettings(),
                vanillaPlains.value().getModifiedSpecialEffects(),
                vanillaPlains.value().getGenerationSettings(),
                vanillaPlains.value().getMobSettings()));
        new NecromancerSpawnsBiomeModifier(HolderSet.direct(vanillaPlains))
                .modify(vanillaPlains, BiomeModifier.Phase.ADD, builder);
        long duplicates = builder.getMobSpawnSettings().getSpawner(MobCategory.MONSTER).stream()
                .filter(spawner -> spawner.type == necromancer).count();
        helper.assertTrue(duplicates == 1, "The modifier must skip a biome that already contains the necromancer");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void tfc_spawn_constraints_are_delegated(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EntityType<?> necromancer = BuiltInRegistries.ENTITY_TYPE.get(NECROMANCER);
        helper.assertTrue(necromancer != null, "Iron's necromancer must be registered");
        WorldPreset preset = level.registryAccess().registryOrThrow(Registries.WORLD_PRESET)
                .get(ResourceLocation.fromNamespaceAndPath("tfc", "overworld"));
        helper.assertTrue(preset != null, "The TFC world preset must be loaded");
        ChunkGenerator presetGenerator = preset.createWorldDimensions().dimensions().get(LevelStem.OVERWORLD).generator();
        helper.assertTrue(presetGenerator instanceof TFCChunkGenerator, "The TFC world preset must provide TFCChunkGenerator");

        BlockPos anchor = helper.absolutePos(new BlockPos(4, 2, 4));
        BlockPos dark = anchor.atY(200);
        BlockPos surface = anchor.offset(8, 0, 8).atY(200);
        Block floor = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("tfc", "rock/raw/granite"));
        helper.assertTrue(floor != null && !floor.defaultBlockState().isAir(), "TFC stone must be registered");
        prepareDarkRoom(level, dark, floor);
        clearAir(level, surface);
        for (int chunkX = -1; chunkX <= 1; chunkX++) {
            for (int chunkZ = -1; chunkZ <= 1; chunkZ++) {
                level.getChunk(anchor.getX() + chunkX * 16, anchor.getZ() + chunkZ * 16);
            }
        }

        boolean monstersEnabled = setConfig(TFCConfig.SERVER.enableVanillaMonsters, true);
        boolean surfaceEnabled = setConfig(TFCConfig.SERVER.enableVanillaMonstersOnSurface, true);
        var chunkMap = level.getChunkSource().chunkMap;
        ChunkGenerator levelGenerator = level.getChunkSource().getGenerator();
        TFCChunkGenerator tfcGenerator = (TFCChunkGenerator) presetGenerator;
        Holder<Biome> originalBiome = level.getBiome(dark);
        Holder<NoiseGeneratorSettings> noiseSettings = level.registryAccess()
                .registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD);
        RandomState randomState = RandomState.create(noiseSettings.value(),
                level.registryAccess().registryOrThrow(Registries.NOISE).asLookup(), level.getSeed());
        ((RandomStateExtension) (Object) randomState).tfc$setChunkGeneratorExtension(tfcGenerator);
        helper.runAfterDelay(5, () -> {
            try {
                tfcGenerator.initRandomState(chunkMap, level);
                helper.assertTrue(level.getChunkSource().getGenerator() instanceof TFCChunkGenerator,
                        "The spawn check must run with the TFC chunk generator context");
                Holder<Biome> tfcBiome = tfcGenerator.getBiomeSource().getNoiseBiome(
                        QuartPos.fromBlock(dark.getX()), 0, QuartPos.fromBlock(dark.getZ()), randomState.sampler());
                helper.assertTrue(tfcBiome.unwrapKey()
                                .map(key -> key.location().getNamespace().equals("tfc")).orElse(false),
                        "The test position must map to a TFC biome");
                HolderSet.Named<Biome> targetBiomes = level.registryAccess().registryOrThrow(Registries.BIOME)
                        .getTag(NecromancerSpawnTag.BIOMES).orElseThrow();
                helper.assertTrue(targetBiomes.contains(tfcBiome),
                        "The sampled TFC biome must be a necromancer spawn biome");
                level.getChunkAt(dark).fillBiomesFromNoise((x, y, z, sampler) -> tfcBiome, randomState.sampler());
                level.getChunkAt(surface).fillBiomesFromNoise((x, y, z, sampler) -> tfcBiome, randomState.sampler());
                helper.assertTrue(level.getBiome(dark).unwrapKey().equals(tfcBiome.unwrapKey()),
                        "The spawn position must be inside the sampled TFC biome");
                helper.assertTrue(level.getBiome(surface).unwrapKey().equals(tfcBiome.unwrapKey()),
                        "The surface position must be inside the sampled TFC biome");

                List<MobSpawnSettings.SpawnerData> tfcSpawns = spawnData(level.getBiome(dark), necromancer);
                helper.assertTrue(tfcSpawns.size() == 1, "The TFC biome must contain one necromancer spawn setting");
                MobSpawnSettings.SpawnerData tfcSpawn = tfcSpawns.getFirst();
                helper.assertTrue(tfcSpawn.getWeight().asInt() == 18, "The TFC biome necromancer weight must be 18");
                helper.assertTrue(tfcSpawn.minCount == 1 && tfcSpawn.maxCount == 1,
                        "The TFC biome necromancer group size must be 1");

                RandomSource selectionRandom = RandomSource.create(0L);
                var monsterSpawns = level.getBiome(dark).value().getMobSettings().getMobs(MobCategory.MONSTER);
                boolean selectable = false;
                for (int attempt = 0; attempt < 10_000 && !selectable; attempt++) {
                    selectable = monsterSpawns.getRandom(selectionRandom)
                            .map(spawn -> spawn.type == necromancer).orElse(false);
                }
                helper.assertTrue(selectable, "The TFC biome spawn list must be able to select the necromancer");

                helper.assertTrue(level.getRawBrightness(dark, 0) == 0, "The prepared room must be dark");
                helper.assertTrue(level.getRawBrightness(surface, 0) > 0, "The surface position must be lit");
                helper.assertTrue(level.getHeight(Heightmap.Types.WORLD_SURFACE, dark.getX(), dark.getZ()) > dark.getY(),
                        "The prepared room must be below the surface");
                helper.assertTrue(level.getBlockState(dark.below()).is(TFCTags.Blocks.MONSTER_SPAWNS_ON),
                        "The room floor must be in tfc:monster_spawns_on");

                setConfig(TFCConfig.SERVER.enableVanillaMonsters, false);
                for (MobSpawnType type : List.of(
                        MobSpawnType.NATURAL, MobSpawnType.CHUNK_GENERATION, MobSpawnType.REINFORCEMENT)) {
                    helper.assertTrue(cancelsSpawn(level, necromancer, dark, type),
                            "enableVanillaMonsters=false must cancel " + type);
                }

                setConfig(TFCConfig.SERVER.enableVanillaMonsters, true);
                setConfig(TFCConfig.SERVER.enableVanillaMonstersOnSurface, false);
                helper.assertFalse(cancelsSpawn(level, necromancer, dark, MobSpawnType.NATURAL),
                        "A dark underground spawn with a monster_spawns_on floor must be allowed");
                for (MobSpawnType type : List.of(
                        MobSpawnType.NATURAL, MobSpawnType.CHUNK_GENERATION, MobSpawnType.REINFORCEMENT)) {
                    helper.assertTrue(cancelsSpawn(level, necromancer, surface, type),
                            "A surface spawn must be cancelled when surface monsters are disabled for " + type);
                }

                setConfig(TFCConfig.SERVER.enableVanillaMonstersOnSurface, true);
                helper.assertFalse(cancelsSpawn(level, necromancer, surface, MobSpawnType.NATURAL),
                        "A surface spawn must be allowed when surface monsters are enabled");
                helper.succeed();
            } finally {
                level.getChunkAt(dark).fillBiomesFromNoise((x, y, z, sampler) -> originalBiome, randomState.sampler());
                level.getChunkAt(surface).fillBiomesFromNoise((x, y, z, sampler) -> originalBiome, randomState.sampler());
                ((ChunkMapBridge) (Object) chunkMap).tfc$updateGenerator(levelGenerator);
                setConfig(TFCConfig.SERVER.enableVanillaMonsters, monstersEnabled);
                setConfig(TFCConfig.SERVER.enableVanillaMonstersOnSurface, surfaceEnabled);
            }
        });
    }

    @GameTest(template = TEMPLATE)
    public static void structure_spawn_settings_are_separate(GameTestHelper helper) {
        Structure catacombs = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE)
                .get(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "catacombs"));
        helper.assertTrue(catacombs != null, "Catacombs must be loaded");
        StructureSpawnOverride override = catacombs.spawnOverrides().get(MobCategory.MONSTER);
        helper.assertTrue(override != null, "Catacombs must keep its structure spawn override");
        EntityType<?> necromancer = BuiltInRegistries.ENTITY_TYPE.get(NECROMANCER);
        List<MobSpawnSettings.SpawnerData> catacombsSpawns = override.spawns().unwrap().stream()
                .filter(spawner -> spawner.type == necromancer).toList();
        helper.assertTrue(catacombsSpawns.size() == 1, "Catacombs must keep exactly one necromancer spawn setting");
        MobSpawnSettings.SpawnerData catacombsSpawn = catacombsSpawns.getFirst();
        helper.assertTrue(catacombsSpawn.getWeight().asInt() == 2, "Catacombs necromancer weight must stay 2");
        helper.assertTrue(catacombsSpawn.minCount == 1 && catacombsSpawn.maxCount == 1,
                "Catacombs necromancer group size must stay 1");

        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        Holder<Biome> plains = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, tfc("plains")));
        List<MobSpawnSettings.SpawnerData> generalSpawns = spawnData(plains, necromancer);
        helper.assertTrue(generalSpawns.size() == 1, "The general biome must have one necromancer spawn setting");
        helper.assertTrue(generalSpawns.getFirst().getWeight().asInt() == 18,
                "The general biome weight must stay 18");
        helper.assertTrue(generalSpawns.getFirst() != catacombsSpawn,
                "The general biome and Catacombs must use separate spawn settings");

        helper.assertFalse(helper.getLevel().registryAccess().registryOrThrow(NeoForgeRegistries.Keys.STRUCTURE_MODIFIERS)
                        .keySet().stream().anyMatch(id -> id.getNamespace().equals("tfcspells")),
                "The mod must not register a structure modifier for the natural spawn registration");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(ResourceLocation.withDefaultNamespace("spawner")),
                "Spawners must remain the vanilla block");
        helper.succeed();
    }

    private static void assertGeneralSpawn(GameTestHelper helper, EntityType<?> necromancer, Holder<Biome> biome, String path) {
        List<MobSpawnSettings.SpawnerData> spawns = spawnData(biome, necromancer);
        helper.assertTrue(spawns.size() == 1, path + " must contain exactly one necromancer spawn setting");
        MobSpawnSettings.SpawnerData spawn = spawns.getFirst();
        helper.assertTrue(spawn.getWeight().asInt() == 18, path + " necromancer weight must be 18");
        helper.assertTrue(spawn.minCount == 1 && spawn.maxCount == 1, path + " necromancer group size must be 1");
    }

    private static List<MobSpawnSettings.SpawnerData> spawnData(Holder<Biome> biome, EntityType<?> necromancer) {
        return biome.value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream()
                .filter(spawner -> spawner.type == necromancer).toList();
    }

    private static boolean cancelsSpawn(ServerLevel level, EntityType<?> necromancer, BlockPos pos, MobSpawnType type) {
        Mob mob = (Mob) necromancer.create(level);
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(pos), type, null);
        return mob.isSpawnCancelled();
    }

    private static void prepareDarkRoom(ServerLevel level, BlockPos feet, Block floor) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 0; y <= 1; y++) {
                    level.setBlockAndUpdate(feet.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
                level.setBlockAndUpdate(feet.offset(x, -1, z), floor.defaultBlockState());
                level.setBlockAndUpdate(feet.offset(x, 2, z), Blocks.STONE.defaultBlockState());
            }
        }
        for (int y = 0; y <= 1; y++) {
            for (int offset = -1; offset <= 1; offset++) {
                level.setBlockAndUpdate(feet.offset(-1, y, offset), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(feet.offset(1, y, offset), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(feet.offset(offset, y, -1), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(feet.offset(offset, y, 1), Blocks.STONE.defaultBlockState());
            }
        }
    }

    private static void clearAir(ServerLevel level, BlockPos pos) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int y = 0; y <= 1; y++) {
                    level.setBlockAndUpdate(pos.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean setConfig(Supplier<Boolean> supplier, boolean value) {
        ModConfigSpec.ConfigValue<Boolean> config = ((ConfigBuilder.ServerValue<Boolean>) supplier).value();
        boolean previous = config.get();
        config.set(value);
        return previous;
    }

    private static ResourceLocation tfc(String path) {
        return ResourceLocation.fromNamespaceAndPath("tfc", path);
    }
}
