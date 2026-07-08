# Iron's Spells 構造物監査ログ

調査日: 2026-07-08

## 調査基準

- 対象 mod: Iron's Spells 'n Spellbooks `1.21.1-3.15.2`
- Gradle 依存: `curse.maven:irons-spells-n-spellbooks-855414:7552914`
- 参照ソース: `iron431/Irons-Spells-n-Spellbooks`, tag `v1.21.1-3.15.2`
- 参照実装: `claustra01-modding/YUNGs-better-TFC`

## 調査方法

- `worldgen/structure/*.json` の `start_pool` から template pool を再帰的に追跡した。
- 各 NBT template の `blocks` / `palette` / block entity NBT を読んだ。
- `minecraft:jigsaw` block entity の `pool` も再帰対象にした。
- `final_state` は、jigsaw が最終配置する vanilla block state として別集計した。
- block count は NBT palette 上の可能 block state count。複数 palette のある template では
  「置かれる可能性がある state」を合算している。

## 対応構造物サマリ

| Structure | Start Pool | Pools | Templates | Block IDs | Tile Entity IDs | Processor Lists |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| `catacombs` | `irons_spellbooks:catacombs/catacombs_start_pool` | 5 | 36 | 101 | 16 | `catacombs_randomization` |
| `evoker_fort` | `irons_spellbooks:evoker_fort/start_pool` | 9 | 26 | 76 | 11 | `evoker_fort_randomizer` |
| `ice_spider_den` | `irons_spellbooks:ice_spider_den/start_pool` | 15 | 47 | 47 | 7 | `ice_spider_den_randomizer` |
| `impaled_icebreaker` | `irons_spellbooks:impaled_icebreaker_pool` | 1 | 1 | 25 | 3 | `mostly_weather_copper` |
| `mangrove_hut` | `irons_spellbooks:mangrove_hut_pool` | 1 | 1 | 69 | 9 | `randomize_mud_bricks` |
| `mountain_tower` | `irons_spellbooks:mountain_tower_pool` | 1 | 1 | 64 | 6 | `weather_stone_blocks` |
| `pyromancer_tower` | `irons_spellbooks:pyromancer_tower/start_pool` | 9 | 20 | 96 | 9 | `pyromancer_tower_randomization` |

## Iron's Spells Processor List の生成内容

- `catacombs_randomization`
  - `stone_bricks` -> cracked/tuff/stone のランダム置換。
  - `cobblestone` -> mossy cobblestone のランダム置換。
  - `decorated_pot` -> air / flower_pot のランダム置換。
- `evoker_fort_randomizer`
  - `stone_bricks` -> stone / cracked のランダム置換。
  - `cobblestone` -> mossy cobblestone のランダム置換。
  - `coarse_dirt` -> podzol / packed_mud / rooted_dirt のランダム置換。
- `ice_spider_den_randomizer`
  - `block_rot` で `#irons_spellbooks:ice_spider_den_replaceable` を間引く。
  - ice/stone/cobweb/book_stack/decorated_pot をランダム置換。
  - `irons_spellbooks:mithril_ore` は vanilla `blue_ice` へ置換される場合がある。
- `mostly_weather_copper`
  - `irons_spellbooks:weather_copper` で copper block の weather stage を進める。
- `randomize_mud_bricks`
  - `mud_bricks` -> brown_mushroom_block / packed_mud のランダム置換。
- `weather_stone_blocks`
  - `stone_bricks` -> cracked/mossy、`cobblestone` -> mossy cobblestone のランダム置換。
- `pyromancer_tower_randomization`
  - decorated_pot/book_stack の間引き、moss/stone/cobble/tuff/andesite/spruce wood への
    ランダム置換。

## Tile Entity IDs

### catacombs

- `minecraft:banner` x4
- `minecraft:barrel` x51
- `minecraft:bed` x22
- `minecraft:blast_furnace` x6
- `minecraft:chest` x30
- `minecraft:comparator` x1
- `minecraft:decorated_pot` x59
- `minecraft:dispenser` x16
- `minecraft:hopper` x5
- `minecraft:jigsaw` x64
- `minecraft:jukebox` x1
- `minecraft:lectern` x10
- `minecraft:mob_spawner` x18
- `minecraft:skull` x20
- `minecraft:trapped_chest` x3
- `minecraft:trial_spawner` x5

