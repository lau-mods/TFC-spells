package net.claustra01.tfcspells.mixin;

import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.claustra01.tfcspells.structure.StructureDefinitions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StructureStart.class)
public abstract class StructureStartMixin {
    @Inject(method = "placeInChunk", at = @At("HEAD"))
    private void tfcspells$beginConversion(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox box,
            ChunkPos chunkPos,
            CallbackInfo callback) {
        StructureStart start = (StructureStart) (Object) this;
        ResourceLocation structureId = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(start.getStructure());
        if (structureId == null || StructureDefinitions.get(structureId) == null || start.getPieces().isEmpty()) {
            return;
        }

        BoundingBox firstPiece = start.getPieces().getFirst().getBoundingBox();
        BlockPos startPosition = new BlockPos(firstPiece.getCenter().getX(), firstPiece.minY(), firstPiece.getCenter().getZ());
        StructureConversionContext.begin(level.getSeed(), structureId, startPosition);
    }

    @Inject(method = "placeInChunk", at = @At("RETURN"))
    private void tfcspells$endConversion(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox box,
            ChunkPos chunkPos,
            CallbackInfo callback) {
        StructureConversionContext.end();
    }
}
