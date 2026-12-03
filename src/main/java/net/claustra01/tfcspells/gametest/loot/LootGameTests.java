package net.claustra01.tfcspells.gametest.loot;

import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.JsonOps;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.claustra01.tfcspells.loot.EquipmentKind;
import net.claustra01.tfcspells.loot.EquipmentRules;
import net.claustra01.tfcspells.data.loot.LootProvenance;
import net.claustra01.tfcspells.loot.RewardTier;
import net.claustra01.tfcspells.loot.StructureRewardCatalog;
import net.claustra01.tfcspells.loot.StructureRewardConverter;
import net.dries007.tfc.common.component.TFCComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("tfcspells")
@PrefixGameTestTemplate(false)
public final class LootGameTests {
    private static final String TEMPLATE = "empty";
    private static final Set<String> FINISHED_SHAPES = Set.of(
            "pickaxe", "propick", "axe", "saw", "hoe", "scythe", "sword", "javelin", "mace",
            "shovel", "helmet", "chestplate", "greaves", "boots", "shears", "shield", "horse_armor", "fishing_rod");
    private static final Set<Item> CONVERTIBLE_RESOURCES = Set.of(
            Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.AMETHYST_SHARD,
            Items.IRON_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT,
            Items.IRON_BLOCK, Items.GOLD_BLOCK, Items.COPPER_BLOCK,
            Items.IRON_NUGGET, Items.RAW_IRON, Items.GOLD_NUGGET, Items.CHAIN, Items.COAL,
            Items.CRYING_OBSIDIAN, Items.QUARTZ,
            Items.PORKCHOP, Items.COOKED_PORKCHOP, Items.BEEF, Items.COOKED_BEEF,
            Items.CHICKEN, Items.COOKED_CHICKEN, Items.MUTTON, Items.COOKED_MUTTON,
            Items.RABBIT, Items.COOKED_RABBIT, Items.COD, Items.COOKED_COD,
            Items.SALMON, Items.COOKED_SALMON, Items.APPLE, Items.MELON_SLICE,
            Items.CARROT, Items.POTATO, Items.BAKED_POTATO, Items.BEETROOT,
            Items.BREAD, Items.DRIED_KELP, Items.WHEAT, Items.TORCH, Items.FISHING_ROD,
            Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.PUMPKIN_SEEDS, Items.MELON_SEEDS);

