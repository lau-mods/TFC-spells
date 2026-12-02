package net.claustra01.tfcspells.conversion;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import net.claustra01.tfcspells.TFCSpells;
import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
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
