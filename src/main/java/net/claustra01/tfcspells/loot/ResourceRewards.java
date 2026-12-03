package net.claustra01.tfcspells.loot;

import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public final class ResourceRewards {
    private static final String CONVERTED_TAG = "tfcspells_converted";
    private static final List<String> GEMS = List.of(
            "gem/amethyst",
            "gem/diamond",
            "gem/emerald",
            "gem/lapis_lazuli",
            "gem/opal",
            "gem/pyrite",
            "gem/ruby",
            "gem/sapphire",
            "gem/topaz");
    private static final List<String> SMALL_IRON_ORES = List.of(
            "ore/small_hematite", "ore/small_magnetite", "ore/small_limonite");
    private static final List<String> RICH_IRON_ORES = List.of(
            "ore/rich_hematite", "ore/rich_magnetite", "ore/rich_limonite");
    private static final List<Candidate> COALS = List.of(
            new Candidate("minecraft", "charcoal"),
            new Candidate("tfc", "ore/bituminous_coal"),
            new Candidate("tfc", "ore/lignite"),
            new Candidate("tfc", "ore/graphite"));
    private static final List<Candidate> OTHER_MATERIALS = List.of(
            new Candidate("tfc", "powder/flux"),
            new Candidate("minecraft", "glass"),
            new Candidate("minecraft", "glass_pane"),
            new Candidate("tfc", "kaolin_clay"),
            new Candidate("tfc", "powder/wood_ash"),
            new Candidate("tfc", "powder/saltpeter"),
            new Candidate("tfc", "powder/sylvite"));
    private static final Set<Item> GEM_INPUTS = Set.of(
            Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.AMETHYST_SHARD);
    private static final Set<Item> INGOT_INPUTS = Set.of(
            Items.IRON_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT);
    private static final Set<Item> BLOCK_INPUTS = Set.of(
            Items.IRON_BLOCK, Items.GOLD_BLOCK, Items.COPPER_BLOCK);
    private static final Set<Item> COAL_INPUTS = Set.of(Items.COAL, Items.CHARCOAL);
    private static final Set<Item> OTHER_INPUTS = Set.of(Items.CRYING_OBSIDIAN, Items.QUARTZ);

    private ResourceRewards() {
    }

    @Nullable
    public static ItemStack convert(ItemStack stack, RewardTier tier, RandomSource random) {
        Item input = stack.getItem();
        if (GEM_INPUTS.contains(input)) {
            return replace(stack, "tfc", pick(GEMS, random));
        }
        if (INGOT_INPUTS.contains(input)) {
            return replace(stack, "tfc", "metal/ingot/" + pick(tier.ingotMetals(), random));
        }
        if (BLOCK_INPUTS.contains(input)) {
            return replace(stack, "tfc", "metal/double_ingot/" + pick(tier.ingotMetals(), random));
        }
        if (input == Items.IRON_NUGGET) {
            return replace(stack, "tfc", pick(SMALL_IRON_ORES, random));
        }
        if (input == Items.RAW_IRON) {
            return replace(stack, "tfc", pick(RICH_IRON_ORES, random));
        }
        if (input == Items.GOLD_NUGGET) {
            return replace(stack, "tfc", "ore/small_native_gold");
        }
        if (input == Items.CHAIN) {
            return replace(stack, "tfc", "metal/chain/wrought_iron");
        }
        if (COAL_INPUTS.contains(input)) {
            ItemStack converted = replace(stack, pick(COALS, random));
            if (input == Items.COAL && converted.getItem() == Items.CHARCOAL) {
                CompoundTag tag = new CompoundTag();
                tag.putBoolean(CONVERTED_TAG, true);
                converted.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
            return converted;
        }
        return OTHER_INPUTS.contains(input) ? replace(stack, pick(OTHER_MATERIALS, random)) : null;
    }

    public static <T> T pick(List<T> values, RandomSource random) {
        return values.get(random.nextInt(values.size()));
    }

    private static ItemStack replace(ItemStack stack, Candidate candidate) {
        return replace(stack, candidate.namespace(), candidate.path());
    }

    private static ItemStack replace(ItemStack stack, String namespace, String path) {
        Item output = RewardItems.get(namespace, path);
        return output == null || output == stack.getItem() ? stack : new ItemStack(output, stack.getCount());
    }

    private record Candidate(String namespace, String path) {
    }
}
