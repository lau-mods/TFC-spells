package net.claustra01.tfcspells.loot;

import java.util.List;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Nullable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.dries007.tfc.common.component.TFCComponents;
import net.minecraft.core.component.DataComponentType;import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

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
            RandomSource random,
            MinecraftServer server,
            ResourceKey<LootTable> table) {
        ObjectArrayList<ItemStack> converted = new ObjectArrayList<>(loot.size());
        for (ItemStack stack : loot) {
            if (stack.isEmpty() || isProtected(stack, server, table)) {
                converted.add(stack);
                continue;
            }
            ItemStack fixed = FixedRewards.convert(stack);
            if (fixed != null) {
                converted.addAll(split(fixed));
                continue;
            }
            EquipmentKind equipment = EquipmentRules.kind(stack.getItem());
            if (equipment != null) {
                converted.addAll(convertEquipment(stack, equipment, tier, random, server, table));
                continue;
            }
            ItemStack resource = ResourceRewards.convert(stack, tier, random);
            converted.addAll(resource == null ? List.of(stack) : split(resource));
        }
        return converted;
    }

    private static List<ItemStack> convertEquipment(
            ItemStack stack,
            EquipmentKind equipment,
            RewardTier tier,
            RandomSource random,
            MinecraftServer server,
            ResourceKey<LootTable> table) {
        boolean unfinished = equipment.hasUnfinishedShapes() && random.nextFloat() < 0.6666667F;
        Item output = equipmentOutput(unfinished ? equipment.unfinishedShapes() : equipment.finishedShapes(), tier, random);
        if (output == null) {
            return List.of(stack);
        }
        ItemStack converted = new ItemStack(output, stack.getCount());
        if (!unfinished) {
            copyNameAndLore(stack, converted);
            if (hasEnchantments(stack)) {
                JsonObject source = LootProvenance.enchantSource(server, table, stack.getItem());
                if (source != null) {
                    converted = applyEnchantment(converted, stack, source, server, random);
                }
            }
        }
        return split(converted);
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

    private static boolean isProtected(ItemStack stack, MinecraftServer server, ResourceKey<LootTable> table) {
        if (hasUnsupportedComponents(stack)) {
            return true;
        }
        if (!hasEnchantments(stack)) {
            return false;
        }
        return EquipmentRules.kind(stack.getItem()) == null
                || LootProvenance.enchantSource(server, table, stack.getItem()) == null;
    }

    public static boolean hasUnsupportedComponents(ItemStack stack) {
        for (Entry<DataComponentType<?>, Optional<?>> entry : stack.getComponentsPatch().entrySet()) {
            if (entry.getValue().isPresent() && !HANDLED_COMPONENTS.contains(entry.getKey())) {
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

    private static ItemStack applyEnchantment(
            ItemStack stack,
            ItemStack sourceStack,
            JsonObject source,
            MinecraftServer server,
            RandomSource random) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, server.registryAccess());
        Optional<LootItemFunction> function = LootItemFunctions.ROOT_CODEC.parse(ops, source).result();
        if (function.isEmpty()) {
            return stack;
        }
        LootParams params = new LootParams.Builder(server.overworld()).create(LootContextParamSets.EMPTY);
        LootContext context = new LootContext.Builder(params).withOptionalRandomSource(random).create(Optional.empty());
        ItemStack enchanted = function.get().apply(stack, context);
        if (hasEnchantments(enchanted)) {
            return enchanted;
        }
        ItemStack rerolled = function.get().apply(new ItemStack(sourceStack.getItem()), context);
        ItemEnchantments enchantments = rerolled.get(DataComponents.ENCHANTMENTS);
        if (enchantments != null && !enchantments.isEmpty()) {
            enchanted.set(DataComponents.ENCHANTMENTS, enchantments);
        }
        return enchanted;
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
