package net.claustra01.tfcspells.gametest.structure;

import java.util.List;

import net.claustra01.tfcspells.conversion.StructureMaterialProcessor;
import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("tfcspells")
@PrefixGameTestTemplate(false)
public final class FallingMaterialGameTests {
    private FallingMaterialGameTests() {
    }

    @GameTest(template = "empty")
    public static void unsupported_materials_harden_during_placement(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos origin = helper.absolutePos(new BlockPos(1, 3, 1));
        BlockPos hanging = origin;
        BlockPos onWorldRock = origin.east();
        BlockPos onTemplateRock = origin.east(2);
        BlockPos overTemplateAir = origin.east(3);
        BlockPos gravel = origin.south();
        BlockPos anvil = origin.south().east();
        BlockPos netherrack = origin.south().east(2);
        BlockPos outside = origin.south().east(4);
        level.setBlock(hanging.below(), Blocks.WATER.defaultBlockState(), Block.UPDATE_NONE);
        level.setBlock(onWorldRock.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_NONE);
        level.setBlock(overTemplateAir.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_NONE);
        level.setBlock(gravel.below(), Blocks.SHORT_GRASS.defaultBlockState(), Block.UPDATE_NONE);
        level.setBlock(netherrack.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);

        var suspiciousSand = new StructureBlockInfo(origin.south(2), Blocks.SUSPICIOUS_SAND.defaultBlockState(), new CompoundTag());
        List<StructureBlockInfo> blocks = List.of(
                block(hanging.above(), Blocks.SAND),
                block(hanging, Blocks.SAND),
                block(onWorldRock, Blocks.SAND),
                block(onTemplateRock, Blocks.SAND),
                block(onTemplateRock.below(), Blocks.STONE),
                block(overTemplateAir, Blocks.SAND),
                block(overTemplateAir.below(), Blocks.AIR),
                block(gravel, block("tfc:rock/cobble/basalt")),
                block(anvil, Blocks.ANVIL),
                block(netherrack, Blocks.NETHERRACK),
                suspiciousSand,
                block(outside, Blocks.GRAVEL));
        var settings = new StructurePlaceSettings().setBoundingBox(BoundingBox.fromCorners(
                origin.below(), origin.east(3).south(2).above()));
        var processor = StructureMaterialProcessor.INSTANCE;
        helper.assertTrue(processor.finalizeProcessing(level, origin, origin, blocks, blocks, settings) == blocks,
                "Placement outside a target structure must be untouched");

        StructureConversionContext.begin(0, ResourceLocation.parse("irons_spellbooks:mountain_tower"), origin);
        try {
            var result = processor.finalizeProcessing(level, origin, origin, blocks, blocks, settings);
            Block hardened = block("tfc:rock/hardened/" + StructureConversionContext.current().stone());
            helper.assertTrue(result.get(0) == blocks.get(0), "The hardened lower block must support the stack");
            helper.assertTrue(result.get(1).state().is(hardened), "Water must not support sand");
            helper.assertTrue(result.get(2) == blocks.get(2), "World rock must support sand");
            helper.assertTrue(result.get(3) == blocks.get(3), "A planned block must support sand");
            helper.assertTrue(result.get(5).state().is(hardened), "Template air must override solid terrain");
            helper.assertTrue(result.get(7).state().is(hardened), "Non-solid plants must not support TFC cobble");
            helper.assertTrue(result.get(8) == blocks.get(8), "Anvils must keep their equipment role");
            helper.assertTrue(result.get(9).state().is(block("tfcoverdims:hardened_netherrack")), "Netherrack must harden");
            helper.assertTrue(result.get(10) == suspiciousSand, "Archaeology block and NBT must be preserved");
            helper.assertTrue(result.get(11) == blocks.get(11), "Blocks outside this placement must be untouched");
        } finally {
            StructureConversionContext.end();
        }
        helper.succeed();
    }

    private static StructureBlockInfo block(BlockPos pos, Block block) {
        return new StructureBlockInfo(pos, block.defaultBlockState(), null);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(id)).orElseThrow();
    }
}
