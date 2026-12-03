package net.claustra01.tfcspells.data.spawn;

import net.claustra01.tfcspells.TFCSpells;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = TFCSpells.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class NecromancerSpawnData {
    private NecromancerSpawnData() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        event.addProvider(new NecromancerBiomeTagProvider(
                event.getGenerator().getPackOutput(), event.getLookupProvider(), event.getExistingFileHelper()));
        event.addProvider(new NecromancerBiomeModifierProvider(event.getGenerator().getPackOutput()));
    }
}
