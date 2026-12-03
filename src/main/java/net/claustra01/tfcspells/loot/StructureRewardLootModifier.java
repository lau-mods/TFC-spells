package net.claustra01.tfcspells.loot;

import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public final class StructureRewardLootModifier extends LootModifier {
    public static final MapCodec<StructureRewardLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).and(Codec.unboundedMap(ResourceLocation.CODEC,
                            Codec.unboundedMap(ResourceLocation.CODEC, LootItemFunctions.ROOT_CODEC))
                    .optionalFieldOf("enchantments", Map.of()).forGetter(modifier -> modifier.enchantments))
                    .apply(instance, StructureRewardLootModifier::new));

    private final Map<ResourceLocation, Map<ResourceLocation, LootItemFunction>> enchantments;

    private StructureRewardLootModifier(
            LootItemCondition[] conditions, Map<ResourceLocation, Map<ResourceLocation, LootItemFunction>> enchantments) {
        super(conditions);
        this.enchantments = Map.copyOf(enchantments);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RewardTier tier = StructureRewardCatalog.tierFor(context);
        if (tier == null) {
            return generatedLoot;
        }
        return StructureRewardConverter.convert(
                generatedLoot, tier, context, enchantments.getOrDefault(context.getQueriedLootTableId(), Map.of()));
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
