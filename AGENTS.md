# TFC Spells 仕様

このリポジトリは Minecraft 1.21.1 / NeoForge 向けの TerraFirmaCraft
互換 mod である。目的は、Iron's Spells 'n Spellbooks の構造物、構造物内
ブロック、表示装備、戦利品を TFC の世界に馴染む形へ置換すること。

今後の変更では、このファイルを仕様として扱う。ここに書かれた互換挙動は、
ユーザーが明示的に変更を求めた場合を除いて維持する。

## 共通開発ルール

- 仕様ファイル名は `AGENTS.md` とする。
- 小文字の `agents.md` は使わない。
- 本書は作業規約と実装仕様を兼ねる。正確なID、条件、fallback、例外は残し、コードやdataから機械的に得られる重複一覧は載せない。
- READMEは利用者向けの短い概要、配布先、build入口に絞り、詳細仕様を重複掲載しない。
- ライセンスと第三者表示はrootの `LICENCE` 一つへ統合し、別のlicense/noticeファイルを作らない。
- 挙動、対応版、依存、対象構造物、置換規則、検証手順を変更した場合は同じ変更で本書も更新する。
- 対象版の実JAR・公式ソースで確認し、公開済みID、client/server境界、optional依存なしのclass loadingを守る。
- 依存JAR、展開物、解析・生成scriptは `.tmp/` に置いてGit管理外にし、JSONはBOMなしUTF-8とする。無関係な差分や依存更新を混ぜない。
- 構造物監査の詳細は `STRUCTURE_AUDIT.md` に記録する。

## バージョンと依存関係

- Minecraft: `1.21.1`
- NeoForge: `21.1.219`
- Java: `21`
- mod id: `tfcspells`
- 必須実行時 mod:
  - `tfc`
  - `irons_spellbooks`
- 任意実行時 mod:
  - `beneath`
- `tfc` と `irons_spellbooks` は `required` のままにする。
- `beneath` は `optional` かつ `ordering="AFTER"` のままにする。
- `build.gradle` の Iron's Spells 依存は Curse Maven file `7552914`、
  つまり Iron's Spells `1.21.1-3.15.2` を基準にしている。

## 依存元実装の比較基準

Iron's Spells と比較する場合は、Minecraft 1.21.1 に合わせて以下を基準にする。

- `iron431/Irons-Spells-n-Spellbooks`, tag `v1.21.1-3.15.2`
- ローカル Gradle cache の
  `irons-spells-n-spellbooks-855414-7552914.jar`

TFC 互換実装の判断基準は以下も参照する。

- `claustra01-modding/YUNGs-better-TFC`
- 特に同リポジトリの `AGENTS.md` と
  `TfcBlockReplacementProcessor` の「置換する/置換しない」の切り分け。

## 現在対応している構造物

この mod が Iron's Spells 側の `has_structure` biome tag を追加提供して、
TFC biome に生成できるようにしている構造物は以下の 7 つ。

- `irons_spellbooks:catacombs`
- `irons_spellbooks:evoker_fort`
- `irons_spellbooks:ice_spider_den`
- `irons_spellbooks:impaled_icebreaker`
- `irons_spellbooks:mangrove_hut`
- `irons_spellbooks:mountain_tower`
- `irons_spellbooks:pyromancer_tower`

Iron's Spells 本体には `ancient_battleground` と `citadel` も存在するが、この
リポジトリでは現時点で TFC biome tag を追加していないため、対応構造物とは
分けて扱う。ただし `StructureTemplateMixin` は `irons_spellbooks` 名前空間の
テンプレート全体へ processor を後付けするため、他の datapack 等でそれらが
生成された場合もテンプレート置換自体は走る。

## Iron's Spells 側の生成実装

- `worldgen/structure/*.json` は基本的に `minecraft:jigsaw` 構造物で、
  `start_pool` から template pool をたどって NBT を配置する。
- template pool の element は主に `minecraft:single_pool_element` または
  `irons_spellbooks:individual_terrain_element`。
- `IndividualTerrainStructurePoolElement` は vanilla の `SinglePoolElement` に
  piece 単位の `terrain_adjustment` を持たせるだけで、ブロックそのものは
  NBT palette と processor list から生成される。
- 構造物 NBT 内の `minecraft:jigsaw` block entity は `pool` で次の
  template pool を指定し、`final_state` で最終的に置かれる block state を
  指定する。`final_state` も置換対象に含める。
- Iron's Spells の `VillageAddition` は vanilla village pool に
  `priest_house` / `priest_house_taiga` を追加する。この mod の biome tag 対応
  7構造には含めないが、テンプレート名前空間は `irons_spellbooks` のため、
  生成されれば processor 注入の対象になる。

## 構造物プロセッサ注入仕様

- `tfcspells:block_replacement` という構造物プロセッサ type を登録する。
- `StructureTemplateManager#getOrCreate` の戻り値に、読み込まれたテンプレート id を保存する。
- `StructureTemplate#placeInWorld` の先頭で、対象テンプレートに
  `TfcBlockReplacementProcessor.INSTANCE` を追加する。
- 対象テンプレート名前空間:
  - `irons_spellbooks`
- プロセッサは構造物側の既存 processor list の後に実行されるよう、末尾へ追加する。
- 同じ `StructurePlaceSettings` に同一 processor instance を重複追加しない。

## 実行時ブロック置換の共通仕様

- 置換対象は `minecraft:` 名前空間のブロックだけ。
- air は即時スキップする。
- `infested_` で始まる path は、接頭辞を外して通常ブロックとして扱う。
- Overworld では全置換 scope を使う。
- Overworld 以外では utility-only scope を使う。
- ただし fire/cooking block、Beneath 連携、鉱石置換は dimension に関係なく
  先に処理する。
