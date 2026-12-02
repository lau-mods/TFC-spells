package net.claustra01.tfcspells.conversion.display;

import net.claustra01.tfcspells.loot.EquipmentKind;
import net.claustra01.tfcspells.loot.EquipmentRules;
import net.claustra01.tfcspells.loot.RewardTier;
import net.claustra01.tfcspells.loot.StructureRewardConverter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class DisplayEquipmentConverter {
    private DisplayEquipmentConverter() {
    }

    public static ItemStack convert(ItemStack stack, RewardTier tier, RandomSource random) {
        EquipmentKind equipment = EquipmentRules.kind(stack.getItem());
        if (equipment == null
                || StructureRewardConverter.hasUnsupportedComponents(stack)
                || StructureRewardConverter.hasEnchantments(stack)) {
            return stack;
        }
        return StructureRewardConverter.convertFinishedEquipment(stack, equipment, tier, random);
    }
}
