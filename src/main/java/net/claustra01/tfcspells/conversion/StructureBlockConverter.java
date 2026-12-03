package net.claustra01.tfcspells.conversion;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import net.claustra01.tfcspells.structure.MaterialPattern;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public final class StructureBlockConverter {
    private static final Set<String> FURNACES = Set.of("furnace", "blast_furnace", "smoker");
    private static final Set<String> WOODS = Set.of(
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped");
    private static final Map<String, String> STONE_FORMS = Map.ofEntries(
            Map.entry("stone", "raw"),
            Map.entry("andesite", "raw"),
            Map.entry("diorite", "raw"),
            Map.entry("granite", "raw"),
            Map.entry("deepslate", "raw"),
            Map.entry("tuff", "raw"),
            Map.entry("basalt", "raw"),
            Map.entry("polished_andesite", "smooth"),
            Map.entry("polished_diorite", "smooth"),
            Map.entry("polished_granite", "smooth"),
            Map.entry("polished_basalt", "smooth"),
            Map.entry("smooth_basalt", "smooth"),
            Map.entry("smooth_stone", "smooth"),
            Map.entry("polished_deepslate", "smooth"),
            Map.entry("polished_blackstone", "smooth"),
            Map.entry("cobblestone", "cobble"),
            Map.entry("cobbled_deepslate", "cobble"),
            Map.entry("blackstone", "cobble"),
            Map.entry("mossy_cobblestone", "mossy_cobble"),
            Map.entry("stone_bricks", "bricks"),
            Map.entry("deepslate_bricks", "bricks"),
            Map.entry("deepslate_tiles", "bricks"),
            Map.entry("polished_blackstone_bricks", "bricks"),
            Map.entry("mossy_stone_bricks", "mossy_bricks"),
            Map.entry("cracked_stone_bricks", "cracked_bricks"),
            Map.entry("cracked_deepslate_bricks", "cracked_bricks"),
            Map.entry("cracked_deepslate_tiles", "cracked_bricks"),
            Map.entry("cracked_polished_blackstone_bricks", "cracked_bricks"),
            Map.entry("chiseled_stone_bricks", "chiseled"),
            Map.entry("chiseled_deepslate", "chiseled"),
            Map.entry("chiseled_polished_blackstone", "chiseled"));

    private StructureBlockConverter() {
    }

    public static BlockState convert(BlockState source, MaterialPattern pattern) {
        ResourceLocation sourceId = BuiltInRegistries.BLOCK.getKey(source.getBlock());
        if (!sourceId.getNamespace().equals("minecraft")) {
            return source;
        }

        String path = sourceId.getPath();
        if (FURNACES.contains(path)) {
            return firepit(source);
        }

        ResourceLocation targetId = stoneTarget(path, pattern);
        if (targetId == null) {
            targetId = woodTarget(path, pattern);
        }
        if (targetId == null) {
            return source;
        }

        Block target = BuiltInRegistries.BLOCK.get(targetId);
        if (target == null || BuiltInRegistries.BLOCK.getKey(target).equals(BuiltInRegistries.BLOCK.getDefaultKey())) {
            throw new IllegalStateException("Missing structure conversion target " + targetId);
        }
        return copySharedProperties(source, target.defaultBlockState());
    }

    public static boolean discardsBlockEntity(BlockState source) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(source.getBlock());
        return id.getNamespace().equals("minecraft") && FURNACES.contains(id.getPath());
    }

    private static ResourceLocation stoneTarget(String path, MaterialPattern pattern) {
        if (pattern.stone() == null) {
            return null;
        }
        if (pattern.preserveBlackstone() && path.contains("blackstone")) {
            return null;
        }
        if (path.equals("stone_button") || path.equals("polished_blackstone_button")) {
            return ResourceLocation.fromNamespaceAndPath("tfc", "rock/button/" + pattern.stone());
        }
        if (path.equals("stone_pressure_plate") || path.equals("polished_blackstone_pressure_plate")) {
            return ResourceLocation.fromNamespaceAndPath("tfc", "rock/pressure_plate/" + pattern.stone());
        }

        String suffix = "";
        String base = path;
        for (String candidate : new String[] {"_stairs", "_slab", "_wall"}) {
            if (path.endsWith(candidate)) {
                suffix = candidate;
                base = path.substring(0, path.length() - candidate.length());
                break;
            }
        }

        base = switch (base) {
            case "stone_brick" -> "stone_bricks";
            case "deepslate_brick" -> "deepslate_bricks";
            case "deepslate_tile" -> "deepslate_tiles";
            case "polished_blackstone_brick" -> "polished_blackstone_bricks";
            case "mossy_stone_brick" -> "mossy_stone_bricks";
            default -> base;
        };

        String form = STONE_FORMS.get(base);
        if (form == null) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath("tfc", "rock/" + form + "/" + pattern.stone() + suffix);
    }

    private static ResourceLocation woodTarget(String path, MaterialPattern pattern) {
        if (path.equals("chest") || path.equals("trapped_chest") || path.equals("lectern") || path.equals("crafting_table")) {
            if (pattern.wood() == null) {
                return null;
            }
            String form = path.equals("crafting_table") ? "workbench" : path;
            return tfcWood(form, pattern.wood());
        }

        String sourceWood = null;
        for (String wood : WOODS) {
            if (path.startsWith(wood + "_") || path.startsWith("stripped_" + wood + "_")) {
                sourceWood = wood;
                break;
            }
        }
        if (sourceWood == null) {
            return null;
        }

        String targetWood = pattern.wood();
        String namespace = "tfc";
        if (targetWood == null) {
            if (!sourceWood.equals("crimson") && !sourceWood.equals("warped")) {
                return null;
            }
            targetWood = sourceWood;
            namespace = "tfcoverdims";
        }

        String form;
        if (path.startsWith("stripped_") && (path.endsWith("_log") || path.endsWith("_stem"))) {
            form = "stripped_log";
        } else if (path.startsWith("stripped_") && (path.endsWith("_wood") || path.endsWith("_hyphae"))) {
            form = "stripped_wood";
        } else if (path.endsWith("_log") || path.endsWith("_stem")) {
            form = "log";
        } else if (path.endsWith("_wood") || path.endsWith("_hyphae")) {
            form = "wood";
        } else if (path.endsWith("_planks")) {
            form = "planks";
        } else if (path.endsWith("_stairs")) {
            return ResourceLocation.fromNamespaceAndPath(namespace, "wood/planks/" + targetWood + "_stairs");
        } else if (path.endsWith("_slab")) {
            return ResourceLocation.fromNamespaceAndPath(namespace, "wood/planks/" + targetWood + "_slab");
        } else if (path.endsWith("_fence_gate")) {
            form = "fence_gate";
        } else if (path.endsWith("_fence")) {
            form = "fence";
        } else if (path.endsWith("_trapdoor")) {
            form = "trapdoor";
        } else if (path.endsWith("_door")) {
            form = "door";
        } else if (path.endsWith("_button")) {
            form = "button";
        } else if (path.endsWith("_pressure_plate")) {
            form = "pressure_plate";
        } else {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(namespace, "wood/" + form + "/" + targetWood);
    }

    private static ResourceLocation tfcWood(String form, String wood) {
        return ResourceLocation.fromNamespaceAndPath("tfc", "wood/" + form + "/" + wood);
    }

    private static BlockState firepit(BlockState source) {
        Block target = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("tfc", "firepit"));
        BlockState result = target.defaultBlockState();
        Property<?> facing = source.getBlock().getStateDefinition().getProperty("facing");
        if (facing != null && source.getValue(facing) instanceof Direction direction) {
            result = setByName(result, "axis", direction.getAxis() == Direction.Axis.X ? "x" : "z");
        }
        return result;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState copySharedProperties(BlockState source, BlockState target) {
        BlockState result = target;
        for (Property sourceProperty : source.getProperties()) {
            Property<?> targetProperty = result.getBlock().getStateDefinition().getProperty(sourceProperty.getName());
            if (targetProperty != null) {
                result = setByName(result, targetProperty.getName(), sourceProperty.getName(source.getValue(sourceProperty)));
            }
        }
        return result;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState setByName(BlockState state, String propertyName, String valueName) {
        Property property = state.getBlock().getStateDefinition().getProperty(propertyName);
        if (property == null) {
            return state;
        }
        return setByName(state, property, valueName);
    }

    private static <T extends Comparable<T>> BlockState setByName(BlockState state, Property<T> property, String valueName) {
        Optional<T> value = property.getValue(valueName);
        return value.map(comparable -> state.setValue(property, comparable)).orElse(state);
    }
}
