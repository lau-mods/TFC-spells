package net.claustra01.tfcspells.structure;

import static net.claustra01.tfcspells.structure.StructureDefinition.Dimension.NETHER;
import static net.claustra01.tfcspells.structure.StructureDefinition.Dimension.OVERWORLD;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

public final class StructureDefinitions {
    private static final Map<ResourceLocation, StructureDefinition> DEFINITIONS = createDefinitions();

    private StructureDefinitions() {
    }

    public static Map<ResourceLocation, StructureDefinition> all() {
        return DEFINITIONS;
    }

    public static StructureDefinition get(ResourceLocation id) {
        return DEFINITIONS.get(id);
    }

    public static MaterialPattern select(long worldSeed, ResourceLocation structureId, BlockPos startPosition) {
        StructureDefinition definition = DEFINITIONS.get(structureId);
        if (definition == null) {
            return null;
        }

        long value = worldSeed ^ startPosition.asLong();
        value ^= (long) structureId.toString().hashCode() * 0x9E3779B97F4A7C15L;
        value = mix(value);
        return definition.patterns().get(Math.floorMod(value, definition.patterns().size()));
    }

    private static long mix(long value) {
        value = (value ^ value >>> 30) * 0xBF58476D1CE4E5B9L;
        value = (value ^ value >>> 27) * 0x94D049BB133111EBL;
        return value ^ value >>> 31;
    }

    private static Map<ResourceLocation, StructureDefinition> createDefinitions() {
        Map<ResourceLocation, StructureDefinition> definitions = new LinkedHashMap<>();
        add(definitions, "mountain_tower", OVERWORLD, 45, 33, 194767080,
                StructureDefinition.StartHeight.surface(0),
                pattern("diorite", "spruce"), pattern("granite", "pine"));
        add(definitions, "mangrove_hut", OVERWORLD, 25, 18, 169476080,
                StructureDefinition.StartHeight.surface(-2),
                pattern("limestone", "mangrove"), pattern("chert", "willow"));
        add(definitions, "pyromancer_tower", OVERWORLD, 85, 50, 1512684,
                StructureDefinition.StartHeight.surface(0),
                pattern("rhyolite", "sequoia"), pattern("basalt", "blackwood"));
        add(definitions, "evoker_fort", OVERWORLD, 85, 50, 684512,
                StructureDefinition.StartHeight.surface(0),
                pattern("andesite", "oak"), pattern("gabbro", "blackwood"));
        add(definitions, "ice_spider_den", OVERWORLD, 85, 50, 126346,
                StructureDefinition.StartHeight.surface(0),
                pattern("diorite", null), pattern("chalk", null));
        add(definitions, "impaled_icebreaker", OVERWORLD, 75, 50, 87959402,
                StructureDefinition.StartHeight.surface(-1),
                pattern(null, "spruce"), pattern(null, "pine"));
        add(definitions, "catacombs", OVERWORLD, 72, 48, 1794563212,
                StructureDefinition.StartHeight.uniform(-40, 20),
                pattern("slate", "blackwood"), pattern("limestone", "oak"));
        add(definitions, "ancient_battleground", NETHER, 35, 12, 1111569999,
                StructureDefinition.StartHeight.uniform(35, 75),
                new MaterialPattern("basalt", null, true));
        add(definitions, "citadel", NETHER, 100, 80, 199995600,
                StructureDefinition.StartHeight.absolute(33),
                new MaterialPattern("basalt", null, true));
        return Collections.unmodifiableMap(definitions);
    }

    private static MaterialPattern pattern(String stone, String wood) {
        return new MaterialPattern(stone, wood, false);
    }

    private static void add(
            Map<ResourceLocation, StructureDefinition> definitions,
            String path,
            StructureDefinition.Dimension dimension,
            int spacing,
            int separation,
            int salt,
            StructureDefinition.StartHeight startHeight,
            MaterialPattern... patterns) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("irons_spellbooks", path);
        definitions.put(id, new StructureDefinition(id, dimension, spacing, separation, salt, startHeight, List.of(patterns)));
    }
}