    private LootGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void target_containers_and_routes(GameTestHelper helper) throws IOException {
        ResourceManager resources = helper.getLevel().getServer().getResourceManager();

        Set<ResourceKey<LootTable>> expected = expectedTargetTables();
        helper.assertTrue(StructureRewardCatalog.tables().keySet().equals(expected),
                "The catalog must contain exactly the target structure tables");
        Set<String> modifierIds = new HashSet<>();
        for (ResourceKey<LootTable> table : expected) {
            helper.assertTrue(resources.getResource(lootTableFile(table)).isPresent(),
                    table.location() + " must exist as a loaded loot table");
            ResourceLocation tableId = table.location();
            String path = tableId.getNamespace() + "/" + tableId.getPath();
            modifierIds.add("tfcspells:" + path);
            try (var reader = resources.openAsReader(id("tfcspells", "loot_modifiers/" + path + ".json"))) {
                JsonObject modifier = JsonParser.parseReader(reader).getAsJsonObject();
                JsonArray conditions = modifier.getAsJsonArray("conditions");
                helper.assertTrue(conditions.size() == 1, "A per-table GLM must have one table condition");
                JsonObject condition = conditions.get(0).getAsJsonObject();
                helper.assertTrue(condition.get("condition").getAsString().equals("neoforge:loot_table_id")
                                && condition.get("loot_table_id").getAsString().equals(tableId.toString()),
                        "The GLM must match exactly " + tableId);
                RewardTier tier = StructureRewardCatalog.tierFor(table);
                helper.assertTrue(modifier.has("profile")
                                && modifier.get("profile").getAsString().equals(tier.getSerializedName()),
                        "Incorrect GLM profile for " + tableId);
            }
        }
        try (var reader = resources.openAsReader(id("neoforge", "loot_modifiers/global_loot_modifiers.json"))) {
            JsonObject modifiers = JsonParser.parseReader(reader).getAsJsonObject();
            JsonArray entries = modifiers.getAsJsonArray("entries");
            Set<String> registered = new HashSet<>();
            entries.forEach(entry -> registered.add(entry.getAsString()));
            helper.assertTrue(!modifiers.get("replace").getAsBoolean()
                            && entries.size() == modifierIds.size() && registered.equals(modifierIds),
                    "The GLM list must contain exactly one definition per target table and preserve other mods' GLMs");
        }
        helper.assertTrue(!expected.contains(lootTable("minecraft", "chests/simple_dungeon")),
                "Vanilla structure loot must not be queried");
        helper.assertTrue(!expected.contains(lootTable("irons_spellbooks", "chests/bookshelf_loot")),
                "A bookshelf block drop must not be queried");
        helper.assertTrue(!expected.contains(lootTable("irons_spellbooks", "chests/magic_bookshelf_loot")),
                "A magic bookshelf block drop must not be queried");
        helper.assertTrue(!expected.contains(lootTable("irons_spellbooks", "chests/trial_chambers/additional_trial_chest_loot")),
                "Additional vanilla trial chamber loot must not be queried");

        for (ResourceKey<LootTable> table : expected) {
            for (long seed = 0; seed < 4; seed++) {
                ObjectArrayList<ItemStack> rolled = rollTable(helper, table, seed);
                for (ItemStack stack : rolled) {
                    helper.assertTrue(!CONVERTIBLE_RESOURCES.contains(stack.getItem()) || stack.is(Items.CHARCOAL),
                            table.location() + " left an unconverted " + stack.getItem());
                }
            }
        }

        ItemStack iron = new ItemStack(Items.IRON_INGOT, 2);
        ObjectArrayList<ItemStack> converted = convert(helper, iron, RewardTier.ORDINARY, mountainTower(), 3L);
        helper.assertTrue(converted.size() == 1, "One source stack must remain one stack when it fits");
        helper.assertTrue(itemId(converted.getFirst()).getPath().startsWith("metal/ingot/"),
                "An ordinary iron ingot reward must become a TFC metal ingot");
        ItemStack star = new ItemStack(Items.NETHER_STAR, 2);
        assertKept(helper, convert(helper, star, RewardTier.ORDINARY, mountainTower(), 4L), star,
                "A non-listed Iron's or special reward must be kept");
        ItemStack scroll = new ItemStack(Items.ENCHANTED_BOOK, 1);
        assertKept(helper, convert(helper, scroll, RewardTier.ORDINARY, mountainTower(), 5L), scroll,
                "An enchanted book reward must be kept");

        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        loot.add(new ItemStack(Items.IRON_INGOT, 2));
        LootContext targetContext = new LootContext.Builder(
                new LootParams.Builder(helper.getLevel()).create(LootContextParamSets.EMPTY))
                .withQueriedLootTableId(mountainTower().location())
                .create(java.util.Optional.empty());
        ObjectArrayList<ItemStack> modified = CommonHooks.modifyLoot(mountainTower().location(), loot, targetContext);
        helper.assertTrue(itemId(modified.getFirst()).getPath().startsWith("metal/ingot/"),
                "The registered global loot modifier must convert a target table result");

        helper.assertTrue(StructureRewardCatalog.tierFor(lootTable("minecraft", "chests/simple_dungeon")) == null,
                "Non-target tables must not receive a tier");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void structure_tiers_and_vaults(GameTestHelper helper) {
        assertStructureTier(helper, "mountain_tower", RewardTier.ORDINARY);
        assertStructureTier(helper, "mangrove_hut", RewardTier.ORDINARY);
        assertStructureTier(helper, "pyromancer_tower", RewardTier.ORDINARY);
        assertStructureTier(helper, "impaled_icebreaker", RewardTier.ORDINARY);
        assertStructureTier(helper, "ancient_battleground", RewardTier.ORDINARY);
        assertStructureTier(helper, "evoker_fort", RewardTier.DANGEROUS);
        assertStructureTier(helper, "ice_spider_den", RewardTier.DANGEROUS);
        assertStructureTier(helper, "catacombs", RewardTier.DANGEROUS);
        assertStructureTier(helper, "citadel", RewardTier.DANGEROUS);
        helper.assertTrue(StructureRewardCatalog.tierFor(boneVault()) == RewardTier.LATEGAME,
                "The Bone Vault table must be lategame");
        helper.assertTrue(StructureRewardCatalog.tierFor(citadelVault()) == RewardTier.LATEGAME,
                "The Citadel Vault table must be lategame");
        helper.assertTrue(StructureRewardCatalog.tierFor(catacombs()) == RewardTier.DANGEROUS,
                "Catacombs chests must remain dangerous outside the Bone Vault");
        helper.assertTrue(StructureRewardCatalog.tierFor(citadel()) == RewardTier.DANGEROUS,
                "Citadel chests must remain dangerous outside the Citadel Vault");

        long ordinary = List.of("mountain_tower", "mangrove_hut", "pyromancer_tower", "impaled_icebreaker",
                "ancient_battleground").stream().filter(path -> StructureRewardCatalog
                .tierForStructure(id("irons_spellbooks", path)) == RewardTier.ORDINARY).count();
        long dangerous = List.of("evoker_fort", "ice_spider_den", "catacombs", "citadel").stream()
                .filter(path -> StructureRewardCatalog.tierForStructure(id("irons_spellbooks", path)) == RewardTier.DANGEROUS)
                .count();
        helper.assertTrue(ordinary == 5L && dangerous == 4L,
                "Five ordinary and four dangerous structures must be assigned");

        Set<ResourceLocation> ordinaryMetals = collectMetals(helper, mountainTower(), RewardTier.ORDINARY, 600);
        Set<ResourceLocation> dangerousMetals = collectMetals(helper, evokerFort(), RewardTier.DANGEROUS, 600);
        Set<ResourceLocation> lategameMetals = collectMetals(helper, boneVault(), RewardTier.LATEGAME, 600);
        helper.assertTrue(ordinaryMetals.equals(metalIds("copper", "bronze", "bismuth_bronze", "black_bronze", "wrought_iron")),
                "Ordinary ingots must use the five ordinary metals");
        helper.assertTrue(dangerousMetals.equals(metalIds("wrought_iron", "steel")),
                "Dangerous ingots must use wrought iron or steel");
        helper.assertTrue(lategameMetals.equals(metalIds("steel", "black_steel")),
                "Lategame ingots must use steel or black steel");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void original_rolls_and_counts(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        JsonObject counts = readLootTable(server, testTable("counts"));
        helper.assertTrue(counts != null && counts.has("pools"), "The generated source table must exist");
        JsonArray pools = counts.getAsJsonArray("pools");
        helper.assertTrue(pools.size() == 2, "The source table must keep both pools");
        JsonObject firstPool = pools.get(0).getAsJsonObject();
        helper.assertTrue(firstPool.get("bonus_rolls").getAsInt() == 0, "bonus_rolls must be preserved");
        JsonObject firstEntry = firstPool.getAsJsonArray("entries").get(0).getAsJsonObject();
        helper.assertTrue(firstEntry.getAsJsonArray("functions").get(0).getAsJsonObject().get("function").getAsString()
                .equals("minecraft:set_count"), "set_count must remain in the original table");
        helper.assertTrue(hasEntryType(pools.get(1).getAsJsonObject(), "minecraft:empty"),
                "An empty entry must remain in the original table");

        ObjectArrayList<ItemStack> rolled = rollRaw(helper, testTable("counts"), RandomSource.create(7L));
        helper.assertTrue(!rolled.isEmpty(), "The source table must produce rewards");
        ObjectArrayList<ItemStack> rolledConverted = CommonHooks.modifyLoot(
                mountainTower().location(), rolled, lootContext(helper, mountainTower(), RandomSource.create(7L)));
        helper.assertTrue(totalCount(rolledConverted) == totalCount(rolled),
                "The GLM must preserve the rolled total");
        helper.assertTrue(rolledConverted.stream().noneMatch(stack -> stack.is(Items.IRON_INGOT) || stack.is(Items.GOLD_INGOT)),
                "The GLM must convert rolled iron and gold rewards");

        ItemStack iron = new ItemStack(Items.IRON_INGOT, 10);
        ObjectArrayList<ItemStack> converted = convert(helper, iron, RewardTier.ORDINARY, mountainTower(), 11L);
        helper.assertTrue(totalCount(converted) == 10, "The ordinary iron stack must keep all ten items");
        helper.assertTrue(distinctIds(converted).size() == 1, "One source stack must not be rolled per item");
        helper.assertTrue(iron.getCount() == 10, "The source stack must not be mutated");

        ItemStack large = new ItemStack(Items.IRON_INGOT, 130);
        ObjectArrayList<ItemStack> split = convert(helper, large, RewardTier.ORDINARY, mountainTower(), 12L);
        helper.assertTrue(totalCount(split) == 130, "Splitting must preserve the total count");
        int splitMax = split.getFirst().getMaxStackSize();
        int expectedParts = (130 + splitMax - 1) / splitMax;
        helper.assertTrue(split.size() == expectedParts,
                "Only a count above the maximum stack size may split: parts=" + split.size() + " max=" + splitMax);
        helper.assertTrue(split.stream().allMatch(stack -> stack.getCount() <= splitMax),
                "Split stacks must not exceed the replacement maximum stack size");
        helper.assertTrue(distinctIds(split).size() == 1, "Split stacks must all use the same replacement");

        ItemStack gold = new ItemStack(Items.GOLD_INGOT, 5);
        ObjectArrayList<ItemStack> lategame = convert(helper, gold, RewardTier.LATEGAME, boneVault(), 13L);
        helper.assertTrue(totalCount(lategame) == 5 && distinctIds(lategame).size() == 1,
                "A lategame gold stack must become five of one metal, not a mix");
        helper.assertTrue(Set.of("steel", "black_steel").contains(metalOf(lategame.getFirst())),
                "Lategame gold must convert to steel or black steel");

        ItemStack blocks = new ItemStack(Items.IRON_BLOCK, 2);
        ObjectArrayList<ItemStack> doubleIngots = convert(helper, blocks, RewardTier.LATEGAME, citadelVault(), 14L);
        helper.assertTrue(totalCount(doubleIngots) == 2, "One metal block must become one double ingot");
        helper.assertTrue(itemId(doubleIngots.getFirst()).getPath().startsWith("metal/double_ingot/"),
                "Metal blocks must become double ingots, not nine ingots");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void gems_and_metal_candidates(GameTestHelper helper) {
        for (Item gem : List.of(Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.AMETHYST_SHARD)) {
            Map<ResourceLocation, Integer> outputs = sample(helper, new ItemStack(gem), RewardTier.ORDINARY, mountainTower(), 1800);
            helper.assertTrue(outputs.size() == 9, gem + " must reach all nine TFC gems");
            helper.assertTrue(outputs.keySet().stream()
                    .allMatch(id -> id.getNamespace().equals("tfc") && id.getPath().startsWith("gem/")),
                    "A gem must only produce TFC gems");
            helper.assertTrue(outputs.values().stream().allMatch(count -> count >= 120 && count <= 280),
                    gem + " must select the nine gems evenly");
        }

        Map<ResourceLocation, Integer> ordinary = sample(helper, new ItemStack(Items.IRON_INGOT), RewardTier.ORDINARY, mountainTower(), 900);
        Map<ResourceLocation, Integer> dangerous = sample(helper, new ItemStack(Items.IRON_INGOT), RewardTier.DANGEROUS, evokerFort(), 900);
        Map<ResourceLocation, Integer> lategame = sample(helper, new ItemStack(Items.GOLD_INGOT), RewardTier.LATEGAME, boneVault(), 900);
        helper.assertTrue(ordinary.keySet().equals(metalIds("copper", "bronze", "bismuth_bronze", "black_bronze", "wrought_iron")),
                "Ordinary ingot candidates changed");
        helper.assertTrue(dangerous.keySet().equals(metalIds("wrought_iron", "steel")),
                "Dangerous ingot candidates changed");
        helper.assertTrue(lategame.keySet().equals(metalIds("steel", "black_steel")),
                "Lategame ingot candidates changed");
        helper.assertTrue(ordinary.values().stream().allMatch(count -> count >= 100 && count <= 260),
                "Ordinary ingot metals must be equally likely");

        for (RewardTier tier : RewardTier.values()) {
            ObjectArrayList<ItemStack> result = convert(helper, new ItemStack(Items.GOLD_BLOCK, 1), tier, mountainTower(), 21L);
            helper.assertTrue(result.size() == 1 && result.getFirst().getCount() == 1,
                    "One metal block must stay one double ingot");
            helper.assertTrue(itemId(result.getFirst()).getPath().startsWith("metal/double_ingot/"),
                    "Metal blocks must produce double ingots");
        }

        for (int seed = 0; seed < 200; seed++) {
            ObjectArrayList<ItemStack> result = convert(helper, new ItemStack(Items.GOLD_INGOT, 5), RewardTier.LATEGAME, boneVault(), seed);
            helper.assertTrue(totalCount(result) == 5 && distinctIds(result).size() == 1,
                    "A lategame stack must be a single metal choice");
            helper.assertTrue(Set.of("steel", "black_steel").contains(metalOf(result.getFirst())),
                    "Lategame gold must not use red steel, blue steel, or another form");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void ores_coal_materials(GameTestHelper helper) {
        Map<ResourceLocation, Integer> ironNuggets = sample(helper, new ItemStack(Items.IRON_NUGGET), RewardTier.ORDINARY, mountainTower(), 900);
        helper.assertTrue(ironNuggets.keySet().equals(Set.of(tfc("ore/small_hematite"), tfc("ore/small_magnetite"),
                tfc("ore/small_limonite"))), "Iron nuggets must use the three small iron ores");
        Set<ResourceLocation> richIronOres = Set.of(tfc("ore/rich_hematite"), tfc("ore/rich_magnetite"),
                tfc("ore/rich_limonite"));
        for (RewardTier tier : RewardTier.values()) {
            Map<ResourceLocation, Integer> counts = new LinkedHashMap<>();
            RandomSource random = RandomSource.create(0xA02F1E40L);
            for (int i = 0; i < 900; i++) {
                var result = convert(helper, new ItemStack(Items.RAW_IRON, 4), tier, evokerFort(), random);
                helper.assertTrue(result.size() == 1 && result.getFirst().getCount() == 4,
                        "Raw iron must select one ore per source stack and keep its count");
                counts.merge(itemId(result.getFirst()), 1, Integer::sum);
            }
            helper.assertTrue(counts.keySet().equals(richIronOres),
                    "Raw iron must use the three rich iron ores in " + tier);
            helper.assertTrue(counts.values().stream().allMatch(count -> count >= 240 && count <= 360),
                    "Raw iron candidates must be equally likely in " + tier);
        }
        assertSingle(helper, new ItemStack(Items.GOLD_NUGGET, 2), RewardTier.ORDINARY, mountainTower(), 31L,
                "ore/small_native_gold", 2);
        assertSingle(helper, new ItemStack(Items.CHAIN, 2), RewardTier.ORDINARY, mountainTower(), 32L,
                "metal/chain/wrought_iron", 2);

        Map<ResourceLocation, Integer> coal = sample(helper, new ItemStack(Items.COAL), RewardTier.ORDINARY, mountainTower(), 800);
        helper.assertTrue(coal.keySet().equals(Set.of(id("minecraft", "charcoal"), tfc("ore/bituminous_coal"),
                tfc("ore/lignite"), tfc("ore/graphite"))),
                "Coal must use charcoal, bituminous coal, lignite, and graphite ore");
        helper.assertTrue(coal.values().stream().allMatch(count -> count >= 140 && count <= 260),
                "Coal candidates must be equally likely");

        boolean keptCharcoal = false;
        RandomSource charcoalRandom = RandomSource.create(0xC4A2C04L);
        for (int sample = 0; sample < 400; sample++) {
            ItemStack charcoal = new ItemStack(Items.CHARCOAL, 3);
            ObjectArrayList<ItemStack> result = convert(helper, charcoal, RewardTier.ORDINARY, mountainTower(), charcoalRandom);
            helper.assertTrue(totalCount(result) == 3, "Charcoal count must be preserved");
            if (result.getFirst().getItem() == Items.CHARCOAL) {
                keptCharcoal = true;
                assertKept(helper, result, charcoal, "Charcoal must keep the source stack when charcoal is selected");
            } else {
                helper.assertTrue(result.getFirst().getItem() != Items.COAL, "Charcoal must not become vanilla coal");
            }
        }
        helper.assertTrue(keptCharcoal, "The charcoal candidate must be reachable");

        for (Item input : List.of(Items.CRYING_OBSIDIAN, Items.QUARTZ)) {
            Map<ResourceLocation, Integer> materials = sample(helper, new ItemStack(input), RewardTier.DANGEROUS, evokerFort(), 1400);
            helper.assertTrue(materials.size() == 7, input + " must reach all seven materials");
            helper.assertTrue(materials.values().stream().allMatch(count -> count >= 120 && count <= 290),
                    input + " materials must be equally likely");
            helper.assertTrue(materials.keySet().stream().noneMatch(id -> id.getPath().contains("graphite")),
                    "Graphite powder and coal forms must not be mixed into other materials");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void foods_and_seeds(GameTestHelper helper) {
        Map<Item, String> foods = new LinkedHashMap<>();
        foods.put(Items.PORKCHOP, "food/pork");
        foods.put(Items.COOKED_PORKCHOP, "food/cooked_pork");
        foods.put(Items.BEEF, "food/beef");
        foods.put(Items.COOKED_BEEF, "food/cooked_beef");
        foods.put(Items.CHICKEN, "food/chicken");
        foods.put(Items.COOKED_CHICKEN, "food/cooked_chicken");
        foods.put(Items.MUTTON, "food/mutton");
        foods.put(Items.COOKED_MUTTON, "food/cooked_mutton");
        foods.put(Items.RABBIT, "food/rabbit");
        foods.put(Items.COOKED_RABBIT, "food/cooked_rabbit");
        foods.put(Items.COD, "food/cod");
        foods.put(Items.COOKED_COD, "food/cooked_cod");
        foods.put(Items.SALMON, "food/salmon");
        foods.put(Items.COOKED_SALMON, "food/cooked_salmon");
        foods.put(Items.APPLE, "food/red_apple");
        foods.put(Items.MELON_SLICE, "food/melon_slice");
        foods.put(Items.CARROT, "food/carrot");
        foods.put(Items.POTATO, "food/potato");
        foods.put(Items.BAKED_POTATO, "food/baked_potato");
        foods.put(Items.BEETROOT, "food/beet");
        foods.put(Items.BREAD, "food/wheat_bread");
        foods.put(Items.WHEAT, "food/wheat");
        foods.put(Items.DRIED_KELP, "food/dried_kelp");
        helper.assertTrue(foods.size() == 23, "All twenty-three foods must be covered");

        for (Entry<Item, String> entry : foods.entrySet()) {
            ItemStack input = new ItemStack((ItemLike) entry.getKey(), 3);
            ItemStack expected = new ItemStack(tfcItem(entry.getValue()), 3);
            for (RewardTier tier : List.of(RewardTier.ORDINARY, RewardTier.LATEGAME)) {
                ObjectArrayList<ItemStack> result = convert(helper, input, tier, mountainTower(), 40L);
                helper.assertTrue(result.size() == 1 && result.getFirst().getCount() == 3,
                        entry.getKey() + " count must be preserved");
                helper.assertTrue(itemId(result.getFirst()).equals(tfc(entry.getValue())),
                        entry.getKey() + " must convert to " + entry.getValue() + " but was " + itemId(result.getFirst()));
                helper.assertTrue(Objects.equals(result.getFirst().get(DataComponents.FOOD), expected.get(DataComponents.FOOD)),
                        entry.getKey() + " must use the replacement food components");
                helper.assertTrue(Objects.equals(result.getFirst().get(TFCComponents.FOOD.get()),
                                expected.get(TFCComponents.FOOD.get())),
                        entry.getKey() + " must use the replacement TFC food components");
                helper.assertTrue(!result.getFirst().has(DataComponents.CUSTOM_NAME),
                        "Food must not copy source custom components");
            }
        }

        Map<Item, String> seeds = Map.of(
                Items.WHEAT_SEEDS, "seeds/wheat",
                Items.BEETROOT_SEEDS, "seeds/beet",
                Items.PUMPKIN_SEEDS, "seeds/pumpkin",
                Items.MELON_SEEDS, "seeds/melon");
        for (Entry<Item, String> entry : seeds.entrySet()) {
            ObjectArrayList<ItemStack> result = convert(helper, new ItemStack((ItemLike) entry.getKey(), 2),
                    RewardTier.DANGEROUS, evokerFort(), 41L);
            helper.assertTrue(itemId(result.getFirst()).equals(tfc(entry.getValue())) && result.getFirst().getCount() == 2,
                    entry.getKey() + " must become " + entry.getValue() + " with the same count");
        }

        for (Item kept : List.of(Items.GOLDEN_CARROT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.NETHER_WART)) {
            ItemStack input = new ItemStack(kept, 2);
            assertKept(helper, convert(helper, input, RewardTier.ORDINARY, mountainTower(), 42L), input, kept + " must be kept");
        }

        for (RewardTier tier : RewardTier.values()) {
            assertSingle(helper, new ItemStack(Items.TORCH, 5), tier, evokerFort(), 42L, "torch", 5);
        }

        ItemStack named = new ItemStack(Items.APPLE, 1);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Loot Apple"));
        ObjectArrayList<ItemStack> namedResult = convert(helper, named, RewardTier.ORDINARY, mountainTower(), 43L);
        helper.assertTrue(!namedResult.getFirst().has(DataComponents.CUSTOM_NAME),
                "Food must not copy a source custom name");
        ItemStack protectedFood = new ItemStack(Items.PORKCHOP, 1);
        protectedFood.set(DataComponents.CUSTOM_DATA, CustomData.of(specialData()));
        assertKept(helper, convert(helper, protectedFood, RewardTier.ORDINARY, mountainTower(), 44L), protectedFood,
                "A food with unsupported data must be kept");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void equipment_kinds_and_processing(GameTestHelper helper) {
        Map<Item, EquipmentKind> inputs = new LinkedHashMap<>();
        for (String material : List.of("wooden", "stone", "golden", "iron", "diamond", "netherite")) {
            inputs.put(item(material + "_pickaxe"), EquipmentRules.kind(item(material + "_pickaxe")));
            inputs.put(item(material + "_sword"), EquipmentRules.kind(item(material + "_sword")));
        }
        inputs.put(item("iron_axe"), EquipmentRules.kind(item("iron_axe")));
        inputs.put(item("stone_hoe"), EquipmentRules.kind(item("stone_hoe")));
        inputs.put(item("golden_shovel"), EquipmentRules.kind(item("golden_shovel")));
        for (String material : List.of("leather", "chainmail", "golden", "iron", "diamond", "netherite")) {
            inputs.put(item(material + "_helmet"), EquipmentRules.kind(item(material + "_helmet")));
            inputs.put(item(material + "_leggings"), EquipmentRules.kind(item(material + "_leggings")));
        }
        inputs.put(item("iron_chestplate"), EquipmentRules.kind(item("iron_chestplate")));
        inputs.put(item("netherite_boots"), EquipmentRules.kind(item("netherite_boots")));
        inputs.put(Items.SHEARS, EquipmentRules.kind(Items.SHEARS));
        inputs.put(Items.SHIELD, EquipmentRules.kind(Items.SHIELD));
        inputs.put(Items.IRON_HORSE_ARMOR, EquipmentRules.kind(Items.IRON_HORSE_ARMOR));
        inputs.put(Items.GOLDEN_HORSE_ARMOR, EquipmentRules.kind(Items.GOLDEN_HORSE_ARMOR));
        inputs.put(Items.DIAMOND_HORSE_ARMOR, EquipmentRules.kind(Items.DIAMOND_HORSE_ARMOR));
        inputs.put(Items.FISHING_ROD, EquipmentRules.kind(Items.FISHING_ROD));

        for (Entry<Item, EquipmentKind> entry : inputs.entrySet()) {
            helper.assertTrue(entry.getValue() != null, entry.getKey() + " must be classified as equipment");
            for (RewardTier tier : RewardTier.values()) {
                Map<String, Integer> shapes = new LinkedHashMap<>();
                Set<String> metals = new HashSet<>();
                int unfinished = 0;
                RandomSource random = RandomSource.create(Objects.hash(entry.getKey(), tier));
                for (int sample = 0; sample < 300; sample++) {
                    ObjectArrayList<ItemStack> result = convert(helper, new ItemStack((ItemLike) entry.getKey()), tier,
                            entry.getKey() == Items.SHEARS ? mountainTower() : evokerFort(), random);
                    helper.assertTrue(result.size() == 1, entry.getKey() + " must stay one stack");
                    String shape = shapeOf(result.getFirst());
                    helper.assertTrue(shape != null, "Equipment must convert to a TFC metal item");
                    shapes.merge(shape, 1, Integer::sum);
                    metals.add(metalOf(result.getFirst()));
                    if (!FINISHED_SHAPES.contains(shape)) {
                        unfinished++;
                    }
                }
                helper.assertTrue(metals.equals(new LinkedHashSet<>(tier.equipmentMetals())),
                        entry.getKey() + " used an unexpected equipment metal");
                helper.assertTrue(!metals.contains("black_steel") || tier == RewardTier.LATEGAME,
                        "Black steel equipment must not be produced by " + tier);
                if (!entry.getValue().hasUnfinishedShapes()) {
                    helper.assertTrue(unfinished == 0, entry.getKey() + " must only use finished shapes");
                } else {
                    helper.assertTrue(unfinished >= 140 && unfinished <= 260,
                            entry.getKey() + " unfinished ratio was " + unfinished + " of 300");
                    for (String shape : entry.getValue().unfinishedShapes()) {
                        helper.assertTrue(shapes.containsKey(shape), entry.getKey() + " never selected unfinished shape " + shape);
                    }
                }
                for (String shape : entry.getValue().finishedShapes()) {
                    helper.assertTrue(shapes.containsKey(shape), entry.getKey() + " never selected finished shape " + shape);
                }
            }
        }

        Map<String, Integer> pickaxeShapes = new LinkedHashMap<>();
        RandomSource pickaxeRandom = RandomSource.create(0x51EEDL);
        for (int sample = 0; sample < 1200; sample++) {
            ObjectArrayList<ItemStack> result = convert(helper, new ItemStack(Items.IRON_PICKAXE), RewardTier.ORDINARY,
                    mountainTower(), pickaxeRandom);
            pickaxeShapes.merge(shapeOf(result.getFirst()), 1, Integer::sum);
        }
        helper.assertTrue(pickaxeShapes.get("pickaxe_head") >= 300 && pickaxeShapes.get("pickaxe_head") <= 500,
                "pickaxe_head must be one third of pickaxes");
        helper.assertTrue(pickaxeShapes.get("propick_head") >= 300 && pickaxeShapes.get("propick_head") <= 500,
                "propick_head must be one third of pickaxes");
        helper.assertTrue(pickaxeShapes.get("pickaxe") >= 120 && pickaxeShapes.get("pickaxe") <= 280,
                "pickaxe must be one sixth of pickaxes");
        helper.assertTrue(pickaxeShapes.get("propick") >= 120 && pickaxeShapes.get("propick") <= 280,
                "propick must be one sixth of pickaxes");

        RandomSource leggingsRandom = RandomSource.create(0x1E661E5L);
        String leggingsShape = null;
        for (int sample = 0; sample < 100 && leggingsShape == null; sample++) {
            ObjectArrayList<ItemStack> leggings = convert(helper, new ItemStack(Items.IRON_LEGGINGS),
                    RewardTier.ORDINARY, mountainTower(), leggingsRandom);
            if (!FINISHED_SHAPES.contains(shapeOf(leggings.getFirst()))) {
                leggingsShape = shapeOf(leggings.getFirst());
            }
        }
        helper.assertTrue("unfinished_greaves".equals(leggingsShape),
                "Leggings unfinished shape must be unfinished_greaves");

        for (Item kept : List.of(Items.BOW, Items.CROSSBOW)) {
            ItemStack input = new ItemStack(kept);
            assertKept(helper, convert(helper, input, RewardTier.ORDINARY, mountainTower(), 50L), input, kept + " must be kept");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void special_and_unknown_kept(GameTestHelper helper) {
        for (Item item : List.of(
                Items.TURTLE_HELMET,
                Items.LEATHER_HORSE_ARMOR,
                Items.BOW,
                Items.CROSSBOW,
                Items.RAW_GOLD,
                Items.BONE_MEAL,
                Items.NETHERITE_INGOT,
                Items.NETHERITE_SCRAP,
                Items.ANCIENT_DEBRIS)) {
            ItemStack input = new ItemStack(item, 2);
            assertKept(helper, convert(helper, input, RewardTier.ORDINARY, mountainTower(), 60L), input,
                    item + " must be kept unchanged");
        }

        Item knife = itemOrNull("tfc:metal/knife/copper");
        if (knife != null) {
            ItemStack input = new ItemStack(knife, 1);
            assertKept(helper, convert(helper, input, RewardTier.ORDINARY, mountainTower(), 61L), input,
                    "TFC knives must not be used as an input classification");
        }

        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals("irons_spellbooks")
                    && (id.getPath().contains("helmet") || id.getPath().contains("chestplate"))) {
                ItemStack input = new ItemStack(item, 1);
                assertKept(helper, convert(helper, input, RewardTier.DANGEROUS, evokerFort(), 62L), input,
                        "Iron's equipment must not be converted by name similarity");
                break;
            }
        }

        Set<ResourceLocation> allOutputs = new HashSet<>();
        for (Item input : List.of(Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_HOE)) {
            for (int seed = 0; seed < 100; seed++) {
                allOutputs.addAll(distinctIds(convert(helper, new ItemStack(input), RewardTier.ORDINARY, mountainTower(), seed)));
            }
        }
        helper.assertTrue(allOutputs.stream().noneMatch(id -> id.getPath().contains("/knife/")),
                "No equipment input may produce a knife");
        helper.assertTrue(allOutputs.stream().noneMatch(id -> id.getPath().contains("/rod/") || id.getPath().contains("/sheet/")),
                "No equipment input may produce guessed rods or sheets");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void component_protection_and_defaults(GameTestHelper helper) {
        ItemStack damaged = new ItemStack(Items.IRON_SWORD);
        damaged.set(DataComponents.DAMAGE, 100);
        RandomSource damagedRandom = RandomSource.create(0xDA11A6EL);
        for (int sample = 0; sample < 300; sample++) {
            ObjectArrayList<ItemStack> result = convert(helper, damaged, RewardTier.ORDINARY, mountainTower(), damagedRandom);
            helper.assertTrue((Integer) result.getFirst().getOrDefault(DataComponents.DAMAGE, 0) == 0,
                    "Damage must not be copied to the replacement");
            helper.assertTrue(result.getFirst().getMaxDamage() == new ItemStack(result.getFirst().getItem()).getMaxDamage(),
                    "Tool performance must use replacement defaults");
        }

        ItemStack named = new ItemStack(Items.IRON_SWORD);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Relic"));
        named.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("Kept only when complete")), List.of()));
        boolean sawFinished = false;
        boolean sawUnfinished = false;
        RandomSource namedRandom = RandomSource.create(0x4E4DEDL);
        for (int sample = 0; sample < 300; sample++) {
            ObjectArrayList<ItemStack> result = convert(helper, named, RewardTier.ORDINARY, mountainTower(), namedRandom);
            ItemStack output = result.getFirst();
            if (FINISHED_SHAPES.contains(shapeOf(output))) {
                sawFinished = true;
                helper.assertTrue(Component.literal("Relic").equals(output.get(DataComponents.CUSTOM_NAME)),
                        "A completed item must keep a meaningful custom name");
                helper.assertTrue(output.get(DataComponents.LORE) != null,
                        "A completed item must keep meaningful lore");
            } else {
                sawUnfinished = true;
                helper.assertTrue(output.get(DataComponents.CUSTOM_NAME) == null,
                        "An unfinished item must not keep a custom name: shape=" + shapeOf(output) + " item=" + itemId(output));
                ItemLore lore = output.get(DataComponents.LORE);
                helper.assertTrue(lore == null || lore.lines().isEmpty(),
                        "An unfinished item must not keep lore: shape=" + shapeOf(output) + " item=" + itemId(output)
                                + " lore=" + lore);
            }
        }
        helper.assertTrue(sawFinished && sawUnfinished, "Both processing branches must be observed");

        ItemStack special = new ItemStack(Items.IRON_SWORD);
        special.set(DataComponents.DAMAGE, 50);
        special.set(DataComponents.CUSTOM_DATA, CustomData.of(specialData()));
        assertKept(helper, convert(helper, special, RewardTier.ORDINARY, mountainTower(), 70L), special,
                "An unsupported special component must keep the whole source stack");
        ItemStack specialIngot = new ItemStack(Items.IRON_INGOT, 2);
        specialIngot.set(DataComponents.CUSTOM_DATA, CustomData.of(specialData()));
        assertKept(helper, convert(helper, specialIngot, RewardTier.ORDINARY, mountainTower(), 71L), specialIngot,
                "Unsupported data must be protected before resource conversion");
        ItemStack unbreakable = new ItemStack(Items.IRON_SWORD);
        unbreakable.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
        assertKept(helper, convert(helper, unbreakable, RewardTier.ORDINARY, mountainTower(), 72L), unbreakable,
                "An unbreakable source stack must be kept as an unsupported component");
        assertImbuedSwordRewards(helper);
        helper.succeed();
    }

    private static void assertImbuedSwordRewards(GameTestHelper helper) {
        var table = lootTable("irons_spellbooks", "chests/battleground/burial_loot");
        Map<Item, String> metals = Map.of(
                Items.IRON_SWORD, "wrought_iron", Items.DIAMOND_SWORD, "steel", Items.NETHERITE_SWORD, "black_steel");
        var level = helper.getLevel();
        var player = FakePlayerFactory.get(level, new GameProfile(java.util.UUID.randomUUID(), "SpellLootTest"));
        Set<Item> checked = new HashSet<>();
        RandomSource random = RandomSource.create(0x57E4B1L);
        for (int sample = 0; sample < 128 && checked.size() < metals.size(); sample++) {
            for (ItemStack source : rollRaw(helper, table, random)) {
                String metal = metals.get(source.getItem());
                var spells = ISpellContainer.get(source);
                if (metal == null || spells == null || spells.isEmpty() || !checked.add(source.getItem())) {
                    continue;
                }
                var context = lootContext(helper, table, random);
                var result = CommonHooks.modifyLoot(table.location(), new ObjectArrayList<>(List.of(source)), context);
                helper.assertTrue(result.size() == 1 && result.getFirst().getCount() == source.getCount(),
                        "An imbued sword must keep its count");
                var output = result.getFirst();
                helper.assertTrue(itemId(output).equals(tfc("metal/sword/" + metal)),
                        "The imbued sword must use the fixed finished replacement for its vanilla item");
                var saved = ItemStack.parse(level.registryAccess(), output.save(level.registryAccess())).orElseThrow();
                helper.assertTrue(spells.equals(ISpellContainer.get(saved)),
                        "The complete spell container must survive conversion and serialization");
                player.setItemSlot(EquipmentSlot.MAINHAND, saved);
                var selection = new SpellSelectionManager(player);
                helper.assertTrue(spells.getSpellAtIndex(0).equals(selection.getSpellForSlot(SpellSelectionManager.MAINHAND, 0)),
                        "Iron's must recognize the original spell as a cast option from the TFC sword");

                ItemStack protectedSword = source.copy();
                protectedSword.set(DataComponents.CUSTOM_DATA, CustomData.of(specialData()));
                assertKept(helper, CommonHooks.modifyLoot(table.location(),
                        new ObjectArrayList<>(List.of(protectedSword)), lootContext(helper, table, random)),
                        protectedSword, "Additional unsupported data must still protect the sword");
            }
        }
        helper.assertTrue(checked.equals(metals.keySet()), "Burial loot must exercise all three imbued swords");
    }

    @GameTest(template = TEMPLATE)
    public static void enchant_provenance(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        ResourceLocation sword = ResourceLocation.withDefaultNamespace("iron_sword");
        ResourceKey<LootTable> knownTable = testTable("enchanted_sword");
        JsonObject known = LootProvenance.enchantments(readLootTable(server, knownTable)).get(sword);
        helper.assertTrue(known != null, "A single enchant entry must provide a known source");
        helper.assertTrue(known.get("function").getAsString().equals("minecraft:enchant_with_levels"),
                "The known source must retain its enchant condition");
        helper.assertTrue(!LootProvenance.enchantments(readLootTable(server, testTable("ambiguous_sword")))
                        .containsKey(sword),
                "Two source conditions for the same item must be ambiguous");
        var function = LootItemFunctions.ROOT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, server.registryAccess()), known)
                .getOrThrow();

        ItemStack enchanted = enchantedSword(helper);
        ItemEnchantments original = enchanted.get(DataComponents.ENCHANTMENTS);
        boolean sawFinished = false;
        boolean sawUnfinished = false;
        boolean rerolled = false;
        RandomSource seeds = RandomSource.create(0xE11C4A17L);
        for (int sample = 0; sample < 600; sample++) {
            long seed = seeds.nextLong();
            LootContext context = lootContext(helper, knownTable, RandomSource.create(seed));
            ObjectArrayList<ItemStack> result = StructureRewardConverter.convert(
                    new ObjectArrayList<>(List.of(enchanted)), RewardTier.ORDINARY, context, Map.of(sword, function));
            ItemStack output = result.getFirst();
            if (FINISHED_SHAPES.contains(shapeOf(output))) {
                sawFinished = true;
                LootContext expectedContext = lootContext(helper, knownTable, RandomSource.create(seed));
                ItemStack fresh = StructureRewardConverter.convert(
                        new ObjectArrayList<>(List.of(new ItemStack(Items.IRON_SWORD))),
                        RewardTier.ORDINARY, expectedContext, Map.of()).getFirst();
                var expected = function.apply(fresh, expectedContext);
                helper.assertTrue(ItemStack.isSameItemSameComponents(output, expected),
                        "A completed item must use exactly the original function on its replacement");
                rerolled |= StructureRewardConverter.hasEnchantments(output)
                        && !Objects.equals(output.get(DataComponents.ENCHANTMENTS), original);
            } else {
                sawUnfinished = true;
                ItemEnchantments unfinished = output.get(DataComponents.ENCHANTMENTS);
                ItemEnchantments stored = output.get(DataComponents.STORED_ENCHANTMENTS);
                helper.assertTrue((unfinished == null || unfinished.isEmpty()) && (stored == null || stored.isEmpty()),
                        "Unfinished equipment must not receive enchantments");
            }
        }
        helper.assertTrue(sawFinished && sawUnfinished, "Both equipment branches must be observed");
        helper.assertTrue(rerolled, "Enchantments must be rerolled instead of copied");
        assertKept(helper, convert(helper, enchanted, RewardTier.ORDINARY, testTable("ambiguous_sword"), 80L), enchanted,
                "Ambiguous enchant provenance must keep the whole source stack");
        ItemStack enchantedIngot = new ItemStack(Items.IRON_INGOT, 2);
        enchantedIngot.set(DataComponents.ENCHANTMENTS, original);
        assertKept(helper, convert(helper, enchantedIngot, RewardTier.ORDINARY, testTable("enchanted_sword"), 81L),
                enchantedIngot, "Unknown enchanted non-equipment must be kept");
        ResourceKey<LootTable> wall = lootTable("irons_spellbooks", "chests/catacombs/wall_loot");
        ItemStack helmet = new ItemStack(Items.CHAINMAIL_HELMET);
        helmet.set(DataComponents.ENCHANTMENTS, original);
        var fromModifier = CommonHooks.modifyLoot(wall.location(), new ObjectArrayList<>(List.of(helmet)),
                lootContext(helper, wall, RandomSource.create(82L)));
        helper.assertTrue(itemId(fromModifier.getFirst()).getNamespace().equals("tfc"),
                "The shipped GLM must load the generated function for Iron's enchanted chainmail helmet");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void shared_table_and_raw_origin(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        String shared = nestedTable(readLootTable(server, testTable("ordinary_parent")));
        String vaultShared = nestedTable(readLootTable(server, testTable("vault_parent")));
        helper.assertTrue("tfcspells:test/shared_pool".equals(shared) && shared.equals(vaultShared),
                "Both parents must reference the same shared table");
        helper.assertTrue(StructureRewardCatalog.tierFor(testTable("shared_pool")) == null,
                "The test-only raw pool must not be registered as a conversion origin");
        for (String path : List.of("chests/component_storage", "chests/filler_storage_loot", "chests/generic_magic_treasure",
                "spawners/ancient_battleground/ominous_projectiles")) {
            ResourceLocation table = id("irons_spellbooks", path);
            var context = new LootContext.Builder(
                    new LootParams.Builder(helper.getLevel()).create(LootContextParamSets.EMPTY))
                    .withQueriedLootTableId(table)
                    .withOptionalRandomSource(RandomSource.create(0x5A4E5L))
                    .create(java.util.Optional.empty());
            Set<ResourceLocation> metals = new HashSet<>();
            for (int sample = 0; sample < 128; sample++) {
                var output = CommonHooks.modifyLoot(table, new ObjectArrayList<>(List.of(new ItemStack(Items.IRON_INGOT))),
                        context);
                metals.add(itemId(output.getFirst()));
            }
            helper.assertTrue(metals.equals(metalIds("copper", "bronze", "bismuth_bronze", "black_bronze", "wrought_iron")),
                    table + " must use the ordinary profile even with no loot origin");
        }
        helper.assertTrue(StructureRewardCatalog.tierForStructure(id("irons_spellbooks", "ancient_battleground"))
                == RewardTier.ORDINARY, "Ancient Battleground must resolve to ordinary");
        helper.assertTrue(StructureRewardCatalog.tierForStructure(id("irons_spellbooks", "citadel"))
                == RewardTier.DANGEROUS, "Citadel must resolve to dangerous");

        Set<ResourceLocation> ordinary = sharedMetals(helper, mountainTower());
        Set<ResourceLocation> lategame = sharedMetals(helper, boneVault());
        helper.assertTrue(ordinary.equals(metalIds("copper", "bronze", "bismuth_bronze", "black_bronze", "wrought_iron")),
                "The ordinary parent must drive the shared metal candidates");
        helper.assertTrue(lategame.equals(metalIds("steel", "black_steel")),
                "The lategame parent must drive the shared metal candidates");
        helper.assertTrue(!ordinary.equals(lategame),
                "The same shared result must use the tier of its parent route");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void additional_loot_and_no_double_conversion(GameTestHelper helper) {
        ObjectArrayList<ItemStack> firstInput = new ObjectArrayList<>();
        firstInput.add(new ItemStack(Items.IRON_INGOT, 3));
        ObjectArrayList<ItemStack> first = CommonHooks.modifyLoot(mountainTower().location(), firstInput,
                lootContext(helper, mountainTower(), RandomSource.create(90L)));
        ObjectArrayList<ItemStack> second = CommonHooks.modifyLoot(mountainTower().location(), first,
                lootContext(helper, mountainTower(), RandomSource.create(90L)));
        helper.assertTrue(totalCount(second) == 3, "A second GLM pass must not change the total count");
        helper.assertTrue(distinctIds(first).equals(distinctIds(second)),
                "Already converted TFC rewards must not roll another candidate");
        ItemStack tfcGem = new ItemStack(tfcItem("gem/ruby"), 2);
        assertKept(helper, convert(helper, tfcGem, RewardTier.LATEGAME, boneVault(), 91L), tfcGem,
                "Already converted TFC rewards must be kept");

        ObjectArrayList<ItemStack> convertedCharcoal = null;
        RandomSource charcoalRandom = RandomSource.create(0xC0A1L);
        for (int sample = 0; sample < 100 && convertedCharcoal == null; sample++) {
            ObjectArrayList<ItemStack> result = convert(helper, new ItemStack(Items.COAL), RewardTier.ORDINARY,
                    mountainTower(), charcoalRandom);
            if (result.getFirst().is(Items.CHARCOAL)) {
                convertedCharcoal = result;
            }
        }
        helper.assertTrue(convertedCharcoal != null, "The coal conversion must be able to select charcoal");
        ObjectArrayList<ItemStack> charcoalSecondPass = CommonHooks.modifyLoot(mountainTower().location(),
                convertedCharcoal, lootContext(helper, mountainTower(), RandomSource.create(0xC0A1L)));
        assertKept(helper, charcoalSecondPass, convertedCharcoal.getFirst(),
                "A charcoal produced from coal must not be converted again");

        ObjectArrayList<ItemStack> mixed = new ObjectArrayList<>();
        mixed.add(new ItemStack(Items.DIAMOND, 2));
        mixed.add(new ItemStack(tfcItem("metal/ingot/steel"), 2));
        mixed.add(new ItemStack(Items.NETHER_STAR, 2));
        ObjectArrayList<ItemStack> convertedMixed = CommonHooks.modifyLoot(boneVault().location(), mixed,
                lootContext(helper, boneVault(), RandomSource.create(92L)));
        ObjectArrayList<ItemStack> convertedTwice = CommonHooks.modifyLoot(boneVault().location(), convertedMixed,
                lootContext(helper, boneVault(), RandomSource.create(92L)));
        helper.assertTrue(convertedMixed.size() == 3 && convertedTwice.size() == 3,
                "Additional loot and converted rewards must not be duplicated");
        helper.assertTrue(totalCount(convertedTwice) == 6, "The mixed total must be preserved");
        helper.assertTrue(distinctIds(convertedTwice).contains(tfc("metal/ingot/steel")),
                "A converted TFC stack must remain unchanged on the second pass");
        helper.assertTrue(convertedTwice.stream().anyMatch(stack -> stack.is(Items.NETHER_STAR)),
                "Non-target additional loot must be preserved");
        helper.assertTrue(convertedTwice.stream().noneMatch(stack -> stack.is(Items.DIAMOND)),
                "Additional target loot must be converted by the GLM");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void non_target_structures_and_drops(GameTestHelper helper) {
        for (ResourceKey<LootTable> table : List.of(
                lootTable("minecraft", "chests/simple_dungeon"),
                lootTable("minecraft", "chests/stronghold_library"),
                lootTable("minecraft", "entities/zombie"),
                lootTable("minecraft", "blocks/bookshelf"),
                lootTable("irons_spellbooks", "chests/some_external_structure"),
                lootTable("irons_spellbooks", "chests/bookshelf_loot"),
                lootTable("irons_spellbooks", "chests/magic_bookshelf_loot"),
                lootTable("irons_spellbooks", "chests/wheat"),
                lootTable("irons_spellbooks", "chests/trial_chambers/additional_trial_chest_loot"),
                lootTable("irons_spellbooks", "chests/additional_generic_loot"),
                lootTable("irons_spellbooks", "chests/priest_house"))) {
            helper.assertTrue(StructureRewardCatalog.tierFor(table) == null, table.location() + " must not be a conversion target");
        }
        helper.assertTrue(StructureRewardCatalog.tierFor(mountainTower()) == RewardTier.ORDINARY,
                "The ordinary structure reward must remain a target");

        boolean sawUnconvertedIron = false;
        for (ResourceKey<LootTable> table : List.of(
                lootTable("minecraft", "chests/simple_dungeon"),
                lootTable("minecraft", "chests/stronghold_library"),
                lootTable("minecraft", "entities/zombie"),
                lootTable("minecraft", "blocks/bookshelf"),
                lootTable("irons_spellbooks", "chests/bookshelf_loot"),
                lootTable("irons_spellbooks", "chests/magic_bookshelf_loot"),
                lootTable("irons_spellbooks", "chests/wheat"),
                lootTable("irons_spellbooks", "chests/trial_chambers/additional_trial_chest_loot"),
                lootTable("irons_spellbooks", "chests/additional_generic_loot"),
                lootTable("irons_spellbooks", "chests/priest_house"))) {
            for (long seed = 0; seed < 4; seed++) {
                ObjectArrayList<ItemStack> rolled = rollTable(helper, table, seed);
                helper.assertTrue(rolled.stream().noneMatch(stack -> itemId(stack).getNamespace().equals("tfc")),
                        table.location() + " must not be converted");
                sawUnconvertedIron |= rolled.stream().anyMatch(stack -> stack.is(Items.IRON_INGOT));
            }
        }
        helper.assertTrue(sawUnconvertedIron, "A non-target route must roll a convertible item as a control");

        BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.getLevel().setBlock(pos, Blocks.CHEST.defaultBlockState(), 3);
        Container chest = (Container) helper.getLevel().getBlockEntity(pos);
        ItemStack fixed = new ItemStack(Items.IRON_INGOT, 2);
        chest.setItem(0, fixed);
        chest.setChanged();

        BlockPos targetPos = helper.absolutePos(new BlockPos(5, 1, 3));
        helper.getLevel().setBlock(targetPos, Blocks.CHEST.defaultBlockState(), 3);
        RandomizableContainer targetChest = (RandomizableContainer) helper.getLevel().getBlockEntity(targetPos);
        ItemStack fixedTarget = new ItemStack(Items.IRON_INGOT, 2);
        targetChest.setItem(0, fixedTarget);
        targetChest.setLootTable(armoryLoot(), 7L);
        targetChest.unpackLootTable(null);
        helper.assertTrue(targetChest.getItem(0).is(Items.IRON_INGOT) && targetChest.getItem(0).getCount() == 2,
                "A fixed item in a target container must not be treated as a loot table result");
        boolean generated = false;
        for (int slot = 1; slot < targetChest.getContainerSize(); slot++) {
            ItemStack stack = targetChest.getItem(slot);
            if (!stack.isEmpty()) {
                generated = true;
                helper.assertTrue(!CONVERTIBLE_RESOURCES.contains(stack.getItem()) || stack.is(Items.CHARCOAL),
                        "A target container table result must be converted: " + stack.getItem());
                helper.assertTrue(EquipmentRules.kind(stack.getItem()) == null,
                        "A target container equipment result must be converted: " + stack.getItem());
            }
        }
        helper.assertTrue(generated, "The target container must generate loot from its table");

        helper.runAfterDelay(2L, () -> {
            Container reloaded = (Container) helper.getLevel().getBlockEntity(pos);
            helper.assertTrue(reloaded.getItem(0).getItem() == Items.IRON_INGOT && reloaded.getItem(0).getCount() == 2,
                    "A fixed container item must not be treated as a loot table result");
            helper.succeed();
        });
    }

    private static ObjectArrayList<ItemStack> convert(
            GameTestHelper helper, ItemStack stack, RewardTier tier, ResourceKey<LootTable> table, long seed) {
        return convert(helper, stack, tier, table, RandomSource.create(seed));
    }

    private static ObjectArrayList<ItemStack> convert(
            GameTestHelper helper, ItemStack stack, RewardTier tier, ResourceKey<LootTable> table, RandomSource random) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        loot.add(stack);
        return StructureRewardConverter.convert(loot, tier, lootContext(helper, table, random), Map.of());
    }

    private static LootParams lootParams(GameTestHelper helper) {
        return new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(new BlockPos(2, 2, 2))))
                .create(LootContextParamSets.CHEST);
    }

    private static LootTable lootTable(GameTestHelper helper, ResourceKey<LootTable> table) {
        return helper.getLevel().getServer().reloadableRegistries().lookup()
                .lookupOrThrow(Registries.LOOT_TABLE).getOrThrow(table).value();
    }

    private static ObjectArrayList<ItemStack> rollTable(GameTestHelper helper, ResourceKey<LootTable> table, long seed) {
        return lootTable(helper, table).getRandomItems(lootParams(helper), RandomSource.create(seed));
    }

    private static ObjectArrayList<ItemStack> rollRaw(
            GameTestHelper helper, ResourceKey<LootTable> table, RandomSource random) {
        LootContext context = new LootContext.Builder(lootParams(helper))
                .withOptionalRandomSource(random)
                .create(java.util.Optional.empty());
        ObjectArrayList<ItemStack> items = new ObjectArrayList<>();
        lootTable(helper, table).getRandomItemsRaw(context, items::add);
        return items;
    }

    private static LootContext lootContext(
            GameTestHelper helper, ResourceKey<LootTable> table, RandomSource random) {
        return new LootContext.Builder(lootParams(helper))
                .withOptionalRandomSource(random)
                .withQueriedLootTableId(table.location())
                .create(java.util.Optional.empty());
    }

    private static Map<ResourceLocation, Integer> sample(
            GameTestHelper helper, ItemStack stack, RewardTier tier, ResourceKey<LootTable> table, int samples) {
        Map<ResourceLocation, Integer> counts = new LinkedHashMap<>();
        RandomSource random = RandomSource.create(0x5A3D1E5L);
        for (int sample = 0; sample < samples; sample++) {
            ObjectArrayList<ItemStack> result = convert(helper, stack.copy(), tier, table, random);
            counts.merge(itemId(result.getFirst()), 1, Integer::sum);
        }
        return counts;
    }

    private static Set<ResourceLocation> collectMetals(
            GameTestHelper helper, ResourceKey<LootTable> table, RewardTier tier, int samples) {
        Set<ResourceLocation> metals = new HashSet<>();
        RandomSource random = RandomSource.create(0x3E7A15L);
        for (int sample = 0; sample < samples; sample++) {
            ObjectArrayList<ItemStack> result = convert(helper, new ItemStack(Items.IRON_INGOT), tier, table, random);
            metals.add(itemId(result.getFirst()));
        }
        return metals;
    }

    private static Set<ResourceLocation> sharedMetals(GameTestHelper helper, ResourceKey<LootTable> parent) {
        Set<ResourceLocation> metals = new HashSet<>();
        for (int seed = 0; seed < 600; seed++) {
            RandomSource random = RandomSource.create(seed * 31L + 7L);
            ObjectArrayList<ItemStack> raw = rollRaw(helper, testTable("shared_pool"), random);
            ObjectArrayList<ItemStack> converted = CommonHooks.modifyLoot(
                    parent.location(), raw, lootContext(helper, parent, random));
            for (ItemStack stack : converted) {
                helper.assertTrue(!stack.is(Items.IRON_INGOT),
                        "A shared iron result must be converted through the parent route");
                if (itemId(stack).getPath().startsWith("metal/ingot/")) {
                    metals.add(itemId(stack));
                }
            }
        }
        return metals;
    }

    private static void assertStructureTier(GameTestHelper helper, String path, RewardTier tier) {
        helper.assertTrue(StructureRewardCatalog.tierForStructure(id("irons_spellbooks", path)) == tier,
                path + " must use tier " + tier);
    }

    private static void assertSingle(
            GameTestHelper helper,
            ItemStack input,
            RewardTier tier,
            ResourceKey<LootTable> table,
            long seed,
            String expectedPath,
            int expectedCount) {
        ObjectArrayList<ItemStack> result = convert(helper, input, tier, table, seed);
        helper.assertTrue(result.size() == 1, "A fixed conversion must stay one stack");
        helper.assertTrue(itemId(result.getFirst()).equals(tfc(expectedPath)),
                "Expected " + expectedPath + " but was " + itemId(result.getFirst()));
        helper.assertTrue(result.getFirst().getCount() == expectedCount, "The input count must be preserved");
    }

    private static void assertKept(GameTestHelper helper, ObjectArrayList<ItemStack> result, ItemStack original, String message) {
        helper.assertTrue(result.size() == 1 && sameStack(result.getFirst(), original), message);
    }

    private static boolean sameStack(ItemStack first, ItemStack second) {
        return first.getItem() == second.getItem()
                && first.getCount() == second.getCount()
                && first.getComponentsPatch().equals(second.getComponentsPatch());
    }

    private static int totalCount(List<ItemStack> stacks) {
        return stacks.stream().mapToInt(ItemStack::getCount).sum();
    }

    private static Set<ResourceLocation> distinctIds(List<ItemStack> stacks) {
        Set<ResourceLocation> ids = new HashSet<>();
        for (ItemStack stack : stacks) {
            ids.add(itemId(stack));
        }
        return ids;
    }

    private static String shapeOf(ItemStack stack) {
        ResourceLocation id = itemId(stack);
        String[] parts = id.getPath().split("/");
        return id.getNamespace().equals("tfc") && parts.length == 3 && parts[0].equals("metal") ? parts[1] : null;
    }

    private static String metalOf(ItemStack stack) {
        ResourceLocation id = itemId(stack);
        String[] parts = id.getPath().split("/");
        return id.getNamespace().equals("tfc") && parts.length == 3 && parts[0].equals("metal") ? parts[2] : "";
    }

    private static ItemStack enchantedSword(GameTestHelper helper) {
        ItemStack stack = new ItemStack(Items.IRON_SWORD);
        Registry<Enchantment> registry = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> sharpness = registry.getHolderOrThrow(Enchantments.SHARPNESS);
        Mutable enchantments = new Mutable(ItemEnchantments.EMPTY);
        enchantments.set(sharpness, 2);
        stack.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        return stack;
    }

    private static boolean hasEntryType(JsonObject pool, String type) {
        for (JsonElement element : pool.getAsJsonArray("entries")) {
            if (element.getAsJsonObject().get("type").getAsString().equals(type)) {
                return true;
            }
        }
        return false;
    }

    private static String nestedTable(JsonObject parent) {
        return parent.getAsJsonArray("pools").get(0).getAsJsonObject()
                .getAsJsonArray("entries").get(0).getAsJsonObject().get("value").getAsString();
    }

    private static CompoundTag specialData() {
        CompoundTag tag = new CompoundTag();
        tag.putString("tfcspells_test_data", "unsupported");
        return tag;
    }

    private static Set<ResourceLocation> metalIds(String... metals) {
        Set<ResourceLocation> ids = new HashSet<>();
        for (String metal : metals) {
            ids.add(tfc("metal/ingot/" + metal));
        }
        return ids;
    }

    private static Set<ResourceKey<LootTable>> expectedTargetTables() {
        Set<ResourceKey<LootTable>> tables = new LinkedHashSet<>();
        addTables(tables, "chests/mountain_tower/mountain_tower", "chests/mountain_tower/ice_barrel",
                "chests/mangrove_hut", "chests/mangrove_hut/hidden_potion_storage",
                "chests/mangrove_hut/potion_ingredient_storage",
                "chests/pyromancer_tower/burnt_chest", "chests/pyromancer_tower/fire_ale_cask",
                "chests/pyromancer_tower/fire_ale_trove", "chests/pyromancer_tower/old_cask",
                "chests/pyromancer_tower/pot", "chests/pyromancer_tower/pyromancer_basic_storage",
                "chests/pyromancer_tower/pyromancer_supplies",
                "chests/impaled_icebreaker/captain_quarters", "chests/impaled_icebreaker/food_barrel",
                "chests/battleground/burial_loot", "chests/battleground/piglin_camp",
                "chests/evoker_fort", "chests/evoker_fort/guard_tower",
                "chests/ice_spider_den/basement", "chests/ice_spider_den/cask",
                "chests/ice_spider_den/dungeon", "chests/ice_spider_den/pot",
                "chests/ice_spider_den/spawner_reward", "chests/ice_spider_den/tower",
                "chests/catacombs/armory_loot", "chests/catacombs/coffin_loot",
                "chests/catacombs/hidden_trough_treasure", "chests/catacombs/pot",
                "chests/catacombs/wall_loot",
                "chests/citadel/rampart_chest", "chests/citadel/rampart_supplies",
                "chests/citadel/spawner_reward",
                "spawners/catacombs/ominous_zombie_spawner", "spawners/catacombs/regular_zombie_spawner",
                "chests/catacombs/dead_king_vault", "chests/citadel/citadel_vault",
                "chests/component_storage", "chests/filler_storage_loot", "chests/generic_magic_treasure",
                "spawners/ancient_battleground/ominous_projectiles");
        return tables;
    }

    private static void addTables(Set<ResourceKey<LootTable>> tables, String... paths) {
        for (String path : paths) {
            tables.add(lootTable("irons_spellbooks", path));
        }
    }

    private static ResourceKey<LootTable> mountainTower() {
        return lootTable("irons_spellbooks", "chests/mountain_tower/mountain_tower");
    }

    private static ResourceKey<LootTable> evokerFort() {
        return lootTable("irons_spellbooks", "chests/evoker_fort");
    }

    private static ResourceKey<LootTable> catacombs() {
        return lootTable("irons_spellbooks", "chests/catacombs/coffin_loot");
    }

    private static ResourceKey<LootTable> armoryLoot() {
        return lootTable("irons_spellbooks", "chests/catacombs/armory_loot");
    }

    private static ResourceKey<LootTable> citadel() {
        return lootTable("irons_spellbooks", "chests/citadel/rampart_chest");
    }

    private static ResourceKey<LootTable> boneVault() {
        return lootTable("irons_spellbooks", "chests/catacombs/dead_king_vault");
    }

    private static ResourceKey<LootTable> citadelVault() {
        return lootTable("irons_spellbooks", "chests/citadel/citadel_vault");
    }

    private static ResourceKey<LootTable> testTable(String path) {
        return lootTable("tfcspells", "test/" + path);
    }

    private static JsonObject readLootTable(MinecraftServer server, ResourceKey<LootTable> table) {
        try (var reader = server.getResourceManager().openAsReader(lootTableFile(table))) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read loot table " + table.location(), exception);
        }
    }

    private static ResourceLocation lootTableFile(ResourceKey<LootTable> table) {
        return ResourceLocation.fromNamespaceAndPath(
                table.location().getNamespace(), "loot_table/" + table.location().getPath() + ".json");
    }

    private static ResourceKey<LootTable> lootTable(String namespace, String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, id(namespace, path));
    }

    private static ResourceLocation itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static ResourceLocation tfc(String path) {
        return id("tfc", path);
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(path)).orElseThrow();
    }

    private static Item itemOrNull(String id) {
        return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).orElse(null);
    }

    private static Item tfcItem(String path) {
        return BuiltInRegistries.ITEM.getOptional(tfc(path)).orElseThrow();
    }
}