### evoker_fort

- `minecraft:banner` x6
- `minecraft:barrel` x31
- `minecraft:bell` x1
- `minecraft:blast_furnace` x3
- `minecraft:campfire` x27
- `minecraft:chest` x6
- `minecraft:furnace` x1
- `minecraft:jigsaw` x48
- `minecraft:lectern` x2
- `minecraft:mob_spawner` x1
- `minecraft:skull` x1

### ice_spider_den

- `minecraft:barrel` x12
- `minecraft:bell` x1
- `minecraft:chest` x6
- `minecraft:decorated_pot` x27
- `minecraft:jigsaw` x179
- `minecraft:skull` x1
- `minecraft:trial_spawner` x2

### impaled_icebreaker

- `minecraft:barrel` x3
- `minecraft:blast_furnace` x1
- `minecraft:chest` x1

### mangrove_hut

- `irons_spellbooks:alchemist_cauldron` x1
- `minecraft:barrel` x3
- `minecraft:bed` x2
- `minecraft:bell` x1
- `minecraft:campfire` x3
- `minecraft:chest` x5
- `minecraft:lectern` x1
- `minecraft:sign` x1
- `minecraft:skull` x1

### mountain_tower

- `irons_spellbooks:pedestal` x1
- `minecraft:barrel` x7
- `minecraft:bed` x6
- `minecraft:campfire` x2
- `minecraft:chest` x3
- `minecraft:lectern` x5

### pyromancer_tower

- `irons_spellbooks:pedestal` x1
- `minecraft:barrel` x42
- `minecraft:beehive` x4
- `minecraft:brewing_stand` x1
- `minecraft:campfire` x3
- `minecraft:chest` x6
- `minecraft:decorated_pot` x12
- `minecraft:jigsaw` x34
- `minecraft:lectern` x3

## Jigsaw Final State

`final_state` は通常の block palette 置換だけでは処理されないため、今回の修正で
`TfcBlockReplacementProcessor` が NBT 内の block state も置換する。

## StructureTemplate 以外の直接配置

Iron's Spells の Java 実装で確認した直接配置は以下。

- `ExposedAirFeature`: template を取得して `StructureTemplate#placeInWorld` を呼ぶため、
  通常の `StructureTemplateMixin` で処理できる。
- `StructureFoundationProcessor`: processor 内で `ChunkAccess#setBlockState` を直接呼び、
  foundation block を下方向へ置く。この経路は通常の template processor 追加だけでは
  後段置換できないため、専用 mixin で同じ置換 map に通す。

現行 Iron's Spells 1.21.1-3.15.2 では foundation processor は `citadel_randomization` と
`citadel_library_randomization` で使われ、foundation block は `minecraft:blackstone`。
`blackstone` family は意図的非置換なので、現時点ではこの mixin は挙動を変えないが、
template 経由では捕まらない配置経路として記録・保護している。

### catacombs

- `minecraft:stone_bricks` x64

### evoker_fort

- `coarse_dirt` x1
- `minecraft:coarse_dirt` x3
- `minecraft:cobblestone` x1
- `minecraft:dark_oak_log` x1
- `minecraft:dark_oak_log[axis=z]` x1
- `minecraft:dirt_path` x12
- `minecraft:pumpkin` x1
- `minecraft:spruce_trapdoor[open=true]` x2
- `spruce_slab[type=top]` x1

### ice_spider_den

- `cobblestone_stairs[facing=west,half=bottom,shape=straight]` x1
- `minecraft:cobblestone` x60
- `minecraft:smooth_stone_slab[type=double]` x1
- `minecraft:snow` x1
- `minecraft:spruce_stairs[facing=east,half=top,shape=outer_right]` x1
- `minecraft:stone` x72
- `minecraft:stone_bricks` x1
- `minecraft:structure_void` x5
- `stone_bricks` x2

### pyromancer_tower

- `minecraft:polished_andesite` x27
- `minecraft:spruce_stairs[facing=east,half=bottom]` x2
- `minecraft:spruce_stairs[facing=north]` x1
- `minecraft:stone_bricks` x1

