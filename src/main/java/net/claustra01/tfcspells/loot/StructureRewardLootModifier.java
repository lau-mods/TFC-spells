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
            codecStart(instance).and(instance.group(
                    RewardTier.CODEC.fieldOf("profile").forGetter(modifier -> modifier.profile),
                    Codec.unboundedMap(ResourceLocation.CODEC, LootItemFunctions.ROOT_CODEC)
                            .optionalFieldOf("enchantments", Map.of()).forGetter(modifier -> modifier.enchantments)))
                    .apply(instance, StructureRewardLootModifier::new));

    private final RewardTier profile;
    private final Map<ResourceLocation, LootItemFunction> enchantments;

    public StructureRewardLootModifier(
            LootItemCondition[] conditions, RewardTier profile, Map<ResourceLocation, LootItemFunction> enchantments) {
        super(conditions);
        this.profile = profile;
        this.enchantments = Map.copyOf(enchantments);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        return StructureRewardConverter.convert(generatedLoot, profile, context, enchantments);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
