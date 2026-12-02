package net.claustra01.tfcspells.conversion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import net.claustra01.tfcspells.TFCSpells;
import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.rock.RawRockBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class StructureMaterialProcessor extends StructureProcessor {
    public static final StructureMaterialProcessor INSTANCE = new StructureMaterialProcessor();
    public static final MapCodec<StructureMaterialProcessor> CODEC = MapCodec.unit(INSTANCE);

    private StructureMaterialProcessor() {
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
            ServerLevelAccessor level,
            BlockPos offset,
            BlockPos pos,
            List<StructureTemplate.StructureBlockInfo> original,
            List<StructureTemplate.StructureBlockInfo> processed,
            StructurePlaceSettings settings) {
        var pattern = StructureConversionContext.current();
        if (pattern == null) {
            return processed;
        }

        var bounds = settings.getBoundingBox();
        Map<BlockPos, BlockState> placedStates = new HashMap<>();
        for (var info : processed) {
            if (bounds == null || bounds.isInside(info.pos())) {
                placedStates.put(info.pos(), info.state());
            }
        }

        Map<BlockPos, StructureTemplate.StructureBlockInfo> replacements = new HashMap<>();
        // Resolve lower blocks first so a hardened block can support the next block up.
        var candidates = processed.stream()
                .filter(info -> placedStates.containsKey(info.pos()) && canHarden(info))
                .sorted(Comparator.comparingInt(info -> info.pos().getY()))
                .toList();
        for (var info : candidates) {
            BlockPos below = info.pos().below();
            BlockState support = placedStates.get(below);
            if (support == null) {
                support = level.getBlockState(below);
            }
            if (support.isFaceSturdy(level, below, Direction.UP)) {
                continue;
            }

            ResourceLocation target = info.state().is(Blocks.NETHERRACK)
                    ? ResourceLocation.fromNamespaceAndPath("tfcoverdims", "hardened_netherrack")
                    : ResourceLocation.fromNamespaceAndPath("tfc", "rock/hardened/" + pattern.stone());
            BlockState hardened = BuiltInRegistries.BLOCK.getOptional(target).orElseThrow().defaultBlockState();
            placedStates.put(info.pos(), hardened);
            replacements.put(info.pos(), new StructureTemplate.StructureBlockInfo(info.pos(), hardened, info.nbt()));
        }

        if (replacements.isEmpty()) {
            return processed;
        }
        var result = new ArrayList<>(processed);
        result.replaceAll(info -> replacements.getOrDefault(info.pos(), info));
        return result;
    }

    private static boolean canHarden(StructureTemplate.StructureBlockInfo info) {
        BlockState state = info.state();
        var block = state.getBlock();
        return info.nbt() == null && !state.hasBlockEntity() && !(block instanceof AnvilBlock)
                && (block instanceof Fallable || block instanceof RawRockBlock
                    || state.is(TFCTags.Blocks.CAN_LANDSLIDE) || state.is(Blocks.NETHERRACK));
    }

    @Override
    @Nullable
    public StructureTemplate.StructureBlockInfo processBlock(
            LevelReader level,
            BlockPos offset,
            BlockPos pos,
            StructureTemplate.StructureBlockInfo original,
            StructureTemplate.StructureBlockInfo current,
            StructurePlaceSettings settings) {
        var pattern = StructureConversionContext.current();
        if (pattern == null) {
            return current;
        }

        BlockState converted = StructureBlockConverter.convert(current.state(), pattern);
        if (converted == current.state()) {
            return current;
        }
        return new StructureTemplate.StructureBlockInfo(
                current.pos(), converted, StructureBlockConverter.discardsBlockEntity(current.state()) ? null : current.nbt());
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return TFCSpells.STRUCTURE_MATERIAL_PROCESSOR.get();
    }
}
