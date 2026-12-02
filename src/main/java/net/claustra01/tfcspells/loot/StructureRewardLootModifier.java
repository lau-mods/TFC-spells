package net.claustra01.tfcspells.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public final class StructureRewardLootModifier extends LootModifier {
    public static final MapCodec<StructureRewardLootModifier> CODEC = RecordCodecBuilder.mapCodec(
            instance -> codecStart(instance).apply(instance, StructureRewardLootModifier::new));

    private StructureRewardLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RewardTier tier = StructureRewardCatalog.tierFor(context);
        if (tier == null) {
            return generatedLoot;
        }
        ResourceKey<LootTable> table = StructureRewardCatalog.tableKey(context.getQueriedLootTableId());
        if (table == null) {
            return generatedLoot;
        }
        MinecraftServer server = context.getLevel().getServer();
        return StructureRewardConverter.convert(generatedLoot, tier, context.getRandom(), server, table);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
