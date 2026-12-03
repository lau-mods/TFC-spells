package net.claustra01.tfcspells.loot;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class FixedRewards {
    private static final Map<Item, String> REPLACEMENTS = createReplacements();

    private FixedRewards() {
    }

    @Nullable
    public static ItemStack convert(ItemStack stack) {
        String path = REPLACEMENTS.get(stack.getItem());
        if (path == null) {
            return null;
        }
        Item output = RewardItems.get("tfc", path);
        return output == null || output == stack.getItem() ? stack : new ItemStack(output, stack.getCount());
    }

    private static Map<Item, String> createReplacements() {
        Map<Item, String> replacements = new LinkedHashMap<>();
        replacements.put(Items.PORKCHOP, "food/pork");
        replacements.put(Items.COOKED_PORKCHOP, "food/cooked_pork");
        replacements.put(Items.BEEF, "food/beef");
        replacements.put(Items.COOKED_BEEF, "food/cooked_beef");
        replacements.put(Items.CHICKEN, "food/chicken");
        replacements.put(Items.COOKED_CHICKEN, "food/cooked_chicken");
        replacements.put(Items.MUTTON, "food/mutton");
        replacements.put(Items.COOKED_MUTTON, "food/cooked_mutton");
        replacements.put(Items.RABBIT, "food/rabbit");
        replacements.put(Items.COOKED_RABBIT, "food/cooked_rabbit");
        replacements.put(Items.COD, "food/cod");
        replacements.put(Items.COOKED_COD, "food/cooked_cod");
        replacements.put(Items.SALMON, "food/salmon");
        replacements.put(Items.COOKED_SALMON, "food/cooked_salmon");
        replacements.put(Items.APPLE, "food/red_apple");
        replacements.put(Items.MELON_SLICE, "food/melon_slice");
        replacements.put(Items.CARROT, "food/carrot");
        replacements.put(Items.POTATO, "food/potato");
        replacements.put(Items.BAKED_POTATO, "food/baked_potato");
        replacements.put(Items.BEETROOT, "food/beet");
        replacements.put(Items.BREAD, "food/wheat_bread");
        replacements.put(Items.WHEAT, "food/wheat");
        replacements.put(Items.DRIED_KELP, "food/dried_kelp");
        replacements.put(Items.WHEAT_SEEDS, "seeds/wheat");
        replacements.put(Items.BEETROOT_SEEDS, "seeds/beet");
        replacements.put(Items.PUMPKIN_SEEDS, "seeds/pumpkin");
        replacements.put(Items.MELON_SEEDS, "seeds/melon");
        replacements.put(Items.TORCH, "torch");
        return Map.copyOf(replacements);
    }
}
