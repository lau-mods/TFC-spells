package net.claustra01.tfcspells.loot;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Nullable;

import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.registries.ComponentRegistry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.dries007.tfc.common.component.TFCComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

public final class StructureRewardConverter {
    private static final Set<DataComponentType<?>> HANDLED_COMPONENTS = Set.of(
            DataComponents.CUSTOM_NAME,
            DataComponents.LORE,
            DataComponents.DAMAGE,
            DataComponents.MAX_DAMAGE,
            DataComponents.MAX_STACK_SIZE,
            DataComponents.REPAIR_COST,
            DataComponents.ENCHANTMENTS,
            DataComponents.STORED_ENCHANTMENTS,
            DataComponents.ATTRIBUTE_MODIFIERS,
            DataComponents.TOOL,
            DataComponents.RARITY,
            DataComponents.ITEM_NAME,
            DataComponents.FOOD,
            DataComponents.FIRE_RESISTANT,
            DataComponents.ENCHANTMENT_GLINT_OVERRIDE,
            DataComponents.HIDE_TOOLTIP,
            TFCComponents.FOOD.get(),
            TFCComponents.HEAT.get());

    private StructureRewardConverter() {
    }

    public static ObjectArrayList<ItemStack> convert(
            ObjectArrayList<ItemStack> loot,
            RewardTier tier,
            LootContext context,
            Map<ResourceLocation, LootItemFunction> enchantments) {
        ObjectArrayList<ItemStack> converted = new ObjectArrayList<>(loot.size());
        for (ItemStack stack : loot) {
            if (stack.isEmpty()) {
                converted.add(stack);
                continue;
            }
            ISpellContainer spells = ISpellContainer.get(stack);
            String spellSwordMetal = spells == null || spells.isEmpty() ? null : spellSwordMetal(stack);
            if (hasUnsupportedComponents(stack, spellSwordMetal != null)) {
                converted.add(stack);
                continue;
            }
            EquipmentKind equipment = EquipmentRules.kind(stack.getItem());
            LootItemFunction enchantment = null;
            if (hasEnchantments(stack)) {
                if (equipment != null) {
                    enchantment = enchantments.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
                }
                if (enchantment == null) {
                    converted.add(stack);
                    continue;
                }
            }
            if (spellSwordMetal != null) {
                Item output = RewardItems.get("tfc", "metal/sword/" + spellSwordMetal);
                if (output == null) {
                    converted.add(stack);
                } else {
                    ItemStack finished = finishEquipment(stack, output, context, enchantment);
                    ISpellContainer.set(finished, spells);
                    converted.addAll(split(finished));
                }
                continue;
            }
            ItemStack fixed = FixedRewards.convert(stack);
            if (fixed != null) {
                converted.addAll(split(fixed));
                continue;
            }
            if (equipment != null) {
                converted.addAll(convertEquipment(stack, equipment, tier, context, enchantment));
                continue;
            }
            ItemStack resource = ResourceRewards.convert(stack, tier, context.getRandom());
            converted.addAll(resource == null ? List.of(stack) : split(resource));
        }
        return converted;
    }

    @Nullable
    private static String spellSwordMetal(ItemStack stack) {
        if (stack.is(Items.IRON_SWORD)) {
            return "wrought_iron";
        }
        if (stack.is(Items.DIAMOND_SWORD)) {
            return "steel";
        }
        return stack.is(Items.NETHERITE_SWORD) ? "black_steel" : null;
    }

    private static List<ItemStack> convertEquipment(
            ItemStack stack,
            EquipmentKind equipment,
            RewardTier tier,
            LootContext context,
            @Nullable LootItemFunction enchantment) {
        RandomSource random = context.getRandom();
        boolean unfinished = equipment.hasUnfinishedShapes() && random.nextFloat() < 0.6666667F;
        Item output = equipmentOutput(unfinished ? equipment.unfinishedShapes() : equipment.finishedShapes(), tier, random);
        if (output == null) {
            return List.of(stack);
        }
        return split(unfinished ? new ItemStack(output, stack.getCount())
                : finishEquipment(stack, output, context, enchantment));
    }

    private static ItemStack finishEquipment(
            ItemStack source, Item output, LootContext context, @Nullable LootItemFunction enchantment) {
        ItemStack finished = new ItemStack(output, source.getCount());
        copyNameAndLore(source, finished);
        return enchantment == null ? finished : enchantment.apply(finished, context);
    }

    public static ItemStack convertFinishedEquipment(
            ItemStack stack, EquipmentKind equipment, RewardTier tier, RandomSource random) {
        Item output = equipmentOutput(equipment.finishedShapes(), tier, random);
        if (output == null) {
            return stack;
        }
        ItemStack converted = new ItemStack(output, stack.getCount());
        copyNameAndLore(stack, converted);
        return converted;
    }

    @Nullable
    private static Item equipmentOutput(List<String> shapes, RewardTier tier, RandomSource random) {
        String shape = ResourceRewards.pick(shapes, random);
        String metal = ResourceRewards.pick(tier.equipmentMetals(), random);
        return RewardItems.get("tfc", "metal/" + shape + "/" + metal);
    }

    public static boolean hasUnsupportedComponents(ItemStack stack) {
        return hasUnsupportedComponents(stack, false);
    }

    private static boolean hasUnsupportedComponents(ItemStack stack, boolean allowSpellContainer) {
        for (Entry<DataComponentType<?>, Optional<?>> entry : stack.getComponentsPatch().entrySet()) {
            if (entry.getValue().isPresent() && !HANDLED_COMPONENTS.contains(entry.getKey())
                    && !(allowSpellContainer && entry.getKey() == ComponentRegistry.SPELL_CONTAINER.get())) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasEnchantments(ItemStack stack) {
        ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
        if (enchantments != null && !enchantments.isEmpty()) {
            return true;
        }
        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return stored != null && !stored.isEmpty();
    }

    public static void copyNameAndLore(ItemStack source, ItemStack target) {
        Component name = source.get(DataComponents.CUSTOM_NAME);
        if (name != null) {
            target.set(DataComponents.CUSTOM_NAME, name);
        }
        ItemLore lore = source.get(DataComponents.LORE);
        if (lore != null) {
            target.set(DataComponents.LORE, lore);
        }
    }

    private static List<ItemStack> split(ItemStack stack) {
        int max = stack.getMaxStackSize();
        int remaining = stack.getCount();
        if (remaining <= max) {
            return List.of(stack);
        }
        ObjectArrayList<ItemStack> stacks = new ObjectArrayList<>();
        while (remaining > 0) {
            ItemStack part = stack.copy();
            part.setCount(Math.min(remaining, max));
            stacks.add(part);
            remaining -= part.getCount();
        }
        return stacks;
    }
}