## 置換漏れとして修正したもの

- `minecraft:blast_furnace` -> `tfc:firepit`
- vanilla/deepslate ore family -> TFC ore/coal block
- `minecraft:jigsaw` block entity の `final_state` 内にある vanilla block state
- TFC full-block rock 置換先が air/fluid 上に単独配置される場合の安定化:
  `cobble` / `mossy_cobble` / `raw` / `gravel` -> `hardened`
- `StructureFoundationProcessor` の直接 `ChunkAccess#setBlockState` 経路

## 意図的に置換しないもの

- `minecraft:bookshelf`: Iron's Spells の構造表現として vanilla のまま残す。
- `minecraft:basalt`, `minecraft:polished_basalt`, `minecraft:smooth_basalt`: vanilla のまま残す。
- `minecraft:campfire`, `minecraft:soul_campfire`: Iron's Spells の構造表現として
  vanilla のまま残す。
- `minecraft:amethyst_block`, `minecraft:budding_amethyst`, `minecraft:amethyst_cluster`,
  amethyst bud family: Iron's Spells の魔法的な装飾表現として vanilla のまま残す。
  block loot table は上書きし、`amethyst_block` は `tfc:gem/amethyst` x4、
  `amethyst_cluster` は Silk Touch の block drop を無視して vanilla の通常 drop 数と
  Fortune bonus を維持しつつ item だけ `tfc:gem/amethyst` に差し替える。
  `budding_amethyst` と amethyst bud family は Silk Touch でも何も落とさない。
- `minecraft:barrel`: TFC barrel は processing block entity で、vanilla barrel loot を
  そのまま維持できない。
- `minecraft:decorated_pot`: sherd/item/loot NBT を持つため、TFC vessel へ単純置換しない。
- `minecraft:anvil`, `minecraft:chipped_anvil`, `minecraft:damaged_anvil`: TFC anvil は
  金属加工 progression と結びつくため、decorative anvil と等価ではない。
- `minecraft:smithing_table`: `tfc:quern` は役割が違う。
- blackstone family と deepslate building family: TFC に直接対応する building family がない。
- glass pane family: TFC poured glass に pane variant がない。
- `minecraft:lantern`, `minecraft:soul_lantern`, redstone torch family: 直接等価な TFC light
  block がない。
- redstone/mechanical blocks: comparator, dispenser, hopper, observer, piston, redstone wire,
  repeater, target, tripwire 等は挙動維持を優先する。
- `minecraft:rail`: TFC 直接等価なし。
- TFC rock stairs/slab/wall: 崩落対象ではないため、air/fluid 上でも安定化置換しない。
- `irons_spellbooks:*`: Iron's Spells 独自 block はその mod の構造表現として維持する。

## Block IDs By Structure

### catacombs

