package net.claustra01.tfcspells.structure.display;

import java.util.List;

import net.claustra01.tfcspells.conversion.display.DisplayEquipmentConverter;
import net.claustra01.tfcspells.loot.RewardTier;
import net.claustra01.tfcspells.loot.StructureRewardCatalog;
import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;

public final class DisplayEquipmentPlacement {
    private static final List<EquipmentSlot> ARMOR_STAND_SLOTS = List.of(
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND,
            EquipmentSlot.FEET,
            EquipmentSlot.LEGS,
            EquipmentSlot.CHEST,
            EquipmentSlot.HEAD);

    private DisplayEquipmentPlacement() {
    }

    public static void convert(Entity entity) {
        ResourceLocation structure = StructureConversionContext.currentStructure();
        RewardTier tier = StructureRewardCatalog.tierForStructure(structure);
        if (tier == null) {
            return;
        }

        RandomSource random = entity.level().getRandom();
        if (entity instanceof ItemFrame frame) {
            convertFrame(frame, tier, random);
        } else if (entity instanceof ArmorStand stand) {
            convertStand(stand, tier, random);
        }
    }

    private static void convertFrame(ItemFrame frame, RewardTier tier, RandomSource random) {
        ItemStack stack = frame.getItem();
        ItemStack converted = DisplayEquipmentConverter.convert(stack, tier, random);
        if (converted != stack) {
            frame.setItem(converted, false);
        }
    }

    private static void convertStand(ArmorStand stand, RewardTier tier, RandomSource random) {
        for (EquipmentSlot slot : ARMOR_STAND_SLOTS) {
            ItemStack stack = stand.getItemBySlot(slot);
            ItemStack converted = DisplayEquipmentConverter.convert(stack, tier, random);
            if (converted != stack) {
                stand.setItemSlot(slot, converted);
            }
        }
    }
}
