package net.claustra01.tfcspells.gametest.display;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.claustra01.tfcspells.conversion.display.DisplayEquipmentConverter;
import net.claustra01.tfcspells.loot.RewardTier;
import net.claustra01.tfcspells.loot.StructureRewardCatalog;
import net.claustra01.tfcspells.loot.StructureRewardConverter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("tfcspells")
@PrefixGameTestTemplate(false)
public final class DisplayEquipmentGameTests {
    private static final String TEMPLATE = "empty";
    private static final Set<String> FINISHED_SHAPES = Set.of(
            "pickaxe", "propick", "axe", "saw", "hoe", "scythe", "sword", "javelin", "mace",
            "shovel", "helmet", "chestplate", "greaves", "boots", "shears", "shield", "horse_armor");
    private static final Map<Item, List<String>> FINISHED_CANDIDATES = Map.of(
            Items.IRON_PICKAXE, List.of("pickaxe", "propick"),
            Items.IRON_AXE, List.of("axe", "saw"),
            Items.IRON_HOE, List.of("hoe", "scythe"),
            Items.IRON_SWORD, List.of("sword", "javelin", "mace"));

    private DisplayEquipmentGameTests() {
    }

    @GameTest(template = TEMPLATE)
    public static void display_finished_only(GameTestHelper helper) {
        RandomSource random = RandomSource.create(0x5EED5EEDL);
        for (Map.Entry<Item, List<String>> entry : FINISHED_CANDIDATES.entrySet()) {
            Map<String, Integer> shapes = new LinkedHashMap<>();
            int samples = 1200;
            for (int sample = 0; sample < samples; sample++) {
                ItemStack result = DisplayEquipmentConverter.convert(
                        new ItemStack(entry.getKey()), RewardTier.DANGEROUS, random);
                String shape = shapeOf(result);
                helper.assertTrue(FINISHED_SHAPES.contains(shape),
                        entry.getKey() + " produced a non-finished shape " + shape);
                shapes.merge(shape, 1, Integer::sum);
            }
            helper.assertTrue(shapes.keySet().equals(new HashSet<>(entry.getValue())),
                    entry.getKey() + " must use exactly its finished candidates, got " + shapes.keySet());
            int expected = samples / entry.getValue().size();
            for (String shape : entry.getValue()) {
                int count = shapes.getOrDefault(shape, 0);
                helper.assertTrue(count >= expected / 2 && count <= expected * 3 / 2,
                        entry.getKey() + " selected " + shape + " " + count + " times, not evenly");
            }
        }

        Map<Item, String> armor = new LinkedHashMap<>();
        armor.put(Items.IRON_HELMET, "helmet");
        armor.put(Items.IRON_CHESTPLATE, "chestplate");
        armor.put(Items.IRON_LEGGINGS, "greaves");
        armor.put(Items.IRON_BOOTS, "boots");
        for (Map.Entry<Item, String> entry : armor.entrySet()) {
            for (int sample = 0; sample < 200; sample++) {
                String shape = shapeOf(DisplayEquipmentConverter.convert(
                        new ItemStack(entry.getKey()), RewardTier.DANGEROUS, random));
                helper.assertTrue(entry.getValue().equals(shape),
                        entry.getKey() + " must convert to " + entry.getValue() + " but was " + shape);
            }
        }

        DisplayScene.Placement placement = DisplayScene.place(
                helper, "catacombs", 11L, () -> buildFullScene(helper, DisplayScene.origin(helper)));
        assertStandardPlacement(helper, placement, RewardTier.DANGEROUS);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void display_structure_metals(GameTestHelper helper) {
        helper.assertTrue(StructureRewardCatalog.tierForStructure(structure("ancient_battleground"))
                        == RewardTier.ORDINARY, "Ancient Battleground display equipment must be ordinary");
        helper.assertTrue(StructureRewardCatalog.tierForStructure(structure("catacombs"))
                        == RewardTier.DANGEROUS, "Catacombs display equipment must be dangerous");
        helper.assertTrue(StructureRewardCatalog.tierForStructure(structure("citadel"))
                        == RewardTier.DANGEROUS, "Citadel display equipment must be dangerous");

        RandomSource random = RandomSource.create(0x3E7A15L);
        Set<String> ordinary = new HashSet<>();
        for (int sample = 0; sample < 800; sample++) {
            ordinary.add(metalOf(DisplayEquipmentConverter.convert(
                    new ItemStack(Items.IRON_SWORD), RewardTier.ORDINARY, random)));
        }
        helper.assertTrue(ordinary.equals(Set.of("copper", "bronze", "bismuth_bronze", "black_bronze")),
                "Ancient Battleground must use the four ordinary equipment metals, got " + ordinary);

        Set<String> dangerous = new HashSet<>();
        for (int sample = 0; sample < 200; sample++) {
            dangerous.add(metalOf(DisplayEquipmentConverter.convert(
                    new ItemStack(Items.IRON_SWORD), RewardTier.DANGEROUS, random)));
        }
        helper.assertTrue(dangerous.equals(Set.of("wrought_iron")),
                "Catacombs and Citadel display equipment must use wrought iron only, got " + dangerous);

        Block boneVaultBlock = ironVault(helper, "bone_vault");
        DisplayScene.Placement nearVault = DisplayScene.place(helper, "catacombs", 12L, () -> {
            BlockPos origin = DisplayScene.origin(helper);
            buildFullScene(helper, origin);
            helper.getLevel().setBlock(origin.offset(10, 1, 10),
                    boneVaultBlock.defaultBlockState(), Block.UPDATE_ALL);
        });
        assertStandardPlacement(helper, nearVault, RewardTier.DANGEROUS);
        for (String metal : placementMetals(nearVault)) {
            helper.assertTrue(metal.equals("wrought_iron"),
                    "A Bone Vault near a Catacombs display must not switch it to steel: " + metal);
        }

        DisplayScene.Placement battleground = DisplayScene.place(
                helper, helper.absolutePos(new BlockPos(1, 1, 16)), "ancient_battleground", 13L,
                () -> buildFullScene(helper, helper.absolutePos(new BlockPos(1, 1, 16))));
        assertStandardPlacement(helper, battleground, RewardTier.ORDINARY);

        Block cinderousVaultBlock = ironVault(helper, "cinderous_vault");
        DisplayScene.Placement citadel = DisplayScene.place(
                helper, helper.absolutePos(new BlockPos(16, 1, 1)), "citadel", 15L, () -> {
                    BlockPos origin = helper.absolutePos(new BlockPos(16, 1, 1));
                    buildFullScene(helper, origin);
                    helper.getLevel().setBlock(origin.offset(10, 1, 10),
                            cinderousVaultBlock.defaultBlockState(), Block.UPDATE_ALL);
                });
        assertStandardPlacement(helper, citadel, RewardTier.DANGEROUS);

        ResourceKey<LootTable> boneVault = lootTable("chests/catacombs/dead_king_vault");
        helper.assertTrue(StructureRewardCatalog.tierFor(boneVault) == RewardTier.LATEGAME,
                "The Bone Vault must keep its lategame tier");
        boolean sawFinished = false;
        boolean sawUnfinished = false;
        Set<String> vaultMetals = new HashSet<>();
        for (int sample = 0; sample < 600; sample++) {
            ObjectArrayList<ItemStack> result = convertLoot(helper,
                    new ItemStack(Items.IRON_SWORD), RewardTier.LATEGAME, boneVault, random);
            String shape = shapeOf(result.getFirst());
            helper.assertTrue(shape != null, "A Vault sword must convert to TFC equipment");
            sawFinished |= FINISHED_SHAPES.contains(shape);
            sawUnfinished |= !FINISHED_SHAPES.contains(shape);
            vaultMetals.add(metalOf(result.getFirst()));
        }
        helper.assertTrue(sawFinished && sawUnfinished,
                "Vault equipment must keep the ordinary unfinished and finished branches");
        helper.assertTrue(vaultMetals.equals(Set.of("steel")),
                "Vault equipment must use steel only, got " + vaultMetals);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void display_special_data_protection(GameTestHelper helper) {
        RewardTier tier = RewardTier.DANGEROUS;
        RandomSource random = RandomSource.create(0x9EC1A1L);

        Item ironsEquipment = ironsEquipment();
        helper.assertTrue(ironsEquipment != null, "Iron's equipment must be present for the protection test");
        ItemStack irons = new ItemStack(ironsEquipment);
        assertKept(helper, DisplayEquipmentConverter.convert(irons, tier, random), irons,
                "Iron's equipment must be kept as a whole stack");

        ItemStack special = new ItemStack(Items.IRON_SWORD);
        special.set(DataComponents.CUSTOM_DATA, CustomData.of(specialTag()));
        assertKept(helper, DisplayEquipmentConverter.convert(special, tier, random), special,
                "An unsupported component must keep the whole stack");

        ItemStack enchanted = enchanted(helper, new ItemStack(Items.IRON_SWORD));
        assertKept(helper, DisplayEquipmentConverter.convert(enchanted, tier, random), enchanted,
                "Display equipment with unknown enchant provenance must be kept");

        ItemStack normal = new ItemStack(Items.IRON_SWORD);
        ItemStack converted = DisplayEquipmentConverter.convert(normal, tier, random);
        helper.assertTrue(converted.getItem() != Items.IRON_SWORD,
                "A plain display sword must be converted");
        assertTfcEquipment(helper, converted, tier, List.of("sword", "javelin", "mace"), "plain sword");

        DisplayScene.Placement placement = DisplayScene.place(helper, "catacombs", 14L,
                () -> buildProtectedScene(helper, DisplayScene.origin(helper), ironsEquipment));
        helper.assertTrue(placement.frame() != null && placement.stand() != null,
                "The protected scene must place both display entities");
        helper.assertTrue(placement.frame().getItem().is(ironsEquipment),
                "Iron's equipment in a frame must remain unchanged");
        ItemStack chest = placement.stand().getItemBySlot(EquipmentSlot.CHEST);
        helper.assertTrue(chest.is(Items.IRON_CHESTPLATE) && chest.has(DataComponents.CUSTOM_DATA),
                "An unsupported component on a display stand must be kept");
        ItemStack legs = placement.stand().getItemBySlot(EquipmentSlot.LEGS);
        helper.assertTrue(legs.is(Items.IRON_LEGGINGS) && StructureRewardConverter.hasEnchantments(legs),
                "Unknown enchant provenance on a display stand must be kept");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.HEAD),
                RewardTier.DANGEROUS, List.of("helmet"), "normal display helmet");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.FEET),
                RewardTier.DANGEROUS, List.of("boots"), "normal display boots");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void display_initial_placement_and_reload(GameTestHelper helper) {
        Level level = helper.getLevel();
        BlockPos firstOrigin = DisplayScene.origin(helper);
        DisplayScene.Placement first = DisplayScene.placeThroughStructureStart(
                helper, firstOrigin, "catacombs", 21L, () -> buildFullScene(helper, firstOrigin));
        assertStandardPlacement(helper, first, RewardTier.DANGEROUS);

        ItemFrame convertedFrame = first.frame();
        ArmorStand convertedStand = first.stand();
        ItemStack frameItem = convertedFrame.getItem().copy();
        ItemStack standItem = convertedStand.getItemBySlot(EquipmentSlot.HEAD).copy();
        CompoundTag frameTag = new CompoundTag();
        convertedFrame.save(frameTag);
        CompoundTag standTag = new CompoundTag();
        convertedStand.save(standTag);

        BlockPos playerPos = firstOrigin.offset(8, 2, 8);
        level.setBlock(playerPos.south(), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        ItemFrame playerFrame = new ItemFrame(level, playerPos, Direction.NORTH);
        playerFrame.setItem(new ItemStack(Items.IRON_SWORD), false);
        level.addFreshEntity(playerFrame);

        ArmorStand playerStand = new ArmorStand(
                level, firstOrigin.getX() + 9.5, firstOrigin.getY() + 1.0, firstOrigin.getZ() + 8.5);
        playerStand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        level.addFreshEntity(playerStand);

        Zombie zombie = new Zombie(level);
        zombie.moveTo(firstOrigin.offset(10, 1, 8).getCenter());
        level.addFreshEntity(zombie);
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        zombie.setPersistenceRequired();

        BlockPos secondOrigin = helper.absolutePos(new BlockPos(1, 1, 16));
        DisplayScene.place(helper, secondOrigin, "catacombs", 22L,
                () -> buildFullScene(helper, secondOrigin));

        helper.assertTrue(ItemStack.matches(convertedFrame.getItem(), frameItem),
                "A later structure must not reroll an already generated display frame");
        helper.assertTrue(ItemStack.matches(convertedStand.getItemBySlot(EquipmentSlot.HEAD), standItem),
                "A later structure must not reroll an already generated display stand");
        helper.assertTrue(playerFrame.getItem().is(Items.IRON_SWORD),
                "A player-placed display item must not be converted");
        helper.assertTrue(playerStand.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET),
                "A player-placed display stand must not be converted");
        helper.assertTrue(zombie.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.IRON_SWORD),
                "Enemy equipment must not be converted");

        Entity reloadedFrame = EntityType.create(frameTag, level).orElseThrow();
        helper.assertTrue(reloadedFrame instanceof ItemFrame frame && ItemStack.matches(frame.getItem(), frameItem),
                "A stored display frame must load with the same equipment");
        Entity reloadedStand = EntityType.create(standTag, level).orElseThrow();
        helper.assertTrue(reloadedStand instanceof ArmorStand stand
                        && ItemStack.matches(stand.getItemBySlot(EquipmentSlot.HEAD), standItem),
                "A stored display stand must load with the same equipment");
        helper.succeed();
    }

    private static void buildFullScene(GameTestHelper helper, BlockPos origin) {
        Level level = helper.getLevel();
        for (int x = 0; x < DisplayScene.SIZE.getX(); x++) {
            for (int z = 0; z < DisplayScene.SIZE.getZ(); z++) {
                level.setBlock(origin.offset(x, 0, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
        for (int y = 1; y <= 2; y++) {
            for (int z = 2; z <= 4; z++) {
                level.setBlock(origin.offset(4, y, z), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        ItemFrame frame = new ItemFrame(level, origin.offset(3, 1, 2), Direction.WEST);
        frame.setItem(new ItemStack(Items.IRON_SWORD), false);
        frame.setRotation(2);
        level.addFreshEntity(frame);

        ArmorStand stand = new ArmorStand(level, origin.getX() + 6.5, origin.getY() + 1.0, origin.getZ() + 6.5);
        stand.setYRot(35.0F);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        stand.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        level.addFreshEntity(stand);
    }

    private static void buildProtectedScene(GameTestHelper helper, BlockPos origin, Item ironsEquipment) {
        Level level = helper.getLevel();
        level.setBlock(origin.offset(4, 1, 2), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);

        ItemFrame frame = new ItemFrame(level, origin.offset(3, 1, 2), Direction.WEST);
        frame.setItem(new ItemStack(ironsEquipment), false);
        level.addFreshEntity(frame);

        ArmorStand stand = new ArmorStand(level, origin.getX() + 6.5, origin.getY() + 1.0, origin.getZ() + 6.5);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));

        ItemStack special = new ItemStack(Items.IRON_CHESTPLATE);
        special.set(DataComponents.CUSTOM_DATA, CustomData.of(specialTag()));
        stand.setItemSlot(EquipmentSlot.CHEST, special);
        stand.setItemSlot(EquipmentSlot.LEGS, enchanted(helper, new ItemStack(Items.IRON_LEGGINGS)));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        level.addFreshEntity(stand);
    }

    private static void assertStandardPlacement(
            GameTestHelper helper, DisplayScene.Placement placement, RewardTier tier) {
        helper.assertTrue(placement.frame() != null, "The display scene must place an item frame");
        helper.assertTrue(placement.stand() != null, "The display scene must place an armor stand");
        assertPosition(helper, placement.framePosition(), placement.frame().position(), "frame position");
        helper.assertTrue(placement.frame().getDirection() == placement.frameDirection(),
                "The display frame direction must be retained");
        assertTfcEquipment(helper, placement.frame().getItem(), tier,
                List.of("sword", "javelin", "mace"), "display frame");
        assertPosition(helper, placement.standPosition(), placement.stand().position(), "stand position");
        helper.assertTrue(Math.abs(placement.stand().getYRot() - placement.standYaw()) < 1.0E-4F,
                "The display stand yaw must be retained");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.HEAD), tier,
                List.of("helmet"), "display head slot");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.CHEST), tier,
                List.of("chestplate"), "display chest slot");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.LEGS), tier,
                List.of("greaves"), "display legs slot");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.FEET), tier,
                List.of("boots"), "display feet slot");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.MAINHAND), tier,
                List.of("sword", "javelin", "mace"), "display main hand slot");
        assertTfcEquipment(helper, placement.stand().getItemBySlot(EquipmentSlot.OFFHAND), tier,
                List.of("shield"), "display off hand slot");
    }

    private static Set<String> placementMetals(DisplayScene.Placement placement) {
        Set<String> metals = new HashSet<>();
        metals.add(metalOf(placement.frame().getItem()));
        for (EquipmentSlot slot : List.of(
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
                EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND)) {
            metals.add(metalOf(placement.stand().getItemBySlot(slot)));
        }
        return metals;
    }

    private static void assertPosition(GameTestHelper helper, Vec3 expected, Vec3 actual, String message) {
        helper.assertTrue(expected != null && actual != null
                        && Math.abs(expected.x - actual.x) < 1.0E-4
                        && Math.abs(expected.y - actual.y) < 1.0E-4
                        && Math.abs(expected.z - actual.z) < 1.0E-4,
                message + " changed: " + expected + " -> " + actual);
    }

    private static void assertTfcEquipment(
            GameTestHelper helper, ItemStack stack, RewardTier tier, List<String> shapes, String message) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String[] parts = id.getPath().split("/");
        helper.assertTrue(id.getNamespace().equals("tfc") && parts.length == 3 && parts[0].equals("metal"),
                message + " must be a TFC metal item but was " + id);
        helper.assertTrue(shapes.contains(parts[1]),
                message + " used shape " + parts[1] + " instead of " + shapes);
        helper.assertTrue(tier.equipmentMetals().contains(parts[2]),
                message + " used metal " + parts[2] + " outside " + tier.equipmentMetals());
    }

    private static void assertKept(
            GameTestHelper helper, ItemStack actual, ItemStack expected, String message) {
        helper.assertTrue(ItemStack.matches(actual, expected), message);
    }

    private static String shapeOf(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String[] parts = id.getPath().split("/");
        return id.getNamespace().equals("tfc") && parts.length == 3 && parts[0].equals("metal") ? parts[1] : null;
    }

    private static String metalOf(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String[] parts = id.getPath().split("/");
        return id.getNamespace().equals("tfc") && parts.length == 3 && parts[0].equals("metal") ? parts[2] : "";
    }

    private static ItemStack enchanted(GameTestHelper helper, ItemStack stack) {
        Registry<Enchantment> registry = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> sharpness = registry.getHolderOrThrow(Enchantments.SHARPNESS);
        Mutable enchantments = new Mutable(ItemEnchantments.EMPTY);
        enchantments.set(sharpness, 2);
        stack.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        return stack;
    }

    private static Item ironsEquipment() {
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals("irons_spellbooks")
                    && (id.getPath().contains("helmet") || id.getPath().contains("chestplate")
                        || id.getPath().contains("leggings") || id.getPath().contains("boots"))) {
                return item;
            }
        }
        return null;
    }

    private static Block ironVault(GameTestHelper helper, String path) {
        Block block = BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", path))
                .orElse(null);
        helper.assertTrue(block != null, "Missing Iron's vault block " + path);
        return block;
    }

    private static CompoundTag specialTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("tfcspells_test_data", "unsupported");
        return tag;
    }

    private static ObjectArrayList<ItemStack> convertLoot(
            GameTestHelper helper,
            ItemStack stack,
            RewardTier tier,
            ResourceKey<LootTable> table,
            RandomSource random) {
        ObjectArrayList<ItemStack> loot = new ObjectArrayList<>();
        loot.add(stack);
        var context = new LootContext.Builder(new LootParams.Builder(helper.getLevel()).create(LootContextParamSets.EMPTY))
                .withOptionalRandomSource(random)
                .withQueriedLootTableId(table.location())
                .create(java.util.Optional.empty());
        return StructureRewardConverter.convert(loot, tier, context, Map.of());
    }

    private static ResourceLocation structure(String path) {
        return ResourceLocation.fromNamespaceAndPath("irons_spellbooks", path);
    }

    private static ResourceKey<LootTable> lootTable(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath("irons_spellbooks", path));
    }
}
