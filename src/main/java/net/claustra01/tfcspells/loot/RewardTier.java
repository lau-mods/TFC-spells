package net.claustra01.tfcspells.loot;

import java.util.List;
import java.util.Locale;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum RewardTier implements StringRepresentable {
    ORDINARY(
            List.of("copper", "bronze", "bismuth_bronze", "black_bronze", "wrought_iron"),
            List.of("copper", "bronze", "bismuth_bronze", "black_bronze")),
    DANGEROUS(
            List.of("wrought_iron", "steel"),
            List.of("wrought_iron")),
    LATEGAME(
            List.of("steel", "black_steel"),
            List.of("steel"));

    public static final Codec<RewardTier> CODEC = StringRepresentable.fromEnum(RewardTier::values);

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

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
