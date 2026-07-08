package net.claustra01.tfcspells.mixin;

import net.claustra01.tfcspells.world.processor.TfcBlockReplacementProcessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "io.redspace.ironsspellbooks.worldgen.StructureFoundationProcessor", remap = false)
public abstract class StructureFoundationProcessorMixin {
    @Redirect(
            method = "processBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/ChunkAccess;setBlockState("
                            + "Lnet/minecraft/core/BlockPos;"
                            + "Lnet/minecraft/world/level/block/state/BlockState;"
                            + "Z)Lnet/minecraft/world/level/block/state/BlockState;"),
            remap = false)
    private BlockState tfcspells$replaceFoundationBlock(
            ChunkAccess chunk,
            BlockPos pos,
            BlockState state,
            boolean isMoving,
            LevelReader levelReader,
            BlockPos jigsawPiecePos,
            BlockPos jigsawPieceBottomCenterPos,
            StructureTemplate.StructureBlockInfo blockInfoLocal,
            StructureTemplate.StructureBlockInfo blockInfoGlobal,
            StructurePlaceSettings structurePlacementData) {
        BlockState replacement =
                TfcBlockReplacementProcessor.replaceGeneratedBlock(
                        levelReader, jigsawPiecePos, pos, state, "irons_spellbooks:foundation");
        return chunk.setBlockState(pos, replacement, isMoving);
    }
}