- 既定値:
  - Overworld rock: `granite`
  - Nether rock: `basalt`
  - End rock: `granite`
  - soil: `mollisol`
  - wood: `oak`
- 全置換 scope では、cache origin から下方向へ最大 64 block 調べ、TFC rock/soil を検出する。
- wood hint は現在 block 名に wood 種がある場合はそれを使い、無い場合は
  template palette の dominant vanilla wood type から求める。
- 置換先 block が同名 property と同じ値を持てる場合、置換元 block state の
  property を引き継ぐ。
- `minecraft:jigsaw` block entity の `final_state` が vanilla block state の場合、
  同じ置換 map で TFC block state に置換する。置換先 block が registry に無い
  場合は NBT を変更しない。
- Iron's Spells の `StructureFoundationProcessor` は `StructureTemplate` の通常配置を
  経由せず `ChunkAccess#setBlockState` で foundation block を直接置くため、専用 mixin で
  同じ置換 map に通す。ただし対象 block が意図的非置換なら変更しない。
- `furnace` / `blast_furnace` を `tfc:firepit` に置換する場合:
  - 元 block entity NBT は破棄する。
  - horizontal facing から firepit の axis を可能な範囲で設定する。
- `tall_seagrass` の upper half は `minecraft:water` に置換する。
- TFC の崩落対象になり得る full block の rock 置換先が、配置時点で下が air/fluid かつ
  同じ template palette 内にも直下 support が無い場合、安定した variant に置換する。
  - `tfc:rock/cobble/<rock>` / `tfc:rock/mossy_cobble/<rock>` ->
    `tfc:rock/hardened/<rock>`
  - `tfc:rock/raw/<rock>` / `tfc:rock/gravel/<rock>` -> `tfc:rock/hardened/<rock>`
  - stairs/slab/wall は崩落対象ではないため、この安定化置換を行わない。

## 置換マップの要点

- stone/cobblestone/stone brick/andesite/diorite/granite/tuff は検出 rock の
  TFC rock variant へ置換する。
- `blackstone` family と deepslate building family は意図的に置換しない。
- deepslate ore は building family ではなく ore として扱い、TFC ore に置換する。
- `coal_ore` / `deepslate_coal_ore` は `tfc:lignite`、無ければ
  `tfc:bituminous_coal` に置換する。
- `iron_ore` 系は `normal_hematite`、`normal_magnetite`、`normal_limonite` の順で
  registry に存在する TFC ore を使う。
- `copper_ore`, `gold_ore`, `lapis_ore`, `diamond_ore`, `emerald_ore`,
  `redstone_ore`, `nether_quartz_ore` は対応する TFC ore が存在する場合だけ置換する。
- vanilla wood family は TFC wood family へ置換する。
- vanilla `bookshelf` は Iron's Spells の構造表現として意図的に残す。
- vanilla `basalt` / `polished_basalt` / `smooth_basalt` は意図的に残す。
- vanilla `campfire` / `soul_campfire` は Iron's Spells の構造表現として意図的に残す。
- vanilla `amethyst_block` / `budding_amethyst` / `amethyst_cluster` / amethyst bud family は
  Iron's Spells の魔法的な装飾表現として意図的に残す。ただし block loot table は
  上書きする。
  - `amethyst_block`: `tfc:gem/amethyst` x4
  - `amethyst_cluster`: Silk Touch の block drop は無視し、vanilla の通常 drop 数と
    Fortune bonus は維持して drop item だけ `tfc:gem/amethyst` に差し替える。
  - `budding_amethyst` と amethyst bud family: Silk Touch でも何も落とさない。
- vanilla `barrel` は意図的に置換しない。TFC barrel は処理用 block entity で、
  Iron's Spells の barrel loot table を素朴に維持できないため。
- `chest`, `trapped_chest`, `lectern`, `crafting_table`, `fletching_table` は TFC wood
  utility block に置換する。
- `smithing_table` は意図的に置換しない。`tfc:quern` は役割が異なる。
- `iron_bars`, `chain`, `iron_block`, `iron_trapdoor`, copper/gold block family,
  `bell` は TFC metal/decor block に置換する。
- anvil 系は意図的に置換しない。TFC anvil は金属加工の進行に関わる block で、
  vanilla decorative anvil と等価ではない。
- `cauldron` 系は `tfc:ceramic/large_vessel` に置換する。
- `torch` / `wall_torch` は TFC torch に置換する。`lantern` / `soul_lantern` /
  redstone torch 系は直接等価でないため置換しない。
- TFC に block が存在する potted plant/candle/glass/cake/crop は置換する。
- TFC に pane block が無いため glass pane family は意図的に置換しない。
- `irons_spellbooks:*` block は Iron's Spells 独自コンテンツなので置換しない。

## エンティティ装備置換

- `minecraft:armor_stand` だけを処理する。
- `ArmorItems` と `HandItems` の stack id を置換する。
- 現在の置換対象:
  - iron sword/axe/pickaxe/shovel/hoe -> wrought iron TFC tool
  - iron armor -> wrought iron TFC armor
- Iron's Spells 独自 armor や mob 装備は置換しない。

## 検証

- 通常は `sh gradlew compileJava` を実行する。
- この checkout では `gradlew` に実行ビットが無い場合があるため、直接
  `./gradlew` ではなく `sh gradlew ...` を使う。
- sandbox 環境では Gradle が `~/.gradle` の lock file を作ろうとして失敗する
  場合がある。その場合は承認つき実行が必要。
- compile が実行できない場合でも、少なくとも `git diff --check` と対象 Java の
  目視確認を行い、最終報告に未実行理由を書く。
