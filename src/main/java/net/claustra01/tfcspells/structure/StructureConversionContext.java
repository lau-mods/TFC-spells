package net.claustra01.tfcspells.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class StructureConversionContext {
    private static final ThreadLocal<MaterialPattern> CURRENT = new ThreadLocal<>();

    private StructureConversionContext() {
    }

    public static void begin(long worldSeed, ResourceLocation structureId, BlockPos startPosition) {
        MaterialPattern pattern = StructureDefinitions.select(worldSeed, structureId, startPosition);
        if (pattern != null) {
            CURRENT.set(pattern);
        }
    }

    public static MaterialPattern current() {
        return CURRENT.get();
    }

    public static void end() {
        CURRENT.remove();
    }
}
