package net.claustra01.tfcspells.loot;

import com.mojang.serialization.MapCodec;

import net.claustra01.tfcspells.TFCSpells;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public final class TargetStructureRewardCondition implements LootItemCondition {
    public static final TargetStructureRewardCondition INSTANCE = new TargetStructureRewardCondition();
    public static final MapCodec<TargetStructureRewardCondition> CODEC = MapCodec.unit(INSTANCE);

    private TargetStructureRewardCondition() {
    }

    @Override
    public LootItemConditionType getType() {
        return TFCSpells.TARGET_STRUCTURE_REWARD_CONDITION.get();
    }

    @Override
    public boolean test(LootContext context) {
        return StructureRewardCatalog.tierFor(context) != null;
    }
}
