package net.claustra01.tfcspells.spawn;

import net.claustra01.tfcspells.TFCSpells;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = TFCSpells.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class NecromancerSpawnRegistration {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(
            TFCSpells.MOD_ID, "necromancer_spawns");

    private NecromancerSpawnRegistration() {
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(
                NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
                helper -> helper.register(ID, NecromancerSpawnsBiomeModifier.CODEC));
    }
}