- `irons_spellbooks:brazier_soul` x2
- `irons_spellbooks:inscription_table` x4
- `minecraft:air` x28709
- `minecraft:amethyst_block` x8
- `minecraft:amethyst_cluster` x10
- `minecraft:barrel` x51
- `minecraft:black_carpet` x5
- `minecraft:blast_furnace` x6
- `minecraft:bookshelf` x53
- `minecraft:brown_bed` x22
- `minecraft:candle` x183
- `minecraft:cauldron` x5
- `minecraft:chain` x79
- `minecraft:chest` x30
- `minecraft:chiseled_stone_bricks` x65
- `minecraft:coal_block` x8
- `minecraft:coarse_dirt` x3
- `minecraft:cobbled_deepslate` x4
- `minecraft:cobbled_deepslate_slab` x3
- `minecraft:cobblestone` x47
- `minecraft:cobweb` x65
- `minecraft:comparator` x1
- `minecraft:damaged_anvil` x1
- `minecraft:decorated_pot` x59
- `minecraft:deepslate_brick_stairs` x18
- `minecraft:deepslate_brick_wall` x14
- `minecraft:deepslate_bricks` x10
- `minecraft:deepslate_coal_ore` x2
- `minecraft:dispenser` x16
- `minecraft:emerald_block` x1
- `minecraft:fire` x1
- `minecraft:flower_pot` x1
- `minecraft:gravel` x23
- `minecraft:grindstone` x1
- `minecraft:hanging_roots` x1
- `minecraft:hay_block` x9
- `minecraft:hopper` x5
- `minecraft:infested_stone_bricks` x24
- `minecraft:iron_bars` x75
- `minecraft:iron_door` x6
- `minecraft:jigsaw` x64
- `minecraft:jukebox` x1
- `minecraft:ladder` x14
- `minecraft:large_amethyst_bud` x7
- `minecraft:large_fern` x6
- `minecraft:lectern` x10
- `minecraft:lever` x1
- `minecraft:light_blue_wall_banner` x4
- `minecraft:magma_block` x1
- `minecraft:mangrove_stairs` x1
- `minecraft:medium_amethyst_bud` x18
- `minecraft:oak_pressure_plate` x1
- `minecraft:oak_stairs` x1
- `minecraft:oak_trapdoor` x4
- `minecraft:observer` x1
- `minecraft:piston` x6
- `minecraft:piston_head` x12
- `minecraft:pointed_dripstone` x29
- `minecraft:polished_andesite` x364
- `minecraft:polished_andesite_slab` x51
- `minecraft:polished_andesite_stairs` x77
- `minecraft:polished_deepslate_slab` x90
- `minecraft:polished_deepslate_stairs` x50
- `minecraft:polished_deepslate_wall` x10
- `minecraft:potted_azalea_bush` x6
- `minecraft:potted_dead_bush` x2
- `minecraft:potted_fern` x5
- `minecraft:potted_flowering_azalea_bush` x3
- `minecraft:red_carpet` x34
- `minecraft:redstone_block` x1
- `minecraft:redstone_lamp` x1
- `minecraft:redstone_wall_torch` x10
- `minecraft:redstone_wire` x43
- `minecraft:repeater` x2
- `minecraft:scaffolding` x17
- `minecraft:skeleton_skull` x20
- `minecraft:small_amethyst_bud` x1
- `minecraft:soul_lantern` x11
- `minecraft:spawner` x18
- `minecraft:spruce_door` x44
- `minecraft:spruce_fence` x30
- `minecraft:spruce_planks` x7
- `minecraft:spruce_slab` x239
- `minecraft:spruce_stairs` x92
- `minecraft:spruce_trapdoor` x94
- `minecraft:sticky_piston` x12
- `minecraft:stone_brick_slab` x249
- `minecraft:stone_brick_stairs` x2433
- `minecraft:stone_brick_wall` x549
- `minecraft:stone_bricks` x29634
- `minecraft:stone_pressure_plate` x2
- `minecraft:stonecutter` x1
- `minecraft:stripped_mangrove_log` x2
- `minecraft:stripped_spruce_log` x10
- `minecraft:target` x6
- `minecraft:trapped_chest` x3
- `minecraft:trial_spawner` x5
- `minecraft:tripwire` x12
- `minecraft:tripwire_hook` x4
- `minecraft:water` x61
- `minecraft:yellow_carpet` x5

### evoker_fort

