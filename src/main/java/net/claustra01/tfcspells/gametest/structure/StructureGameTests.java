package net.claustra01.tfcspells.gametest.structure;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import net.claustra01.tfcspells.conversion.StructureBlockConverter;
import net.claustra01.tfcspells.conversion.StructureMaterialProcessor;
import net.claustra01.tfcspells.structure.MaterialPattern;
import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.claustra01.tfcspells.structure.StructureDefinition;
import net.claustra01.tfcspells.structure.StructureDefinitions;
import net.dries007.tfc.world.ChunkMapBridge;
import net.dries007.tfc.world.TFCChunkGenerator;
import net.dries007.tfc.world.RandomStateExtension;
import net.dries007.tfc.world.biome.BiomeExtension;
import net.dries007.tfc.world.biome.BiomeSourceExtension;
import net.dries007.tfc.world.region.RegionPartition;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.rock.RawRockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("tfcspells")
@PrefixGameTestTemplate(false)
public final class StructureGameTests {
    private static final String TEMPLATE = "empty";

    private StructureGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void generation_and_terrain(GameTestHelper helper) {
        var structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        WorldPreset tfcPreset = helper.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET)
                .get(ResourceLocation.fromNamespaceAndPath("tfc", "overworld"));
        helper.assertTrue(tfcPreset != null, "The TFC world preset must be loaded");
        var dimensions = tfcPreset.createWorldDimensions().dimensions();
        helper.assertTrue(dimensions.get(LevelStem.OVERWORLD).generator() instanceof TFCChunkGenerator,
                "The validation context must use TFCChunkGenerator");
        helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(
                        ResourceLocation.fromNamespaceAndPath("tfcoverdims", "wood/planks/crimson")),
                "The TFC Overdims Nether registry must be loaded");
        Map<ResourceLocation, ResourceLocation> templates = Map.ofEntries(
                Map.entry(id("mountain_tower"), id("mountain_tower")),
                Map.entry(id("mangrove_hut"), id("mangrove_hut")),
                Map.entry(id("pyromancer_tower"), id("pyromancer_tower/tower")),
                Map.entry(id("evoker_fort"), id("evoker_fort/tower")),
                Map.entry(id("ice_spider_den"), id("ice_spider_den/fort")),
                Map.entry(id("impaled_icebreaker"), id("impaled_icebreaker")),
                Map.entry(id("catacombs"), id("catacombs/catacombs_origin")),
                Map.entry(id("ancient_battleground"), id("battleground/origin")),
                Map.entry(id("citadel"), id("citadel/citadel")));
        helper.assertTrue(StructureDefinitions.all().size() == 9, "Exactly nine structures must be targeted");
        long overworld = StructureDefinitions.all().values().stream()
                .filter(definition -> definition.dimension() == StructureDefinition.Dimension.OVERWORLD).count();
        long nether = StructureDefinitions.all().values().stream()
                .filter(definition -> definition.dimension() == StructureDefinition.Dimension.NETHER).count();
        helper.assertTrue(overworld == 7 && nether == 2, "Seven structures must target the Overworld and two the Nether");

        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            Structure structure = structures.get(definition.id());
            helper.assertTrue(structure instanceof JigsawStructure, definition.id() + " must use the original jigsaw generation path");
            helper.assertTrue(structure.biomes().stream().findAny().isPresent(), definition.id() + " must have generation biomes");
            helper.assertTrue(helper.getLevel().getStructureManager().get(templates.get(definition.id())).isPresent(),
                    definition.id() + " must retain its original template");
            if (definition.dimension() == StructureDefinition.Dimension.OVERWORLD) {
                helper.assertTrue(structure.biomes().stream().anyMatch(holder -> holder.unwrapKey()
                                .map(key -> key.location().getNamespace().equals("tfc")).orElse(false)),
                        definition.id() + " must include a TFC Overworld biome");
            } else {
                helper.assertTrue(structure.biomes().stream().allMatch(holder -> holder.is(BiomeTags.HAS_BASTION_REMNANT)),
                        definition.id() + " must retain the Nether bastion terrain condition");
            }

            var stem = definition.dimension() == StructureDefinition.Dimension.OVERWORLD
                    ? dimensions.get(LevelStem.OVERWORLD)
                    : dimensions.get(LevelStem.NETHER);
            var generationGenerator = stem.generator();
            var noiseSettingsKey = definition.dimension() == StructureDefinition.Dimension.OVERWORLD
                    ? NoiseGeneratorSettings.OVERWORLD : NoiseGeneratorSettings.NETHER;
            Holder<NoiseGeneratorSettings> generationNoiseSettings = helper.getLevel().registryAccess()
                    .registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(noiseSettingsKey);
            RandomState generationRandomState = RandomState.create(
                    generationNoiseSettings.value(),
                    helper.getLevel().registryAccess().registryOrThrow(Registries.NOISE).asLookup(),
                    helper.getLevel().getSeed());
            if (generationGenerator instanceof TFCChunkGenerator tfcGenerator) {
                initTfcRandomState(tfcGenerator, helper);
                ((RandomStateExtension) (Object) generationRandomState).tfc$setChunkGeneratorExtension(tfcGenerator);
            }
            var structureState = generationGenerator.createState(
                    helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET).asLookup(),
                    generationRandomState, helper.getLevel().getSeed());
            RandomSpreadStructurePlacement placement = (RandomSpreadStructurePlacement) helper.getLevel().registryAccess()
                    .registryOrThrow(Registries.STRUCTURE_SET).get(definition.id()).placement();
            StructureStart start = StructureStart.INVALID_START;
            Holder<Biome> generationBiome = null;
            ChunkPos generatedChunk = null;
            var startGenerator = generationGenerator;
            for (int index = 0; index < 4096 && !start.isValid(); index++) {
                ChunkPos chunk = placement.getPotentialStructureChunk(
                        helper.getLevel().getSeed(), index % 64 - 32, index / 64 - 32);
                Holder<Biome> biome = generationGenerator.getBiomeSource().getNoiseBiome(
                        QuartPos.fromBlock(chunk.getMiddleBlockX()), 0, QuartPos.fromBlock(chunk.getMiddleBlockZ()),
                        generationRandomState.sampler());
                if (!structure.biomes().contains(biome)) {
                    continue;
                }
                if (definition.id().getPath().equals("ice_spider_den")) {
                    ProtoChunk protoChunk = new ProtoChunk(
                            chunk, UpgradeData.EMPTY, helper.getLevel(),
                            helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME), null);
                    generationGenerator.createBiomes(
                            generationRandomState, Blender.empty(), helper.getLevel().structureManager(), protoChunk).join();
                    generationGenerator.createStructures(
                            helper.getLevel().registryAccess(), structureState, helper.getLevel().structureManager(), protoChunk,
                            helper.getLevel().getStructureManager());
                    start = protoChunk.getStartForStructure(structure);
                } else {
                    start = structure.generate(
                            helper.getLevel().registryAccess(), generationGenerator, generationGenerator.getBiomeSource(),
                            generationRandomState, helper.getLevel().getStructureManager(), helper.getLevel().getSeed(),
                            chunk, 0, helper.getLevel(), structure.biomes()::contains);
                }
                generationBiome = biome;
                if (start != null && start.isValid()) {
                    generatedChunk = chunk;
                }
            }
            if (!start.isValid() && generationGenerator instanceof TFCChunkGenerator tfcGenerator) {
                Holder<Biome> configuredBiome = structure.biomes().stream()
                        .filter(holder -> holder.unwrapKey()
                                .map(key -> key.location().getNamespace().equals("tfc")).orElse(false))
                        .findFirst().orElseThrow();
                TFCChunkGenerator fixedBiomeGenerator = new TFCChunkGenerator(
                        new FixedTFCBiomeSource(configuredBiome,
                                (BiomeSourceExtension) tfcGenerator.getBiomeSource()),
                        generationNoiseSettings, tfcGenerator.settings());
                initTfcRandomState(fixedBiomeGenerator, helper);
                ((RandomStateExtension) (Object) generationRandomState)
                        .tfc$setChunkGeneratorExtension(fixedBiomeGenerator);
                ChunkPos chunk = placement.getPotentialStructureChunk(helper.getLevel().getSeed(), 0, 0);
                start = structure.generate(
                        helper.getLevel().registryAccess(), fixedBiomeGenerator, fixedBiomeGenerator.getBiomeSource(),
                        generationRandomState, helper.getLevel().getStructureManager(), helper.getLevel().getSeed(),
                        chunk, 0, helper.getLevel(), structure.biomes()::contains);
                generationBiome = configuredBiome;
                generatedChunk = chunk;
                startGenerator = fixedBiomeGenerator;
            }
            helper.assertTrue(start.isValid(), definition.id() + " must create a StructureStart through its normal generator");
            helper.assertTrue(structure.biomes().contains(generationBiome),
                    definition.id() + " generated outside its configured terrain biome set");
            Structure.GenerationContext startContext = new Structure.GenerationContext(
                    helper.getLevel().registryAccess(), startGenerator, startGenerator.getBiomeSource(),
                    generationRandomState, helper.getLevel().getStructureManager(), helper.getLevel().getSeed(),
                    generatedChunk, helper.getLevel(), structure.biomes()::contains);
            int startY = structure.findValidGenerationPoint(startContext).orElseThrow().position().getY();
            if (definition.id().getPath().equals("catacombs") || definition.id().getPath().equals("ancient_battleground")) {
                helper.assertTrue(startY >= definition.startHeight().minimum() && startY <= definition.startHeight().maximum(),
                        definition.id() + " generated outside its configured absolute range");
            } else if (definition.id().getPath().equals("citadel")) {
                helper.assertTrue(startY == 33, "Citadel must retain its absolute Y=33 origin, got " + startY);
            }
        }
        helper.assertTrue(StructureDefinitions.get(id("mountain_tower")).startHeight().minimum() == 0, "Mountain Tower start offset changed");
        helper.assertTrue(StructureDefinitions.get(id("pyromancer_tower")).startHeight().minimum() == 0, "Pyromancer Tower start offset changed");
        helper.assertTrue(StructureDefinitions.get(id("evoker_fort")).startHeight().minimum() == 0, "Evoker Fort start offset changed");
        helper.assertTrue(StructureDefinitions.get(id("ice_spider_den")).startHeight().minimum() == 0, "Ice Spider Den start offset changed");
        helper.assertTrue(StructureDefinitions.get(id("mangrove_hut")).startHeight().minimum() == -2, "Mangrove Hut start offset changed");
        helper.assertTrue(StructureDefinitions.get(id("impaled_icebreaker")).startHeight().minimum() == -1, "Icebreaker start offset changed");
        helper.assertTrue(StructureDefinitions.get(id("catacombs")).startHeight().minimum() == -40, "Catacombs minimum changed");
        helper.assertTrue(StructureDefinitions.get(id("catacombs")).startHeight().maximum() == 20, "Catacombs maximum changed");
        helper.assertTrue(StructureDefinitions.get(id("ancient_battleground")).startHeight().minimum() == 35, "Battleground minimum changed");
        helper.assertTrue(StructureDefinitions.get(id("ancient_battleground")).startHeight().maximum() == 75, "Battleground maximum changed");
        helper.assertTrue(StructureDefinitions.get(id("citadel")).startHeight().minimum() == 33, "Citadel height changed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void frequency_and_conditions(GameTestHelper helper) {
        var sets = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET);
        var structures = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            StructureSet set = sets.get(definition.id());
            helper.assertTrue(set != null, "Missing original structure set " + definition.id());
            helper.assertTrue(set.structures().size() == 1, definition.id() + " gained a duplicate structure entry");
            StructureSet.StructureSelectionEntry entry = set.structures().getFirst();
            helper.assertTrue(entry.weight() == 1, definition.id() + " weight must remain one");
            helper.assertTrue(entry.structure().value() == structures.get(definition.id()), definition.id() + " set points to another structure");
            helper.assertTrue(set.placement() instanceof RandomSpreadStructurePlacement, definition.id() + " must use random_spread");
            RandomSpreadStructurePlacement placement = (RandomSpreadStructurePlacement) set.placement();
            helper.assertTrue(placement.spacing() == definition.spacing(), definition.id() + " spacing changed");
            helper.assertTrue(placement.separation() == definition.separation(), definition.id() + " separation changed");
            helper.assertTrue(placement.spreadType() == RandomSpreadType.LINEAR, definition.id() + " spread type changed");
            RandomSpreadStructurePlacement expected = new RandomSpreadStructurePlacement(
                    definition.spacing(), definition.separation(), RandomSpreadType.LINEAR, definition.salt());
            for (long seed : new long[] {0L, 1L, -1L, 918273645L, -42L, 0x5DEECE66DL}) {
                for (int regionX = -3; regionX <= 3; regionX++) {
                    for (int regionZ = -3; regionZ <= 3; regionZ++) {
                        helper.assertTrue(
                                placement.getPotentialStructureChunk(seed, regionX * 37, regionZ * 41)
                                        .equals(expected.getPotentialStructureChunk(seed, regionX * 37, regionZ * 41)),
                                definition.id() + " salt changed");
                    }
                }
            }

            long references = sets.stream().flatMap(other -> other.structures().stream())
                    .filter(other -> other.structure().value() == structures.get(definition.id())).count();
            helper.assertTrue(references == 1, definition.id() + " is referenced by an additional structure set");
        }

        WorldPreset tfcPreset = helper.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET)
                .get(ResourceLocation.fromNamespaceAndPath("tfc", "overworld"));
        helper.assertTrue(tfcPreset != null, "The TFC world preset must be loaded");
        var dimensions = tfcPreset.createWorldDimensions().dimensions();
        Generation overworld = generation(helper, dimensions.get(LevelStem.OVERWORLD), NoiseGeneratorSettings.OVERWORLD);
        helper.assertTrue(overworld.generator() instanceof TFCChunkGenerator, "The overworld must use TFCChunkGenerator");
        boolean generatedDifferentBiome = false;
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            Structure structure = structures.get(definition.id());
            if (definition.dimension() == StructureDefinition.Dimension.NETHER) {
                helper.assertTrue(structure.biomes().stream().allMatch(holder -> holder.is(BiomeTags.HAS_BASTION_REMNANT)),
                        definition.id() + " must retain the Nether bastion terrain condition");
                continue;
            }

            // TFC derives temperature and rainfall from world position; biome identity is the terrain classification.
            // Two positions in the same target biome with different climate values prove the structure is filtered
            // by terrain classification and not by an added temperature or rainfall predicate.
            List<Holder<Biome>> targets = structure.biomes().stream()
                    .filter(holder -> holder.unwrapKey()
                            .map(key -> key.location().getNamespace().equals("tfc")).orElse(false))
                    .toList();
            helper.assertTrue(!targets.isEmpty(), definition.id() + " must target TFC terrain biomes");
            RandomSpreadStructurePlacement placement = (RandomSpreadStructurePlacement) sets.get(definition.id()).placement();
            ClimateStart primary = generateWithBiomeClimate(
                    helper, structure, overworld, placement, targets.getFirst(), null);
            helper.assertTrue(primary != null, definition.id() + " must generate in its primary terrain context");
            ClimateStart otherClimate = generateWithBiomeClimate(
                    helper, structure, overworld, placement, targets.getFirst(), primary.climate());
            helper.assertTrue(otherClimate != null,
                    definition.id() + " must generate in the same terrain classification under a different climate");
            helper.assertFalse(sameClimate(primary.climate(), otherClimate.climate()),
                    definition.id() + " climate contexts must differ");
            for (Holder<Biome> target : targets) {
                if (sameBiome(target, targets.getFirst())) {
                    continue;
                }
                if (generateWithBiomeClimate(helper, structure, overworld, placement, target, null) != null) {
                    generatedDifferentBiome = true;
                    break;
                }
            }
        }
        helper.assertTrue(generatedDifferentBiome, "At least one structure must generate in two different target biomes");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void all_patterns_per_building(GameTestHelper helper) {
        int patternCount = StructureDefinitions.all().values().stream().mapToInt(definition -> definition.patterns().size()).sum();
        helper.assertTrue(patternCount == 16, "All sixteen material patterns must be defined");

        BlockPos sampleStart = new BlockPos(32, 64, -48);
        BlockPos first = helper.absolutePos(new BlockPos(1, 1, 1));
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            Map<MaterialPattern, Integer> selections = new LinkedHashMap<>();
            for (MaterialPattern pattern : definition.patterns()) {
                selections.put(pattern, 0);
            }
            int samples = 4096;
            for (int seed = 0; seed < samples; seed++) {
                MaterialPattern selected = StructureDefinitions.select(seed, definition.id(), sampleStart);
                helper.assertTrue(selections.containsKey(selected), definition.id() + " selected an undefined pattern");
                selections.merge(selected, 1, Integer::sum);
            }
            if (definition.patterns().size() == 1) {
                helper.assertTrue(selections.get(definition.patterns().getFirst()) == samples,
                        definition.id() + " must select its sole pattern with probability one");
            } else {
                for (MaterialPattern pattern : definition.patterns()) {
                    int count = selections.get(pattern);
                    helper.assertTrue(count >= samples * 2 / 5 && count <= samples * 3 / 5,
                            definition.id() + " pattern " + pattern + " was selected " + count + " of " + samples
                                    + " times, not about one half");
                }
            }

            for (MaterialPattern pattern : definition.patterns()) {
                clearPiece(helper, first);
                long seed = seedFor(definition, pattern, first);
                placePiece(helper, definition, pattern, first, null, seed, first);
                assertPlacedMaterial(helper, first, definition, pattern);
            }
        }

        // Normal generation path: generate one real start per structure before placing anything, then translate
        // each building into its own test cell and place it through StructureStart.placeInChunk so the production
        // hook selects one building-wide pattern for every piece.
        WorldPreset tfcPreset = helper.getLevel().registryAccess().registryOrThrow(Registries.WORLD_PRESET)
                .get(ResourceLocation.fromNamespaceAndPath("tfc", "overworld"));
        helper.assertTrue(tfcPreset != null, "The TFC world preset must be loaded");
        var dimensions = tfcPreset.createWorldDimensions().dimensions();
        Generation overworld = generation(helper, dimensions.get(LevelStem.OVERWORLD), NoiseGeneratorSettings.OVERWORLD);
        Generation nether = generation(helper, dimensions.get(LevelStem.NETHER), NoiseGeneratorSettings.NETHER);
        Map<StructureDefinition, StructureStart> starts = new LinkedHashMap<>();
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            Structure structure = helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).get(definition.id());
            RandomSpreadStructurePlacement placement = (RandomSpreadStructurePlacement) helper.getLevel().registryAccess()
                    .registryOrThrow(Registries.STRUCTURE_SET).get(definition.id()).placement();
            boolean overworldStructure = definition.dimension() == StructureDefinition.Dimension.OVERWORLD;
            Generation generation = generation(helper,
                    dimensions.get(overworldStructure ? LevelStem.OVERWORLD : LevelStem.NETHER),
                    overworldStructure ? NoiseGeneratorSettings.OVERWORLD : NoiseGeneratorSettings.NETHER);
            StructureStart start = generateInTargetBiome(helper, structure, generation, placement);
            helper.assertTrue(start.isValid(), definition.id() + " normal generation must create a valid start");
            starts.put(definition, start);
        }

        BlockPos base = helper.absolutePos(new BlockPos(1, 1, 1));
        int placedWidth = 64;
        boolean multiPiece = false;
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            StructureStart start = starts.get(definition);
            Generation generation = definition.dimension() == StructureDefinition.Dimension.OVERWORLD ? overworld : nether;
            Set<MaterialPattern> placed = new HashSet<>();
            while (placed.size() < definition.patterns().size()) {
                BoundingBox original = StructurePiece.createBoundingBox(start.getPieces().stream());
                int deltaX = base.getX() + placedWidth - original.minX();
                int deltaY = 0;
                int deltaZ = base.getZ() - original.minZ();
                int chosenX = 0;
                int chosenZ = 0;
                BlockPos startPosition = null;
                MaterialPattern pattern = null;
                for (int offset = 0; offset < 64; offset++) {
                    int shiftX = offset % 8;
                    int shiftZ = offset / 8;
                    BlockPos candidate = startPositionAfterMove(
                            start.getPieces().getFirst(), deltaX + shiftX, deltaY, deltaZ + shiftZ);
                    MaterialPattern selected = StructureDefinitions.select(
                            helper.getLevel().getSeed(), definition.id(), candidate);
                    if (!placed.contains(selected)) {
                        chosenX = shiftX;
                        chosenZ = shiftZ;
                        startPosition = candidate;
                        pattern = selected;
                        break;
                    }
                }
                helper.assertTrue(pattern != null,
                        definition.id() + " could not reach every pattern through normal generation");
                for (StructurePiece piece : start.getPieces()) {
                    piece.move(deltaX + chosenX, deltaY, deltaZ + chosenZ);
                }
                BoundingBox box = StructurePiece.createBoundingBox(start.getPieces().stream());
                clearBox(helper, box);
                start.placeInChunk(helper.getLevel(), helper.getLevel().structureManager(), generation.generator(),
                        RandomSource.create(helper.getLevel().getSeed()), box, new ChunkPos(startPosition));
                assertPiecesUsePattern(helper, start, definition, pattern);
                multiPiece |= start.getPieces().size() > 1;
                placed.add(pattern);
                placedWidth += original.getXSpan() + 16;
            }
        }
        helper.assertTrue(multiPiece, "Normal generation must place at least one multi-piece building");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void deterministic_across_order_and_reload(GameTestHelper helper) {
        StructureDefinition definition = StructureDefinitions.get(id("mountain_tower"));
        MaterialPattern pattern = definition.patterns().getFirst();
        BlockPos first = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos second = helper.absolutePos(new BlockPos(1, 1, 14));
        long seed = seedFor(definition, pattern, first);
        BoundingBox firstHalf = new BoundingBox(first.getX(), first.getY(), first.getZ(), first.getX() + 5, first.getY() + 7, first.getZ() + 11);
        BoundingBox secondHalf = new BoundingBox(first.getX() + 6, first.getY(), first.getZ(), first.getX() + 11, first.getY() + 7, first.getZ() + 11);
        placePiece(helper, definition, pattern, first, firstHalf);
        placePiece(helper, definition, pattern, first, secondHalf);

        BoundingBox reloadedSecondHalf = new BoundingBox(second.getX() + 6, second.getY(), second.getZ(), second.getX() + 11, second.getY() + 7, second.getZ() + 11);
        BoundingBox reloadedFirstHalf = new BoundingBox(second.getX(), second.getY(), second.getZ(), second.getX() + 5, second.getY() + 7, second.getZ() + 11);
        placePiece(helper, definition, pattern, second, reloadedSecondHalf, seed, first);
        placePiece(helper, definition, pattern, second, reloadedFirstHalf, seed, first);
        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 8; y++) {
                for (int z = 0; z < 12; z++) {
                    BlockState ordered = helper.getLevel().getBlockState(first.offset(x, y, z));
                    BlockState reloaded = helper.getLevel().getBlockState(second.offset(x, y, z));
                    helper.assertTrue(ordered.equals(reloaded), "Chunk order or context reload mixed material states");
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void shapes_and_masonry_forms(GameTestHelper helper) {
        MaterialPattern pattern = new MaterialPattern("diorite", "spruce", false);
        assertTarget(helper, Blocks.STONE, pattern, "tfc:rock/raw/diorite");
        assertTarget(helper, Blocks.DEEPSLATE, pattern, "tfc:rock/raw/diorite");
        assertTarget(helper, Blocks.POLISHED_ANDESITE, pattern, "tfc:rock/smooth/diorite");
        assertTarget(helper, Blocks.COBBLESTONE, pattern, "tfc:rock/cobble/diorite");
        assertTarget(helper, Blocks.MOSSY_COBBLESTONE, pattern, "tfc:rock/mossy_cobble/diorite");
        assertTarget(helper, Blocks.STONE_BRICKS, pattern, "tfc:rock/bricks/diorite");
        assertTarget(helper, Blocks.MOSSY_STONE_BRICKS, pattern, "tfc:rock/mossy_bricks/diorite");
        assertTarget(helper, Blocks.CRACKED_STONE_BRICKS, pattern, "tfc:rock/cracked_bricks/diorite");
        assertTarget(helper, Blocks.CHISELED_STONE_BRICKS, pattern, "tfc:rock/chiseled/diorite");
        assertTarget(helper, Blocks.STONE_BRICK_STAIRS, pattern, "tfc:rock/bricks/diorite_stairs");
        assertTarget(helper, Blocks.STONE_BRICK_SLAB, pattern, "tfc:rock/bricks/diorite_slab");
        assertTarget(helper, Blocks.STONE_BRICK_WALL, pattern, "tfc:rock/bricks/diorite_wall");
        assertTarget(helper, Blocks.STONE_BUTTON, pattern, "tfc:rock/button/diorite");
        assertTarget(helper, Blocks.STONE_PRESSURE_PLATE, pattern, "tfc:rock/pressure_plate/diorite");
        assertTarget(helper, Blocks.SPRUCE_LOG, pattern, "tfc:wood/log/spruce");
        assertTarget(helper, Blocks.SPRUCE_WOOD, pattern, "tfc:wood/wood/spruce");
        assertTarget(helper, Blocks.STRIPPED_SPRUCE_LOG, pattern, "tfc:wood/stripped_log/spruce");
        assertTarget(helper, Blocks.STRIPPED_SPRUCE_WOOD, pattern, "tfc:wood/stripped_wood/spruce");
        assertTarget(helper, Blocks.SPRUCE_PLANKS, pattern, "tfc:wood/planks/spruce");
        assertTarget(helper, Blocks.SPRUCE_STAIRS, pattern, "tfc:wood/planks/spruce_stairs");
        assertTarget(helper, Blocks.SPRUCE_SLAB, pattern, "tfc:wood/planks/spruce_slab");
        assertTarget(helper, Blocks.SPRUCE_FENCE, pattern, "tfc:wood/fence/spruce");
        assertTarget(helper, Blocks.SPRUCE_FENCE_GATE, pattern, "tfc:wood/fence_gate/spruce");
        assertTarget(helper, Blocks.SPRUCE_DOOR, pattern, "tfc:wood/door/spruce");
        assertTarget(helper, Blocks.SPRUCE_TRAPDOOR, pattern, "tfc:wood/trapdoor/spruce");
        helper.assertTrue(StructureBlockConverter.convert(Blocks.IRON_BLOCK.defaultBlockState(), pattern).is(Blocks.IRON_BLOCK), "Metal blocks must remain unchanged");

        BlockPos original = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos converted = helper.absolutePos(new BlockPos(1, 1, 16));
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            for (MaterialPattern definitionPattern : definition.patterns()) {
                clearPiece(helper, original);
                clearPiece(helper, converted);
                placeRawPiece(helper, definition, original);
                placePiece(helper, definition, definitionPattern, converted, null,
                        seedFor(definition, definitionPattern, converted), converted, Block.UPDATE_NONE);
                int blocks = 0;
                for (int x = 0; x < 12; x++) {
                    for (int y = 0; y < 8; y++) {
                        for (int z = 0; z < 12; z++) {
                            BlockState raw = helper.getLevel().getBlockState(original.offset(x, y, z));
                            BlockState expected = StructureBlockConverter.convert(raw, definitionPattern);
                            BlockPos convertedPos = converted.offset(x, y, z);
                            BlockPos below = convertedPos.below();
                            var level = helper.getLevel();
                            if (!raw.hasBlockEntity() && !(expected.getBlock() instanceof AnvilBlock)
                                    && (expected.getBlock() instanceof Fallable || expected.getBlock() instanceof RawRockBlock
                                        || expected.is(TFCTags.Blocks.CAN_LANDSLIDE) || expected.is(Blocks.NETHERRACK))
                                    && !level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                                String hardened = expected.is(Blocks.NETHERRACK)
                                        ? "tfcoverdims:hardened_netherrack"
                                        : "tfc:rock/hardened/" + definitionPattern.stone();
                                expected = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(hardened))
                                        .orElseThrow().defaultBlockState();
                            }
                            BlockState actual = level.getBlockState(convertedPos);
                            helper.assertTrue(actual.equals(expected),
                                    definition.id() + " changed a placed block relative to "
                                            + blockId(raw) + " -> " + blockId(expected) + " but was " + blockId(actual)
                                            + " (raw=" + raw + ", expected=" + expected + ", actual=" + actual + ")");
                            if (raw.hasProperty(BlockStateProperties.AXIS) && actual.hasProperty(BlockStateProperties.AXIS)) {
                                helper.assertTrue(actual.getValue(BlockStateProperties.AXIS)
                                                == raw.getValue(BlockStateProperties.AXIS),
                                        definition.id() + " changed a bark/log axis in the placed template");
                            }
                            if (!raw.isAir()) {
                                blocks++;
                            }
                        }
                    }
                }
                helper.assertTrue(blocks > 0, definition.id() + " test piece must contain placed blocks");
            }
        }

        BlockState bark = StructureBlockConverter.convert(
                Blocks.SPRUCE_WOOD.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z), pattern);
        helper.assertTrue(bark.getValue(BlockStateProperties.AXIS) == Direction.Axis.Z, "Bark axis was lost");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void block_states_and_wooden_equipment(GameTestHelper helper) {
        MaterialPattern pattern = new MaterialPattern("granite", "pine", false);
        BlockState stairs = Blocks.SPRUCE_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.WEST)
                .setValue(StairBlock.HALF, Half.TOP)
                .setValue(StairBlock.SHAPE, StairsShape.OUTER_LEFT)
                .setValue(StairBlock.WATERLOGGED, true);
        BlockState convertedStairs = StructureBlockConverter.convert(stairs, pattern);
        helper.assertTrue(convertedStairs.getValue(StairBlock.FACING) == Direction.WEST, "Stair facing was lost");
        helper.assertTrue(convertedStairs.getValue(StairBlock.HALF) == Half.TOP, "Stair half was lost");
        helper.assertTrue(convertedStairs.getValue(StairBlock.SHAPE) == StairsShape.OUTER_LEFT, "Stair shape was lost");
        helper.assertTrue(convertedStairs.getValue(StairBlock.WATERLOGGED), "Stair waterlogging was lost");

        BlockState log = StructureBlockConverter.convert(Blocks.SPRUCE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X), pattern);
        helper.assertTrue(log.getValue(BlockStateProperties.AXIS) == Direction.Axis.X, "Log axis was lost");
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.EAST)
                .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
                .setValue(DoorBlock.OPEN, true);
        BlockState convertedDoor = StructureBlockConverter.convert(door, pattern);
        helper.assertTrue(convertedDoor.getValue(DoorBlock.FACING) == Direction.EAST, "Door facing was lost");
        helper.assertTrue(convertedDoor.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER, "Door half was lost");
        helper.assertTrue(convertedDoor.getValue(DoorBlock.OPEN), "Door open state was lost");
        BlockState chest = StructureBlockConverter.convert(
                Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.CHEST_TYPE, ChestType.LEFT), pattern);
        helper.assertTrue(chest.getValue(BlockStateProperties.CHEST_TYPE) == ChestType.LEFT, "Double chest state was lost");
        assertTarget(helper, Blocks.CRAFTING_TABLE, pattern, "tfc:wood/workbench/pine");
        assertTarget(helper, Blocks.LECTERN, pattern, "tfc:wood/lectern/pine");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void furnaces_become_empty_firepits(GameTestHelper helper) {
        CompoundTag furnaceData = new CompoundTag();
        furnaceData.putInt("BurnTime", 200);
        furnaceData.putInt("CookTime", 40);
        furnaceData.put("Items", new ListTag());
        for (Block furnace : List.of(Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState source = furnace.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction);
                StructureTemplate.StructureBlockInfo sourceInfo = new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, source, furnaceData);
                StructureConversionContext.begin(0L, id("mountain_tower"), BlockPos.ZERO);
                StructureTemplate.StructureBlockInfo result = StructureMaterialProcessor.INSTANCE.processBlock(
                        helper.getLevel(), BlockPos.ZERO, BlockPos.ZERO, sourceInfo, sourceInfo, new StructurePlaceSettings());
                StructureConversionContext.end();
                helper.assertTrue(result != null, "Furnace conversion was dropped");
                BlockState converted = result.state();
                helper.assertTrue(blockId(converted).toString().equals("tfc:firepit"), "A furnace was not converted");
                Direction.Axis expected = direction.getAxis() == Direction.Axis.X ? Direction.Axis.X : Direction.Axis.Z;
                helper.assertTrue(converted.getValue(BlockStateProperties.HORIZONTAL_AXIS) == expected, "Firepit axis does not match furnace facing");
                helper.assertTrue(result.nbt() == null, "Furnace inventory, fuel, and processing data must be discarded");
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void retained_equipment_and_container_data(GameTestHelper helper) {
        MaterialPattern pattern = new MaterialPattern("diorite", "spruce", false);
        for (Block retained : List.of(
                Blocks.CAULDRON, Blocks.WATER_CAULDRON, Blocks.LAVA_CAULDRON, Blocks.POWDER_SNOW_CAULDRON,
                Blocks.BARREL, Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL, Blocks.SMITHING_TABLE,
                Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE, Blocks.LANTERN, Blocks.SOUL_LANTERN, Blocks.STONECUTTER,
                Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK, Blocks.COPPER_BLOCK)) {
            helper.assertTrue(StructureBlockConverter.convert(retained.defaultBlockState(), pattern).is(retained), retained + " must remain unchanged");
        }

        CompoundTag data = new CompoundTag();
        data.putString("LootTable", "irons_spellbooks:chests/mountain_tower");
        data.putLong("LootTableSeed", 42L);
        data.putString("CustomName", Component.Serializer.toJson(Component.literal("Structure Chest"), helper.getLevel().registryAccess()));
        data.put("Items", new ListTag());
        StructureConversionContext.begin(1L, id("mountain_tower"), BlockPos.ZERO);
        StructureTemplate.StructureBlockInfo result = StructureMaterialProcessor.INSTANCE.processBlock(
                helper.getLevel(), BlockPos.ZERO, BlockPos.ZERO,
                new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, Blocks.CHEST.defaultBlockState(), data),
                new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, Blocks.CHEST.defaultBlockState(), data),
                new StructurePlaceSettings());
        StructureConversionContext.end();
        helper.assertTrue(result != null && result.nbt() == data, "Chest loot, seed, name, and items must be retained");
        helper.assertTrue(blockId(result.state()).getPath().startsWith("wood/chest/"), "Converted chest must use a TFC chest block entity type");

        BlockPos chestPos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.getLevel().setBlock(chestPos, result.state(), Block.UPDATE_ALL);
        BlockEntity chest = helper.getLevel().getBlockEntity(chestPos);
        helper.assertTrue(chest != null, "Converted TFC chest must create a block entity");
        chest.loadWithComponents(result.nbt(), helper.getLevel().registryAccess());
        CompoundTag savedLootChest = chest.saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.assertTrue(savedLootChest.getString("LootTable").equals(data.getString("LootTable")), "LootTable was not serialized");
        helper.assertTrue(savedLootChest.getLong("LootTableSeed") == 42L, "LootTableSeed was not serialized");
        helper.assertTrue(savedLootChest.contains("CustomName"), "Custom chest name was not serialized");
        helper.getLevel().removeBlock(chestPos, false);
        helper.getLevel().setBlock(chestPos, result.state(), Block.UPDATE_ALL);
        BlockEntity reloadedChest = helper.getLevel().getBlockEntity(chestPos);
        reloadedChest.loadWithComponents(savedLootChest, helper.getLevel().registryAccess());
        helper.assertTrue(reloadedChest.saveWithFullMetadata(helper.getLevel().registryAccess()).getLong("LootTableSeed") == 42L,
                "Converted chest data changed after reload");

        BlockPos contentChestPos = helper.absolutePos(new BlockPos(3, 1, 2));
        helper.getLevel().setBlock(contentChestPos, result.state(), Block.UPDATE_ALL);
        Container contentChest = (Container) helper.getLevel().getBlockEntity(contentChestPos);
        contentChest.setItem(0, new ItemStack(Items.IRON_INGOT, 2));
        CompoundTag savedContentChest = ((BlockEntity) contentChest).saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.getLevel().removeBlock(contentChestPos, false);
        helper.getLevel().setBlock(contentChestPos, result.state(), Block.UPDATE_ALL);
        BlockEntity reloadedContentChest = helper.getLevel().getBlockEntity(contentChestPos);
        reloadedContentChest.loadWithComponents(savedContentChest, helper.getLevel().registryAccess());
        helper.assertTrue(((Container) reloadedContentChest).getItem(0).is(Items.IRON_INGOT)
                        && ((Container) reloadedContentChest).getItem(0).getCount() == 2,
                "Converted chest contents changed after reload");

        BlockPos barrelPos = helper.absolutePos(new BlockPos(4, 1, 2));
        helper.getLevel().setBlock(barrelPos, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
        Container barrel = (Container) helper.getLevel().getBlockEntity(barrelPos);
        barrel.setItem(0, new ItemStack(Items.COPPER_INGOT, 3));
        CompoundTag savedBarrel = ((BlockEntity) barrel).saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.getLevel().removeBlock(barrelPos, false);
        helper.getLevel().setBlock(barrelPos, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
        BlockEntity reloadedBarrel = helper.getLevel().getBlockEntity(barrelPos);
        reloadedBarrel.loadWithComponents(savedBarrel, helper.getLevel().registryAccess());
        helper.assertTrue(((Container) reloadedBarrel).getItem(0).is(Items.COPPER_INGOT)
                        && ((Container) reloadedBarrel).getItem(0).getCount() == 3,
                "Retained equipment contents changed after reload");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void irons_devices_and_routes_are_untouched(GameTestHelper helper) {
        MaterialPattern pattern = new MaterialPattern("basalt", "blackwood", false);
        for (String path : List.of("brazier", "brazier_soul", "pedestal", "bone_vault", "armor_pile")) {
            Block block = BuiltInRegistries.BLOCK.getOptional(id(path)).orElse(null);
            helper.assertTrue(block != null && !block.defaultBlockState().isAir(), "Missing Iron's structure block " + path);
            helper.assertTrue(StructureBlockConverter.convert(block.defaultBlockState(), pattern).is(block), path + " must remain untouched");
            CompoundTag magicData = new CompoundTag();
            magicData.putString("tfcspells_test_reference", "boss_route_and_vault_key");
            StructureTemplate.StructureBlockInfo source = new StructureTemplate.StructureBlockInfo(BlockPos.ZERO, block.defaultBlockState(), magicData);
            StructureConversionContext.begin(5L, id("citadel"), BlockPos.ZERO);
            StructureTemplate.StructureBlockInfo converted = StructureMaterialProcessor.INSTANCE.processBlock(
                    helper.getLevel(), BlockPos.ZERO, BlockPos.ZERO, source, source, new StructurePlaceSettings());
            StructureConversionContext.end();
            helper.assertTrue(converted != null && converted.state().is(block) && converted.nbt() == magicData,
                    path + " state or magic data was changed");
        }
        helper.assertTrue(StructureBlockConverter.convert(Blocks.SPAWNER.defaultBlockState(), pattern).is(Blocks.SPAWNER), "Spawners must remain untouched");
        helper.assertTrue(StructureBlockConverter.convert(Blocks.TRIAL_SPAWNER.defaultBlockState(), pattern).is(Blocks.TRIAL_SPAWNER), "Trial spawners must remain untouched");
        helper.assertTrue(StructureBlockConverter.convert(Blocks.VAULT.defaultBlockState(), pattern).is(Blocks.VAULT), "Vaults must remain untouched");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void conversion_is_structure_scoped(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos playerStone = helper.absolutePos(new BlockPos(17, 1, 17));
        BlockPos playerFurnace = helper.absolutePos(new BlockPos(18, 1, 17));
        BlockPos playerChest = helper.absolutePos(new BlockPos(17, 1, 18));
        level.setBlock(playerStone, Blocks.STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(playerFurnace, Blocks.FURNACE.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(playerChest, Blocks.CHEST.defaultBlockState(), Block.UPDATE_ALL);
        Container chest = (Container) level.getBlockEntity(playerChest);
        chest.setItem(0, new ItemStack(Items.IRON_INGOT, 2));
        chest.setChanged();

        StructureDefinition definition = StructureDefinitions.get(id("mountain_tower"));
        MaterialPattern pattern = definition.patterns().getFirst();
        BlockPos structureOrigin = helper.absolutePos(new BlockPos(2, 1, 2));
        placePiece(helper, definition, pattern, structureOrigin, null);
        helper.assertTrue(hasConvertedMaterial(helper, structureOrigin, "rock/", pattern.stone()),
                "The structure piece itself must still be converted");

        level.save(null, true, false);
        assertReloadedBlock(helper, level, playerStone, Blocks.STONE_BRICKS);
        assertReloadedBlock(helper, level, playerFurnace, Blocks.FURNACE);
        assertReloadedBlock(helper, level, playerChest, Blocks.CHEST);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(level.getBlockState(playerStone).is(Blocks.STONE_BRICKS),
                    "Player-placed stone was converted during normal world processing");
            helper.assertTrue(level.getBlockState(playerFurnace).is(Blocks.FURNACE),
                    "Player-placed furnace was converted during normal world processing");
            BlockEntity reloaded = level.getBlockEntity(playerChest);
            helper.assertTrue(reloaded instanceof Container container
                            && container.getItem(0).is(Items.IRON_INGOT) && container.getItem(0).getCount() == 2,
                    "Player-placed container changed after saving and normal world processing");
            helper.succeed();
        });
    }

    private static void assertReloadedBlock(GameTestHelper helper, ServerLevel level, BlockPos pos, Block block) {
        ChunkPos chunkPos = new ChunkPos(pos);
        LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);
        CompoundTag saved = ChunkSerializer.write(level, chunk);
        var reloaded = ChunkSerializer.read(level, level.getPoiManager(),
                new RegionStorageInfo(level.dimension().location().toString(), level.dimension(), "chunk"),
                chunkPos, saved);
        helper.assertTrue(reloaded.getBlockState(pos).is(block),
                "Chunk reload changed player block " + blockId(level.getBlockState(pos)));
    }

    private static void assertTarget(GameTestHelper helper, Block source, MaterialPattern pattern, String expected) {
        ResourceLocation actual = blockId(StructureBlockConverter.convert(source.defaultBlockState(), pattern));
        helper.assertTrue(actual.toString().equals(expected), source + " converted to " + actual + " instead of " + expected);
    }

    private static void clearPiece(GameTestHelper helper, BlockPos origin) {
        for (int x = -1; x < 12; x++) {
            for (int y = 0; y <= 8; y++) {
                for (int z = -1; z < 12; z++) {
                    helper.getLevel().setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);
                }
            }
        }
    }

    private static void clearBox(GameTestHelper helper, BoundingBox box) {
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    ResourceLocation block = blockId(helper.getLevel().getBlockState(pos));
                    if (block.getNamespace().equals("tfc") || block.getNamespace().equals("tfcoverdims")) {
                        helper.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);
                    }
                }
            }
        }
    }

    private static void placeRawPiece(GameTestHelper helper, StructureDefinition definition, BlockPos origin) {
        StructureTemplate template = helper.getLevel().getStructureManager()
                .get(ResourceLocation.fromNamespaceAndPath("tfcspells", "test_piece/" + definition.id().getPath()))
                .orElseThrow();
        helper.assertTrue(template.placeInWorld(
                        helper.getLevel(), origin, origin, new StructurePlaceSettings().setKnownShape(true),
                        RandomSource.create(0L), Block.UPDATE_NONE),
                "Actual Iron's source piece could not be placed");
    }

    private static void placePiece(
            GameTestHelper helper,
            StructureDefinition definition,
            MaterialPattern pattern,
            BlockPos origin,
            BoundingBox clip) {
        long seed = seedFor(definition, pattern, origin);
        placePiece(helper, definition, pattern, origin, clip, seed, origin);
    }

    private static void placePiece(
            GameTestHelper helper,
            StructureDefinition definition,
            MaterialPattern pattern,
            BlockPos origin,
            BoundingBox clip,
            long seed) {
        placePiece(helper, definition, pattern, origin, clip, seed, origin);
    }

    private static void placePiece(
            GameTestHelper helper,
            StructureDefinition definition,
            MaterialPattern pattern,
            BlockPos origin,
            BoundingBox clip,
            long seed,
            BlockPos patternStart) {
        placePiece(helper, definition, pattern, origin, clip, seed, patternStart, Block.UPDATE_ALL);
    }

    private static void placePiece(
            GameTestHelper helper,
            StructureDefinition definition,
            MaterialPattern pattern,
            BlockPos origin,
            BoundingBox clip,
            long seed,
            BlockPos patternStart,
            int flags) {
        StructureTemplate template = helper.getLevel().getStructureManager()
                .get(ResourceLocation.fromNamespaceAndPath("tfcspells", "test_piece/" + definition.id().getPath()))
                .orElseThrow();
        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setKnownShape(true)
                .addProcessor(StructureMaterialProcessor.INSTANCE);
        if (clip != null) {
            settings.setBoundingBox(clip);
        }
        StructureConversionContext.begin(seed, definition.id(), patternStart);
        try {
            helper.assertTrue(StructureConversionContext.current().equals(pattern), "The requested deterministic pattern was not selected");
            helper.assertTrue(template.placeInWorld(
                            helper.getLevel(), origin, origin, settings, RandomSource.create(seed), flags),
                    "Actual Iron's piece could not be converted through template placement");
        } finally {
            StructureConversionContext.end();
        }
    }

    private static long seedFor(StructureDefinition definition, MaterialPattern pattern, BlockPos start) {
        for (long seed = 0; seed < 10000; seed++) {
            if (StructureDefinitions.select(seed, definition.id(), start).equals(pattern)) {
                return seed;
            }
        }
        throw new IllegalStateException("No deterministic seed for " + definition.id());
    }

    private static boolean hasConvertedMaterial(GameTestHelper helper, BlockPos origin, String group, String material) {
        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 8; y++) {
                for (int z = 0; z < 12; z++) {
                    ResourceLocation block = blockId(helper.getLevel().getBlockState(origin.offset(x, y, z)));
                    if ((block.getNamespace().equals("tfc") || block.getNamespace().equals("tfcoverdims"))
                            && block.getPath().startsWith(group) && block.getPath().contains(material)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private record Generation(
            ChunkGenerator generator,
            RandomState randomState,
            Holder<NoiseGeneratorSettings> noiseSettings) {
    }

    private static Generation generation(
            GameTestHelper helper, LevelStem stem, ResourceKey<NoiseGeneratorSettings> noiseSettingsKey) {
        ChunkGenerator generator = stem.generator();
        Holder<NoiseGeneratorSettings> noiseSettings = helper.getLevel().registryAccess()
                .registryOrThrow(Registries.NOISE_SETTINGS)
                .getHolderOrThrow(noiseSettingsKey);
        RandomState randomState = RandomState.create(noiseSettings.value(),
                helper.getLevel().registryAccess().registryOrThrow(Registries.NOISE).asLookup(),
                helper.getLevel().getSeed());
        if (generator instanceof TFCChunkGenerator tfcGenerator) {
            initTfcRandomState(tfcGenerator, helper);
            ((RandomStateExtension) (Object) randomState).tfc$setChunkGeneratorExtension(tfcGenerator);
        }
        return new Generation(generator, randomState, noiseSettings);
    }

    // TFC's random state setup attaches its generator to the level's chunk map. Restore the level's
    // own generator so later chunk loads do not run TFC feature placement on this flat test world.
    private static void initTfcRandomState(TFCChunkGenerator generator, GameTestHelper helper) {
        var chunkMap = helper.getLevel().getChunkSource().chunkMap;
        ChunkGenerator levelGenerator = helper.getLevel().getChunkSource().getGenerator();
        generator.initRandomState(chunkMap, helper.getLevel());
        ((ChunkMapBridge) (Object) chunkMap).tfc$updateGenerator(levelGenerator);
    }

    private record ClimateStart(StructureStart start, Climate.TargetPoint climate) {
    }

    private static StructureStart generateInTargetBiome(
            GameTestHelper helper,
            Structure structure,
            Generation generation,
            RandomSpreadStructurePlacement placement) {
        Climate.Sampler sampler = generation.randomState().sampler();
        long seed = helper.getLevel().getSeed();
        for (int index = 0; index < 4096; index++) {
            ChunkPos chunk = placement.getPotentialStructureChunk(seed, index % 64 - 32, index / 64 - 32);
            Holder<Biome> candidate = generation.generator().getBiomeSource().getNoiseBiome(
                    QuartPos.fromBlock(chunk.getMiddleBlockX()), 0,
                    QuartPos.fromBlock(chunk.getMiddleBlockZ()), sampler);
            if (!structure.biomes().contains(candidate)) {
                continue;
            }
            StructureStart start = structure.generate(
                    helper.getLevel().registryAccess(), generation.generator(),
                    generation.generator().getBiomeSource(), generation.randomState(),
                    helper.getLevel().getStructureManager(), seed, chunk, 0, helper.getLevel(),
                    structure.biomes()::contains);
            if (start != null && start.isValid()) {
                return start;
            }
        }
        if (generation.generator() instanceof TFCChunkGenerator) {
            Holder<Biome> fallbackBiome = structure.biomes().stream()
                    .filter(holder -> holder.unwrapKey()
                            .map(key -> key.location().getNamespace().equals("tfc")).orElse(false))
                    .findFirst().orElse(null);
            if (fallbackBiome != null) {
                ClimateStart fixed = generateWithBiomeClimate(
                        helper, structure, generation, placement, fallbackBiome, null);
                if (fixed != null) {
                    return fixed.start();
                }
            }
        }
        return StructureStart.INVALID_START;
    }

    private static ClimateStart generateWithBiomeClimate(
            GameTestHelper helper,
            Structure structure,
            Generation generation,
            RandomSpreadStructurePlacement placement,
            Holder<Biome> biome,
            @Nullable Climate.TargetPoint differentClimate) {
        TFCChunkGenerator tfcGenerator = (TFCChunkGenerator) generation.generator();
        FixedTFCBiomeSource source = new FixedTFCBiomeSource(
                biome, (BiomeSourceExtension) tfcGenerator.getBiomeSource());
        TFCChunkGenerator fixed = new TFCChunkGenerator(
                source, generation.noiseSettings(), tfcGenerator.settings());
        initTfcRandomState(fixed, helper);
        ((RandomStateExtension) (Object) generation.randomState()).tfc$setChunkGeneratorExtension(fixed);
        Climate.Sampler sampler = generation.randomState().sampler();
        long seed = helper.getLevel().getSeed();
        for (int index = 0; index < 4096; index++) {
            ChunkPos chunk = placement.getPotentialStructureChunk(seed, index % 64 - 32, index / 64 - 32);
            int quartX = QuartPos.fromBlock(chunk.getMiddleBlockX());
            int quartZ = QuartPos.fromBlock(chunk.getMiddleBlockZ());
            Climate.TargetPoint climate = sampler.sample(quartX, 0, quartZ);
            if (differentClimate != null && sameClimate(climate, differentClimate)) {
                continue;
            }
            StructureStart start = structure.generate(
                    helper.getLevel().registryAccess(), fixed, source, generation.randomState(),
                    helper.getLevel().getStructureManager(), seed, chunk, 0, helper.getLevel(),
                    structure.biomes()::contains);
            if (start != null && start.isValid()) {
                return new ClimateStart(start, climate);
            }
        }
        if (differentClimate != null) {
            return null;
        }

        // Some Iron's structures only produce their start through the chunk pipeline, so fall back to it.
        ChunkPos fallbackChunk = placement.getPotentialStructureChunk(seed, 0, 0);
        var structureState = fixed.createState(
                helper.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET).asLookup(),
                generation.randomState(), seed);
        ProtoChunk protoChunk = new ProtoChunk(fallbackChunk, UpgradeData.EMPTY, helper.getLevel(),
                helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME), null);
        fixed.createBiomes(generation.randomState(), Blender.empty(),
                helper.getLevel().structureManager(), protoChunk).join();
        fixed.createStructures(helper.getLevel().registryAccess(), structureState,
                helper.getLevel().structureManager(), protoChunk, helper.getLevel().getStructureManager());
        StructureStart start = protoChunk.getStartForStructure(structure);
        if (start != null && start.isValid()) {
            int quartX = QuartPos.fromBlock(fallbackChunk.getMiddleBlockX());
            int quartZ = QuartPos.fromBlock(fallbackChunk.getMiddleBlockZ());
            return new ClimateStart(start, sampler.sample(quartX, 0, quartZ));
        }
        return null;
    }

    private static BlockPos startPositionAfterMove(StructurePiece first, int x, int y, int z) {
        BoundingBox box = first.getBoundingBox();
        BlockPos center = box.getCenter();
        return new BlockPos(center.getX() + x, box.minY() + y, center.getZ() + z);
    }

    private static boolean sameClimate(Climate.TargetPoint first, Climate.TargetPoint second) {
        return Float.compare(first.temperature(), second.temperature()) == 0
                && Float.compare(first.humidity(), second.humidity()) == 0;
    }

    private static boolean sameBiome(Holder<Biome> first, Holder<Biome> second) {
        return first.unwrapKey().equals(second.unwrapKey());
    }

    private static void assertPlacedMaterial(
            GameTestHelper helper, BlockPos origin, StructureDefinition definition, MaterialPattern pattern) {
        boolean stone = pattern.stone() == null;
        boolean wood = pattern.wood() == null;
        for (int x = 0; x < 12; x++) {
            for (int y = 0; y < 8; y++) {
                for (int z = 0; z < 12; z++) {
                    ResourceLocation block = blockId(helper.getLevel().getBlockState(origin.offset(x, y, z)));
                    if (!block.getNamespace().equals("tfc") && !block.getNamespace().equals("tfcoverdims")) {
                        continue;
                    }
                    String path = block.getPath();
                    if (path.startsWith("rock/") && pattern.stone() != null) {
                        helper.assertTrue(path.contains(pattern.stone()),
                                definition.id() + " mixed a foreign stone " + block + " into pattern " + pattern);
                        stone = true;
                    } else if (path.startsWith("wood/") && pattern.wood() != null) {
                        helper.assertTrue(path.contains(pattern.wood()),
                                definition.id() + " mixed a foreign wood " + block + " into pattern " + pattern);
                        wood = true;
                    }
                }
            }
        }
        helper.assertTrue(stone, definition.id() + " did not apply its selected stone " + pattern.stone());
        helper.assertTrue(wood, definition.id() + " did not apply its selected wood " + pattern.wood());
    }

    private static void assertPiecesUsePattern(
            GameTestHelper helper, StructureStart start, StructureDefinition definition, MaterialPattern pattern) {
        boolean stone = pattern.stone() == null;
        boolean wood = pattern.wood() == null;
        for (StructurePiece piece : start.getPieces()) {
            BoundingBox box = piece.getBoundingBox();
            for (BlockPos pos : BlockPos.betweenClosed(
                    box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                ResourceLocation block = blockId(helper.getLevel().getBlockState(pos));
                if (!block.getNamespace().equals("tfc") && !block.getNamespace().equals("tfcoverdims")) {
                    continue;
                }
                String path = block.getPath();
                if (path.startsWith("rock/") && pattern.stone() != null) {
                    helper.assertTrue(path.contains(pattern.stone()),
                            definition.id() + " normal piece mixed the foreign stone " + block);
                    stone = true;
                } else if (path.startsWith("wood/") && pattern.wood() != null) {
                    helper.assertTrue(path.contains(pattern.wood()),
                            definition.id() + " normal piece mixed the foreign wood " + block);
                    wood = true;
                }
            }
        }
        helper.assertTrue(stone, definition.id() + " normal generation did not apply the selected stone");
        helper.assertTrue(wood, definition.id() + " normal generation did not apply the selected wood");
    }

    private static final class FixedTFCBiomeSource extends BiomeSource implements BiomeSourceExtension {
        private final Holder<Biome> biome;
        private final BiomeSourceExtension delegate;

        private FixedTFCBiomeSource(Holder<Biome> biome, BiomeSourceExtension delegate) {
            this.biome = biome;
            this.delegate = delegate;
        }

        @Override
        protected MapCodec<? extends BiomeSource> codec() {
            return FixedBiomeSource.CODEC;
        }

        @Override
        protected Stream<Holder<Biome>> collectPossibleBiomes() {
            return Stream.of(biome);
        }

        @Override
        public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
            return biome;
        }

        @Override
        public BiomeExtension getBiomeExtensionNoRiver(int x, int z) {
            return delegate.getBiomeExtensionNoRiver(x, z);
        }

        @Override
        public Holder<Biome> getBiomeFromExtension(BiomeExtension biomeExtension) {
            return biome;
        }

        @Override
        public RegionPartition.Point getPartition(int x, int z) {
            return delegate.getPartition(x, z);
        }
    }

    private static ResourceLocation blockId(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock());
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("irons_spellbooks", path);
    }
}
