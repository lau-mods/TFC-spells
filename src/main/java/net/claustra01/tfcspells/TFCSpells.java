package net.claustra01.tfcspells;

import com.mojang.serialization.MapCodec;
import net.claustra01.tfcspells.conversion.StructureMaterialProcessor;
import net.claustra01.tfcspells.data.PatternGalleryProvider;
import net.claustra01.tfcspells.data.StructureBiomeTagProvider;
import net.claustra01.tfcspells.data.loot.LootDataProvider;
import net.claustra01.tfcspells.loot.StructureRewardLootModifier;
import net.claustra01.tfcspells.loot.TargetStructureRewardCondition;
import net.claustra01.tfcspells.test.GameTestReport;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(TFCSpells.MOD_ID)
public final class TFCSpells {
    public static final String MOD_ID = "tfcspells";
    private static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSORS =
            DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, MOD_ID);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<StructureMaterialProcessor>>
            STRUCTURE_MATERIAL_PROCESSOR = STRUCTURE_PROCESSORS.register(
                    "structure_material", () -> () -> StructureMaterialProcessor.CODEC);
    private static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, MOD_ID);
    public static final DeferredHolder<LootItemConditionType, LootItemConditionType>
            TARGET_STRUCTURE_REWARD_CONDITION = LOOT_CONDITIONS.register(
                    "target_structure_reward", () -> new LootItemConditionType(TargetStructureRewardCondition.CODEC));
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);
    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<StructureRewardLootModifier>>
            STRUCTURE_REWARD_LOOT_MODIFIER = LOOT_MODIFIER_SERIALIZERS.register(
                    "structure_rewards", () -> StructureRewardLootModifier.CODEC);

    public TFCSpells(IEventBus modEventBus) {
        STRUCTURE_PROCESSORS.register(modEventBus);
        LOOT_CONDITIONS.register(modEventBus);
        LOOT_MODIFIER_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(this::gatherData);
        GameTestReport.install();
    }

    private void gatherData(GatherDataEvent event) {
        event.addProvider(new StructureBiomeTagProvider(
                event.getGenerator().getPackOutput(), event.getLookupProvider(), event.getExistingFileHelper()));
        event.addProvider(new PatternGalleryProvider(
                event.getGenerator().getPackOutput(), event.getResourceManager(PackType.SERVER_DATA)));
        event.addProvider(new LootDataProvider(event.getGenerator().getPackOutput()));
    }
}
