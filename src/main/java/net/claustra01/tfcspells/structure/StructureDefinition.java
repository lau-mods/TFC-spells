package net.claustra01.tfcspells.structure;

import java.util.List;

import net.minecraft.resources.ResourceLocation;

public record StructureDefinition(
        ResourceLocation id,
        Dimension dimension,
        int spacing,
        int separation,
        int salt,
        StartHeight startHeight,
        List<MaterialPattern> patterns) {

    public enum Dimension {
        OVERWORLD,
        NETHER
    }

    public record StartHeight(int minimum, int maximum) {
        public static StartHeight surface(int offset) {
            return new StartHeight(offset, offset);
        }

        public static StartHeight absolute(int y) {
            return new StartHeight(y, y);
        }

        public static StartHeight uniform(int minimum, int maximum) {
            return new StartHeight(minimum, maximum);
        }
    }
}
