package net.claustra01.tfcspells.loot;

import java.util.List;

public enum RewardTier {
    ORDINARY(
            List.of("copper", "bronze", "bismuth_bronze", "black_bronze", "wrought_iron"),
            List.of("copper", "bronze", "bismuth_bronze", "black_bronze")),
    DANGEROUS(
            List.of("wrought_iron", "steel"),
            List.of("wrought_iron")),
    LATEGAME(
            List.of("steel", "black_steel"),
            List.of("steel"));

    private final List<String> ingotMetals;
    private final List<String> equipmentMetals;

    RewardTier(List<String> ingotMetals, List<String> equipmentMetals) {
        this.ingotMetals = ingotMetals;
        this.equipmentMetals = equipmentMetals;
    }

    public List<String> ingotMetals() {
        return ingotMetals;
    }

    public List<String> equipmentMetals() {
        return equipmentMetals;
    }
}
