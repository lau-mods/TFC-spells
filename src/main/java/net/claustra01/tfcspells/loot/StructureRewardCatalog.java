package net.claustra01.tfcspells.loot;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public final class StructureRewardCatalog {
    private static final Map<ResourceKey<LootTable>, RewardTier> TABLES = createTables();
    private static final Map<ResourceLocation, RewardTier> STRUCTURE_TIERS = createStructureTiers();

    private StructureRewardCatalog() {
    }

    public static Map<ResourceKey<LootTable>, RewardTier> tables() {
        return TABLES;
    }

    @Nullable
    public static RewardTier tierFor(@Nullable ResourceKey<LootTable> table) {
        return table == null ? null : TABLES.get(table);
    }

    @Nullable
    public static RewardTier tierForStructure(ResourceLocation structure) {
        return STRUCTURE_TIERS.get(structure);
    }

    private static Map<ResourceKey<LootTable>, RewardTier> createTables() {
        Map<ResourceKey<LootTable>, RewardTier> tables = new LinkedHashMap<>();
        add(tables, RewardTier.ORDINARY,
                "mountain_tower/mountain_tower",
                "mountain_tower/ice_barrel",
                "mangrove_hut",
                "mangrove_hut/hidden_potion_storage",
                "mangrove_hut/potion_ingredient_storage",
                "pyromancer_tower/burnt_chest",
                "pyromancer_tower/fire_ale_cask",
                "pyromancer_tower/fire_ale_trove",
                "pyromancer_tower/old_cask",
                "pyromancer_tower/pot",
                "pyromancer_tower/pyromancer_basic_storage",
                "pyromancer_tower/pyromancer_supplies",
                "impaled_icebreaker/captain_quarters",
                "impaled_icebreaker/food_barrel",
                "battleground/burial_loot",
                "battleground/piglin_camp",
                "component_storage",
                "filler_storage_loot",
                "generic_magic_treasure");
        tables.put(table("irons_spellbooks", "spawners/ancient_battleground/ominous_projectiles"), RewardTier.ORDINARY);
        add(tables, RewardTier.DANGEROUS,
                "evoker_fort",
                "evoker_fort/guard_tower",
                "ice_spider_den/basement",
                "ice_spider_den/cask",
                "ice_spider_den/dungeon",
                "ice_spider_den/pot",
                "ice_spider_den/spawner_reward",
                "ice_spider_den/tower",
                "catacombs/armory_loot",
                "catacombs/coffin_loot",
                "catacombs/hidden_trough_treasure",
                "catacombs/pot",
                "catacombs/wall_loot",
                "citadel/rampart_chest",
                "citadel/rampart_supplies",
                "citadel/spawner_reward");
        tables.put(table("irons_spellbooks", "spawners/catacombs/ominous_zombie_spawner"), RewardTier.DANGEROUS);
        tables.put(table("irons_spellbooks", "spawners/catacombs/regular_zombie_spawner"), RewardTier.DANGEROUS);
        add(tables, RewardTier.LATEGAME,
                "catacombs/dead_king_vault",
                "citadel/citadel_vault");
        return Collections.unmodifiableMap(tables);
    }

    private static Map<ResourceLocation, RewardTier> createStructureTiers() {
        Map<ResourceLocation, RewardTier> structures = new LinkedHashMap<>();
        structure(structures, "mountain_tower", RewardTier.ORDINARY);
        structure(structures, "mangrove_hut", RewardTier.ORDINARY);
        structure(structures, "pyromancer_tower", RewardTier.ORDINARY);
        structure(structures, "impaled_icebreaker", RewardTier.ORDINARY);
        structure(structures, "ancient_battleground", RewardTier.ORDINARY);
        structure(structures, "evoker_fort", RewardTier.DANGEROUS);
        structure(structures, "ice_spider_den", RewardTier.DANGEROUS);
        structure(structures, "catacombs", RewardTier.DANGEROUS);
        structure(structures, "citadel", RewardTier.DANGEROUS);
        return Collections.unmodifiableMap(structures);
    }

    private static void add(Map<ResourceKey<LootTable>, RewardTier> tables, RewardTier tier, String... paths) {
        for (String path : paths) {
            tables.put(table("irons_spellbooks", "chests/" + path), tier);
        }
    }

    private static void structure(Map<ResourceLocation, RewardTier> structures, String path, RewardTier tier) {
        structures.put(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", path), tier);
    }

    private static ResourceKey<LootTable> table(String namespace, String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(namespace, path));
    }
}