- `irons_spellbooks:inscription_table` x2
- `minecraft:air` x41754
- `minecraft:attached_pumpkin_stem` x2
- `minecraft:barrel` x31
- `minecraft:bell` x1
- `minecraft:birch_planks` x12
- `minecraft:blast_furnace` x3
- `minecraft:bookshelf` x14
- `minecraft:campfire` x27
- `minecraft:candle` x6
- `minecraft:carved_pumpkin` x4
- `minecraft:chain` x3
- `minecraft:chest` x6
- `minecraft:coarse_dirt` x2243
- `minecraft:cobbled_deepslate_wall` x2
- `minecraft:cobblestone` x593
- `minecraft:cobblestone_slab` x12
- `minecraft:cobblestone_stairs` x51
- `minecraft:cobblestone_wall` x10
- `minecraft:cobweb` x15
- `minecraft:crafting_table` x5
- `minecraft:dark_oak_fence` x320
- `minecraft:dark_oak_fence_gate` x3
- `minecraft:dark_oak_log` x149
- `minecraft:dark_oak_planks` x155
- `minecraft:dark_oak_slab` x183
- `minecraft:dark_oak_stairs` x252
- `minecraft:dark_oak_trapdoor` x6
- `minecraft:dirt` x57
- `minecraft:dirt_path` x340
- `minecraft:emerald_block` x1
- `minecraft:farmland` x8
- `minecraft:fletching_table` x1
- `minecraft:furnace` x1
- `minecraft:grass_block` x11
- `minecraft:green_stained_glass_pane` x15
- `minecraft:grindstone` x1
- `minecraft:hay_block` x22
- `minecraft:iron_bars` x27
- `minecraft:iron_door` x2
- `minecraft:jigsaw` x48
- `minecraft:ladder` x19
- `minecraft:lantern` x2
- `minecraft:lectern` x2
- `minecraft:lever` x2
- `minecraft:lime_stained_glass_pane` x10
- `minecraft:oak_fence` x1
- `minecraft:oak_leaves` x593
- `minecraft:oak_log` x95
- `minecraft:oak_stairs` x8
- `minecraft:oak_trapdoor` x3
- `minecraft:oak_wood` x49
- `minecraft:potatoes` x5
- `minecraft:potted_dead_bush` x1
- `minecraft:pumpkin` x6
- `minecraft:pumpkin_stem` x1
- `minecraft:red_carpet` x14
- `minecraft:skeleton_skull` x1
- `minecraft:spawner` x1
- `minecraft:spruce_door` x6
- `minecraft:spruce_fence` x20
- `minecraft:spruce_slab` x21
- `minecraft:spruce_stairs` x24
- `minecraft:spruce_trapdoor` x46
- `minecraft:stone_brick_slab` x1
- `minecraft:stone_brick_stairs` x146
- `minecraft:stone_brick_wall` x12
- `minecraft:stone_bricks` x1286
- `minecraft:stripped_dark_oak_log` x1426
- `minecraft:stripped_spruce_log` x4
- `minecraft:target` x5
- `minecraft:wall_torch` x2
- `minecraft:water` x1
- `minecraft:white_banner` x2
- `minecraft:white_wall_banner` x4
- `minecraft:white_wool` x20

### ice_spider_den

- `irons_spellbooks:book_stack` x20
- `irons_spellbooks:brazier_soul` x11
- `irons_spellbooks:ice_spider_egg` x16
- `irons_spellbooks:inscription_table` x4
- `irons_spellbooks:mithril_ore` x2
- `irons_spellbooks:wisewood_bookshelf` x11
- `minecraft:air` x39234
- `minecraft:barrel` x12
- `minecraft:bell` x1
- `minecraft:blue_ice` x552
- `minecraft:brick_slab` x1
- `minecraft:chain` x33
- `minecraft:chest` x6
- `minecraft:cobblestone` x4636
- `minecraft:cobblestone_slab` x60
- `minecraft:cobblestone_stairs` x206
- `minecraft:cobweb` x409
- `minecraft:crafting_table` x2
- `minecraft:decorated_pot` x27
- `minecraft:deepslate_tiles` x265
- `minecraft:grindstone` x4
- `minecraft:ice` x16
- `minecraft:iron_bars` x3
- `minecraft:jigsaw` x179
- `minecraft:oxidized_copper` x3
- `minecraft:oxidized_copper_trapdoor` x15
- `minecraft:oxidized_cut_copper_slab` x8
- `minecraft:oxidized_cut_copper_stairs` x3
- `minecraft:packed_ice` x258
- `minecraft:powder_snow` x62
- `minecraft:rail` x5
- `minecraft:skeleton_skull` x1
- `minecraft:smooth_stone_slab` x5
- `minecraft:snow` x387
- `minecraft:snow_block` x3
- `minecraft:soul_wall_torch` x2
- `minecraft:spruce_slab` x7
- `minecraft:spruce_stairs` x12
- `minecraft:spruce_trapdoor` x4
- `minecraft:stone` x4749
- `minecraft:stone_brick_slab` x141
- `minecraft:stone_brick_stairs` x315
- `minecraft:stone_brick_wall` x264
- `minecraft:stone_bricks` x7423
- `minecraft:stripped_spruce_log` x6
- `minecraft:trial_spawner` x2
- `minecraft:tripwire_hook` x1

