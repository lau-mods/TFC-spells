package net.claustra01.tfcspells.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class StructureConversionContext {
    private static final ThreadLocal<MaterialPattern> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<ResourceLocation> CURRENT_STRUCTURE = new ThreadLocal<>();

    private StructureConversionContext() {
    }

    public static void begin(long worldSeed, ResourceLocation structureId, BlockPos startPosition) {
        MaterialPattern pattern = StructureDefinitions.select(worldSeed, structureId, startPosition);
        if (pattern != null) {
            CURRENT.set(pattern);
            CURRENT_STRUCTURE.set(structureId);
        }
    }

    public static MaterialPattern current() {
        return CURRENT.get();
    }

    public static ResourceLocation currentStructure() {
        return CURRENT_STRUCTURE.get();
    }

    public static void end() {
        CURRENT.remove();
        CURRENT_STRUCTURE.remove();
    }
}
