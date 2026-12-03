package net.claustra01.tfcspells.loot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class EquipmentRules {
    private static final List<String> TOOL_MATERIALS =
            List.of("wooden", "stone", "golden", "iron", "diamond", "netherite");
    private static final List<String> ARMOR_MATERIALS =
            List.of("leather", "chainmail", "golden", "iron", "diamond", "netherite");
    private static final EquipmentKind PICKAXE = new EquipmentKind(
            List.of("pickaxe_head", "propick_head"), List.of("pickaxe", "propick"));
    private static final EquipmentKind AXE = new EquipmentKind(
            List.of("axe_head", "saw_blade"), List.of("axe", "saw"));
    private static final EquipmentKind HOE = new EquipmentKind(
            List.of("hoe_head", "scythe_blade"), List.of("hoe", "scythe"));
    private static final EquipmentKind SWORD = new EquipmentKind(
            List.of("sword_blade", "javelin_head", "mace_head"), List.of("sword", "javelin", "mace"));
    private static final EquipmentKind SHOVEL = new EquipmentKind(
            List.of("shovel_head"), List.of("shovel"));
    private static final EquipmentKind HELMET = new EquipmentKind(
            List.of("unfinished_helmet"), List.of("helmet"));
    private static final EquipmentKind CHESTPLATE = new EquipmentKind(
            List.of("unfinished_chestplate"), List.of("chestplate"));
    private static final EquipmentKind LEGGINGS = new EquipmentKind(
            List.of("unfinished_greaves"), List.of("greaves"));
    private static final EquipmentKind BOOTS = new EquipmentKind(
            List.of("unfinished_boots"), List.of("boots"));
    private static final EquipmentKind SHEARS = new EquipmentKind(List.of(), List.of("shears"));
    private static final EquipmentKind SHIELD = new EquipmentKind(List.of(), List.of("shield"));
    private static final EquipmentKind HORSE_ARMOR = new EquipmentKind(List.of(), List.of("horse_armor"));
    private static final EquipmentKind FISHING_ROD = new EquipmentKind(List.of(), List.of("fishing_rod"));
    private static final Map<Item, EquipmentKind> KINDS = createKinds();

    private EquipmentRules() {
    }

    @Nullable
    public static EquipmentKind kind(Item item) {
        return KINDS.get(item);
    }

    private static Map<Item, EquipmentKind> createKinds() {
        Map<Item, EquipmentKind> kinds = new LinkedHashMap<>();
        for (String material : TOOL_MATERIALS) {
            add(kinds, material + "_pickaxe", PICKAXE);
            add(kinds, material + "_axe", AXE);
            add(kinds, material + "_hoe", HOE);
            add(kinds, material + "_sword", SWORD);
            add(kinds, material + "_shovel", SHOVEL);
        }
        for (String material : ARMOR_MATERIALS) {
            add(kinds, material + "_helmet", HELMET);
            add(kinds, material + "_chestplate", CHESTPLATE);
            add(kinds, material + "_leggings", LEGGINGS);
            add(kinds, material + "_boots", BOOTS);
        }
        add(kinds, "shears", SHEARS);
        add(kinds, "shield", SHIELD);
        add(kinds, "iron_horse_armor", HORSE_ARMOR);
        add(kinds, "golden_horse_armor", HORSE_ARMOR);
        add(kinds, "diamond_horse_armor", HORSE_ARMOR);
        add(kinds, "fishing_rod", FISHING_ROD);
        return Map.copyOf(kinds);
    }

    private static void add(Map<Item, EquipmentKind> kinds, String path, EquipmentKind kind) {
        BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(path))
                .ifPresent(item -> kinds.put(item, kind));
    }
}