### impaled_icebreaker

- `minecraft:air` x166
- `minecraft:barrel` x3
- `minecraft:blast_furnace` x1
- `minecraft:chain` x1
- `minecraft:chest` x1
- `minecraft:copper_block` x6
- `minecraft:cut_copper` x37
- `minecraft:cut_copper_stairs` x26
- `minecraft:dark_oak_fence` x32
- `minecraft:dark_oak_planks` x140
- `minecraft:dark_oak_slab` x7
- `minecraft:dark_oak_stairs` x54
- `minecraft:flower_pot` x1
- `minecraft:iron_trapdoor` x11
- `minecraft:mangrove_stairs` x2
- `minecraft:mangrove_trapdoor` x1
- `minecraft:oak_trapdoor` x1
- `minecraft:packed_ice` x229
- `minecraft:snow` x66
- `minecraft:spruce_fence` x4
- `minecraft:spruce_log` x9
- `minecraft:spruce_planks` x168
- `minecraft:spruce_slab` x2
- `minecraft:spruce_stairs` x116
- `minecraft:spruce_trapdoor` x21

### mangrove_hut

- `irons_spellbooks:alchemist_cauldron` x1
- `irons_spellbooks:firefly_jar` x1
- `irons_spellbooks:inscription_table` x2
- `minecraft:acacia_leaves` x3
- `minecraft:air` x8120
- `minecraft:azalea` x1
- `minecraft:barrel` x3
- `minecraft:bell` x1
- `minecraft:birch_fence` x1
- `minecraft:black_bed` x2
- `minecraft:bookshelf` x8
- `minecraft:brown_mushroom` x2
- `minecraft:campfire` x3
- `minecraft:candle` x16
- `minecraft:cave_vines` x2
- `minecraft:cave_vines_plant` x3
- `minecraft:chain` x23
- `minecraft:chest` x5
- `minecraft:cobweb` x2
- `minecraft:green_carpet` x8
- `minecraft:hanging_roots` x15
- `minecraft:hay_block` x9
- `minecraft:iron_bars` x1
- `minecraft:ladder` x7
- `minecraft:lantern` x4
- `minecraft:lectern` x1
- `minecraft:light_gray_stained_glass_pane` x27
- `minecraft:mangrove_door` x2
- `minecraft:mangrove_slab` x4
- `minecraft:mangrove_stairs` x6
- `minecraft:mangrove_trapdoor` x13
- `minecraft:mangrove_wall_sign` x1
- `minecraft:moss_block` x2
- `minecraft:moss_carpet` x7
- `minecraft:mud_brick_slab` x13
- `minecraft:mud_brick_stairs` x39
- `minecraft:mud_bricks` x460
- `minecraft:oak_fence` x1
- `minecraft:oak_log` x188
- `minecraft:oak_planks` x1
- `minecraft:oak_trapdoor` x2
- `minecraft:packed_mud` x36
- `minecraft:potted_azalea_bush` x1
- `minecraft:potted_azure_bluet` x1
- `minecraft:potted_birch_sapling` x1
- `minecraft:potted_blue_orchid` x1
- `minecraft:potted_brown_mushroom` x1
- `minecraft:potted_crimson_roots` x1
- `minecraft:potted_flowering_azalea_bush` x3
- `minecraft:potted_lily_of_the_valley` x2
- `minecraft:potted_poppy` x1
- `minecraft:potted_red_tulip` x1
- `minecraft:potted_warped_fungus` x2
- `minecraft:potted_warped_roots` x2
- `minecraft:potted_wither_rose` x1
- `minecraft:red_mushroom` x2
- `minecraft:red_mushroom_block` x2
- `minecraft:spruce_door` x10
- `minecraft:spruce_fence` x38
- `minecraft:spruce_planks` x354
- `minecraft:spruce_slab` x190
- `minecraft:spruce_stairs` x252
- `minecraft:spruce_trapdoor` x53
- `minecraft:stone_brick_stairs` x4
- `minecraft:stone_brick_wall` x4
- `minecraft:stone_bricks` x20
- `minecraft:sweet_berry_bush` x1
- `minecraft:wither_skeleton_skull` x1
- `minecraft:yellow_carpet` x1

### mountain_tower

- `irons_spellbooks:inscription_table` x6
- `irons_spellbooks:pedestal` x1
- `minecraft:air` x20523
- `minecraft:amethyst_block` x2
- `minecraft:amethyst_cluster` x1
- `minecraft:barrel` x7
- `minecraft:blue_ice` x11
- `minecraft:bookshelf` x30
- `minecraft:campfire` x1
- `minecraft:candle` x10
- `minecraft:cauldron` x2
- `minecraft:chain` x27
- `minecraft:chest` x3
- `minecraft:cobblestone` x1245
- `minecraft:cobblestone_slab` x8
- `minecraft:cobblestone_stairs` x3
- `minecraft:crafting_table` x1
- `minecraft:cyan_bed` x6
- `minecraft:damaged_anvil` x1
- `minecraft:dark_oak_button` x1
- `minecraft:dark_oak_fence` x36
- `minecraft:dark_oak_log` x185
- `minecraft:dark_oak_planks` x288
- `minecraft:dark_oak_slab` x120
- `minecraft:dark_oak_stairs` x107
- `minecraft:dark_oak_trapdoor` x36
- `minecraft:deepslate_tile_slab` x38
- `minecraft:deepslate_tile_stairs` x34
- `minecraft:deepslate_tile_wall` x1
- `minecraft:deepslate_tiles` x493
- `minecraft:diorite_slab` x17
- `minecraft:diorite_wall` x17
- `minecraft:emerald_block` x1
- `minecraft:emerald_ore` x2
- `minecraft:hanging_roots` x3
- `minecraft:hay_block` x7
- `minecraft:ice` x6
- `minecraft:iron_bars` x9
- `minecraft:ladder` x19
- `minecraft:lantern` x2
- `minecraft:large_amethyst_bud` x3
- `minecraft:lectern` x5
- `minecraft:light_blue_stained_glass_pane` x7
- `minecraft:medium_amethyst_bud` x1
- `minecraft:oak_slab` x2
- `minecraft:packed_ice` x24
- `minecraft:potted_blue_orchid` x1
- `minecraft:potted_spruce_sapling` x1
- `minecraft:red_carpet` x2
- `minecraft:redstone_wire` x1
- `minecraft:small_amethyst_bud` x6
- `minecraft:snow` x13
- `minecraft:soul_campfire` x1
- `minecraft:soul_lantern` x7
- `minecraft:spruce_door` x6
- `minecraft:spruce_trapdoor` x1
- `minecraft:sticky_piston` x1
- `minecraft:stone_brick_slab` x14
- `minecraft:stone_brick_stairs` x139
- `minecraft:stone_brick_wall` x110
- `minecraft:stone_bricks` x924
- `minecraft:tripwire_hook` x1
- `minecraft:white_carpet` x14
- `minecraft:yellow_carpet` x4

### pyromancer_tower

- `irons_spellbooks:armor_pile` x1
- `irons_spellbooks:book_stack` x25
- `irons_spellbooks:inscription_table` x2
- `irons_spellbooks:pedestal` x1
- `irons_spellbooks:wisewood_bookshelf` x21
- `minecraft:air` x11937
- `minecraft:amethyst_cluster` x1
- `minecraft:andesite_slab` x15
- `minecraft:azalea` x2
- `minecraft:azalea_leaves` x3
- `minecraft:barrel` x42
- `minecraft:basalt` x18
- `minecraft:beehive` x4
- `minecraft:blackstone` x24
- `minecraft:blackstone_slab` x11
- `minecraft:blackstone_wall` x3
- `minecraft:brewing_stand` x1
- `minecraft:campfire` x3
- `minecraft:candle` x47
- `minecraft:carved_pumpkin` x1
- `minecraft:chain` x20
- `minecraft:chest` x6
- `minecraft:cobbled_deepslate` x21
- `minecraft:cobbled_deepslate_stairs` x3
- `minecraft:cobbled_deepslate_wall` x3
- `minecraft:cobblestone` x144
- `minecraft:cobblestone_slab` x39
- `minecraft:cobblestone_stairs` x16
- `minecraft:cobweb` x28
- `minecraft:cracked_stone_bricks` x1
- `minecraft:crimson_door` x2
- `minecraft:crimson_fence` x12
- `minecraft:crimson_planks` x27
- `minecraft:crimson_slab` x27
- `minecraft:crimson_stairs` x41
- `minecraft:crimson_trapdoor` x17
- `minecraft:decorated_pot` x12
- `minecraft:deepslate_brick_stairs` x3
- `minecraft:deepslate_bricks` x57
- `minecraft:fire` x6
- `minecraft:flowering_azalea` x2
- `minecraft:grass_block` x11
- `minecraft:hanging_roots` x1
- `minecraft:iron_bars` x24
- `minecraft:jigsaw` x34
- `minecraft:ladder` x6
- `minecraft:lantern` x3
- `minecraft:large_fern` x6
- `minecraft:lectern` x3
- `minecraft:lever` x1
- `minecraft:magma_block` x6
- `minecraft:moss_block` x60
- `minecraft:moss_carpet` x15
- `minecraft:mossy_cobblestone` x62
- `minecraft:mossy_cobblestone_slab` x2
- `minecraft:mossy_cobblestone_stairs` x1
- `minecraft:mossy_cobblestone_wall` x7
- `minecraft:mossy_stone_brick_stairs` x1
- `minecraft:mossy_stone_brick_wall` x10
- `minecraft:mossy_stone_bricks` x105
- `minecraft:oak_log` x33
- `minecraft:oak_trapdoor` x24
- `minecraft:piston_head` x2
- `minecraft:podzol` x25
- `minecraft:polished_andesite` x1188
- `minecraft:polished_andesite_slab` x48
- `minecraft:polished_andesite_stairs` x3
- `minecraft:polished_basalt` x3
- `minecraft:polished_blackstone_brick_stairs` x3
- `minecraft:polished_blackstone_bricks` x31
- `minecraft:polished_blackstone_button` x4
- `minecraft:polished_granite` x33
- `minecraft:polished_granite_slab` x1
- `minecraft:polished_granite_stairs` x1
- `minecraft:potted_lily_of_the_valley` x2
- `minecraft:red_carpet` x12
- `minecraft:redstone_wall_torch` x1
- `minecraft:redstone_wire` x3
- `minecraft:repeater` x1
- `minecraft:smooth_basalt` x6
- `minecraft:spruce_door` x16
- `minecraft:spruce_fence` x39
- `minecraft:spruce_planks` x24
- `minecraft:spruce_slab` x72
- `minecraft:spruce_stairs` x167
- `minecraft:spruce_trapdoor` x31
- `minecraft:sticky_piston` x2
- `minecraft:stone_brick_slab` x107
- `minecraft:stone_brick_stairs` x353
- `minecraft:stone_brick_wall` x70
- `minecraft:stone_bricks` x4741
- `minecraft:stone_button` x1
- `minecraft:stripped_spruce_log` x17
- `minecraft:tripwire_hook` x20
- `minecraft:tuff` x29
- `minecraft:water_cauldron` x3

## Entity IDs

Entity は block/tile entity ではないが、armor stand 装備置換に関係するため記録する。

- `catacombs`: `irons_spellbooks:dead_king_corpse` x1, `minecraft:armor_stand` x8,
  `minecraft:chicken` x1。armor stand は iron armor/sword を持つ。
- `evoker_fort`: `irons_spellbooks:archevoker` x1, `irons_spellbooks:magehunter_vindicator` x1,
  `minecraft:armor_stand` x2, `minecraft:evoker` x1, `minecraft:iron_golem` x1,
  `minecraft:pillager` x1, `minecraft:ravager` x2, `minecraft:villager` x1,
  `minecraft:wandering_trader` x1。
- `ice_spider_den`: `irons_spellbooks:frozen_humanoid` x1。
- `mangrove_hut`: `irons_spellbooks:apothecarist` x1。
- `mountain_tower`: `irons_spellbooks:cryomancer` x1, `minecraft:armor_stand` x1。
- `pyromancer_tower`: `irons_spellbooks:pyromancer` x1。
