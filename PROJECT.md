# Project

Status: active

Project ID: tfcspells-0.2.0
Mod ID: tfcspells

## Platform

Minecraft: 1.21.1
NeoForge: 21.1.268
Java: 21

| 項目 | 要件 |
|---|---|
| MOD名と版 | TFCSpells 0.2.0とする。 |
| Mod ID | `tfcspells`を使用する。 |
| Minecraft | 1.21.1に限定する。 |
| ローダー | Minecraft 1.21.1向けのNeoForge 21.1系列を使用する。 |
| Java | Java 21を使用する。 |
| 必須MOD | TerraFirmaCraft、Iron’s Spells ’n Spellbooks、TFC Overdims、および各MODの必須依存を導入する。 |
| 導入先 | サーバーとクライアントの双方へTFCSpellsを導入する。 |
| ワールド | 0.2.0用の新規ワールドを対象とする。0.1.xの既存ワールドの移行・再生成は対象外とする。 |
| 参照MOD | TFC x YUNG’s Better Series 0.5.0を参照する。同MOD自体は必須依存にしない。 |

初期の対応確認にはIron’s Spells ’n Spellbooks 1.21.1-3.16.4とTerraFirmaCraft 1.21.1-4.2.16を基準として使用する。TFC Overdimsと各ライブラリは、この組合せに対応するMinecraft 1.21.1向け配布版を使用する。

Minecraft 1.21.1内の依存MODの後続版も保守対象とし、変更の追跡、必要な修正、対応確認を継続する。検証した版の組合せと、依存定義が許容する版の範囲は、配布時に区別して記録する。将来版への対応は、未公開版を同一JARで無条件に動作保証する意味ではない。

## Purpose

TFCSpells 0.2.0は、Minecraft 1.21.1でIron’s Spells ’n SpellbooksとTerraFirmaCraftを併用するための互換MODである。本書は、対応環境、構造物生成、固定建材パターン、設備と展示装備の置換、戦利品変換、Necromancerの出現登録、および受入条件を定義する。仕様確定日は2026年12月2日とする。

本書に記載した動作と対象範囲を0.2.0の実装要件とする。参考資料は根拠の確認に使用し、採用する規則は本文に記載する。参照実装に存在しても本書で採用していない機能を自動的に追加しない。

0.2.0では、対象構造物のTFC環境での生成、あらかじめ設計したパターンによる構成ブロックの置換、対象LootTableの抽選結果の変換、構造物内の展示装備の置換、Necromancerの出現登録を行う。

| 処理 | 対象 |
|---|---|
| 構造物生成と建材置換 | Mountain Tower、Mangrove Hut、Pyromancer Tower、Evoker Fort、Ice Spider Den、Impaled Icebreaker、Catacombs、Ancient Battleground、Citadelを対象とする。 |
| LootTable報酬の変換 | 対象構造物のチェスト、樽、装飾壺、Bone Vault、Citadel Vault、試練スポナー報酬を対象とする。 |
| 展示装備の置換 | 対象構造物の額縁・防具立てに配置された、変換規則に該当する道具・武器・防具を対象とする。 |
| 自然スポーン対応 | `irons_spellbooks:necromancer`の出現登録をTFCの対象バイオームへ補う。 |

戦利品の変換はIron’s独自構造物の対象報酬に限定する。バニラや他MODの構造物へIron’sが追加する戦利品は、0.2.0の担当範囲に含めない。外部構造物への対応を追加する場合は、対象を明示した別の仕様変更として扱う。

本書でいうブロック置換、LootTable報酬の変換、展示装備の置換は、それぞれ独立した処理である。構造物に設置された金属ブロックを維持する規則は、報酬として出現した金属ブロックのItemStackを変換する規則と区別する。

## Features

### F-001: 構造物のTFC生成と固定建材

#### Description

**構造物の生成**

**生成先と地形条件**

以下のIDの名前空間はすべて`irons_spellbooks:`とする。

| 構造物 | 構造物IDのpath | 生成先 | TFC側で対応させる地形条件 |
|---|---|---|---|
| Mountain Tower | `mountain_tower` | Overworldとする。 | 元の山岳・雪氷地形に対応するTFCバイオームを使用する。 |
| Mangrove Hut | `mangrove_hut` | Overworldとする。 | 湿地に対応するTFCバイオームを使用する。 |
| Pyromancer Tower | `pyromancer_tower` | Overworldとする。 | 元の丘陵・平原・森林域・湿地の指定を、TFCの対応する陸域の地形分類へ写像する。 |
| Evoker Fort | `evoker_fort` | Overworldとする。 | 元の丘陵・平原・森林域・砂漠などの指定を、TFCの対応する陸域の地形分類へ写像する。 |
| Ice Spider Den | `ice_spider_den` | Overworldとする。 | 雪氷系のTFCバイオームを使用し、元の山岳・海洋の除外条件を維持する。 |
| Impaled Icebreaker | `impaled_icebreaker` | Overworldとする。 | 元の凍結海洋・氷原・凍結した山岳に対応するTFCバイオームを使用する。 |
| Catacombs | `catacombs` | Overworldとする。 | 元の平原・丘陵などの広い陸域条件をTFCの地形分類へ写像し、地下に配置する。 |
| Ancient Battleground | `ancient_battleground` | Netherとする。 | 元の砦の遺跡生成対象バイオーム条件を使用する。 |
| Citadel | `citadel` | Netherとする。 | 元の砦の遺跡生成対象バイオーム条件を使用する。 |

TFC側の対象バイオームは、上表の地形分類に基づくタグとして定義する。対応する共通タグが存在する場合は、そのタグに登録されたTFCバイオームを利用する。`c:is_swamp`、`c:is_snowy`、`c:is_icy`などが該当する。TFCの森林分布は地形バイオームと独立するため、元の森林バイオーム名をTFCの樹種や植生との一対一対応に置き換えない。

TFCSpells独自の気温・降水量・植生密度条件を追加しない。周辺の岩石・土壌・樹種を調べて建材を選ぶ処理も行わない。旧0.1.xのバイオーム追加一覧を無条件に継承せず、対象版の元構造物と上表の地形条件から定義する。

**生成頻度**

使用するIron’sの構造物配置方式、spacing、separation、salt、生成の重みを維持する。別のStructure Setを重複登録して生成頻度を増やさない。以下は基準版3.16.4の値である。spacingとseparationの単位はチャンクとする。

| 構造物 | spacing | separation | salt |
|---|---:|---:|---:|
| Mountain Tower | 45 | 33 | 194767080 |
| Mangrove Hut | 25 | 18 | 169476080 |
| Pyromancer Tower | 85 | 50 | 1512684 |
| Evoker Fort | 85 | 50 | 684512 |
| Ice Spider Den | 85 | 50 | 126346 |
| Impaled Icebreaker | 75 | 50 | 87959402 |
| Catacombs | 72 | 48 | 1794563212 |
| Ancient Battleground | 35 | 12 | 1111569999 |
| Citadel | 100 | 80 | 199995600 |

基準版の配置方式は全件`minecraft:random_spread`であり、各Structure Set内の構造物のweightは1である。依存MODの後続版で元設定が変更された場合は、その版の設定を基準として対応を確認する。

**配置処理と形状**

元構造物の間取り、部品の接続、ブロックの相対座標、元の基礎、仕掛け、ボスへの導線を維持する。元MODが持つ地形適応や基礎配置処理は維持し、TFCSpells独自の支柱、基礎、部屋、通路を追加しない。構成ブロックへの変更はブロック置換に限定する。

基準版の配置起点は、Mountain Tower・Pyromancer Tower・Evoker Fort・Ice Spider Denでは地表基準0、Mangrove Hutでは地表基準−2、Impaled Icebreakerでは地表基準−1である。Catacombsは絶対Y座標−40〜20の一様抽選、Ancient Battlegroundは35〜75の一様抽選、Citadelは33を使用する。これらは構造物全体の上下端ではなく、配置起点の設定である。

TFC 4.2.16の海面はY=63である。過去のTFCの海面高度を前提とする一律の高さ補正を加えない。

**固定建材パターン**

**パターンの選択**

対象構造物には、以下の16パターンを用意する。2パターンを持つ構造物では各1/2、単一パターンの構造物では確率1で選択する。一つの構造物について生成時に一度だけ選び、接続する部屋、付属建築、既存の基礎、対象の木製設備へ同じ選択結果を適用する。

選択結果はワールドシード、構造物ID、開始位置から再現する。部品・チャンク・ブロックごとに再抽選しない。生成順、チャンク境界、保存・再読込、サーバー再起動によって選択結果を変えない。

**主材の組合せ**

石材・木材の名称に併記した英字はTFCの材種識別子とする。「元の」と指定した材は元MODのブロックを維持する。

| 構造物 | パターンA | パターンB |
|---|---|---|
| Mountain Tower | 閃緑岩`diorite`とトウヒ`spruce`を主材とする。 | 花崗岩`granite`とマツ`pine`を主材とする。 |
| Pyromancer Tower | 流紋岩`rhyolite`とセコイア`sequoia`を主材とする。 | 玄武岩`basalt`とブラックウッド`blackwood`を主材とする。 |
| Mangrove Hut | 石灰岩`limestone`とマングローブ`mangrove`を主材とする。 | チャート`chert`とヤナギ`willow`を主材とする。 |
| Evoker Fort | 安山岩`andesite`とオーク`oak`を主材とする。 | 斑れい岩`gabbro`とブラックウッド`blackwood`を主材とする。 |
| Ice Spider Den | 閃緑岩`diorite`を主材とし、元の氷雪を維持する。 | チョーク`chalk`を主材とし、元の氷雪を維持する。 |
| Impaled Icebreaker | トウヒ`spruce`を主材とし、船体と氷の構成を維持する。 | マツ`pine`を主材とし、船体と氷の構成を維持する。 |
| Catacombs | 粘板岩`slate`とブラックウッド`blackwood`を主材とする。 | 石灰岩`limestone`とオーク`oak`を主材とする。 |
| Ancient Battleground | 玄武岩`basalt`と元のブラックストーンを主材とする。 | 単一パターンとする。 |
| Citadel | 元のブラックストーンと玄武岩`basalt`を主材とする。 | 単一パターンとする。 |

主材の指定は、構造物の全ブロックを二種類の単一ブロックへ統一する意味ではない。石材の加工形態、木材の形状、苔・ひびなどの区別を保った固定の対応表へ展開する。氷、雪、液体、Iron’s固有ブロック、仕掛けは、その用途を維持する。

NetherのCrimson・Warped木材を置換する場合は、TFC Overdimsの対応するCrimson・Warped木材を使用する。主材表で指定していない材を周囲から推定して追加選択しない。

**ブロックの対応規則**

構造物ごとの変換定義は、元ブロック、置換先、継承する状態、Block Entityデータの扱いを記録する。材種は選択済みパターンから取得し、生成地点から取得しない。細部のID対応は次の形態規則を満たす実装データとして展開する。

| 元ブロックの用途・形態 | 置換規則 |
|---|---|
| 石材の原石・磨いた石 | 指定した石種の対応するTFC石材を使用する。加工の有無を区別する。 |
| 丸石・苔むした丸石 | 指定した石種の丸石・苔むした丸石を使用する。 |
| 石レンガ・苔むした石レンガ・ひび割れた石レンガ・模様入り石材 | 指定した石種の対応形態を使用する。 |
| 石材の階段・ハーフブロック・塀 | 置換後も元の形態を維持する。 |
| 原木・木・樹皮を剥いだ材 | 指定した樹種の対応形態を使用する。軸と樹皮の状態を維持する。 |
| 板材・木製階段・木製ハーフブロック・フェンス・ゲート・ドア・トラップドア | 指定した樹種の対応形態を使用する。 |
| チェスト・トラップチェスト・書見台・作業台 | パターンで指定した木材のTFC対応ブロックを使用する。作業台は対応するworkbenchへ置換する。 |
| 石・木のボタンと感圧板 | 対応する材の同用途のブロックを使用する。回路としての配置と状態を維持する。 |
| 固有の装飾・機能ブロック | 明示した対応がない場合は元のブロックを維持する。Iron’s固有ブロックを名前の類似だけで変換しない。 |

置換先に存在しない形状や機能を別用途のブロックへ推測で置き換えない。主材に対する必須の対応先が欠ける場合は、配布前の検証で変換定義を修正する。支持部材の追加によって解決しない。

**設備と保存データ**

**設備の置換**

| 元の設備 | 処理 |
|---|---|
| `minecraft:furnace` | `tfc:firepit`へ置換する。 |
| `minecraft:blast_furnace` | `tfc:firepit`へ置換する。 |
| `minecraft:smoker` | `tfc:firepit`へ置換する。 |
| 大釜・水入り大釜・溶岩入り大釜・粉雪入り大釜 | 元のブロックを維持する。 |
| 樽 | 元のブロックと保存データを維持する。LootTable報酬は戦利品規則で処理する。 |
| 金床・欠けた金床・壊れかけの金床 | 元のブロックを維持する。 |
| 鍛冶台 | 元のブロックを維持する。 |
| 焚き火・魂の焚き火 | 元のブロックを維持する。 |
| ランタン・魂のランタン | 元のブロックを維持する。 |
| 石切台 | 元のブロックを維持する。 |

炉設備を焚き火へ置換する際は、元の水平方向の軸を焚き火のX軸・Z軸へ対応させる。元設備のBlock Entityデータ、燃料、内容物、処理中の状態は引き継がない。空のTFC焚き火として配置する。この破棄規則を他の設備へ一般化しない。

構造物の建材として配置された鉄・金・銅などの金属ブロックは、元の種類を維持する。金属Tierによる建材の置換は行わない。

**状態とデータの保持**

BlockStateは、元と置換先で同名の状態項目があり、値が置換先でも有効な場合に継承する。向き、原木の軸、階段形状、ハーフブロックの上下、ドアの上下・蝶番・開閉、フェンス接続、チェスト連結、水没状態などを対象とする。炉から焚き火への軸変換は、設備規則で個別に扱う。

チェストなど機能を引き継ぐ設備では、LootTable参照、LootTableSeed、名前、保持対象の内容物を失わない。新しいブロックに対応するBlock Entityの型を使用し、無関係な型のデータをそのまま移植しない。Iron’s固有設備の呪文データ、ボス・鍵・Vaultの状態、元の仕掛けを維持する。

変換は対象構造物の生成処理に限定する。プレイヤーが後から設置した設備や既存ワールド全体を走査して変換する処理は追加しない。

#### Acceptance Criteria

##### AC-F001-001: 9構造物の生成先と地形対応

Preconditions:

TFCのOverworldチャンク生成器と、TFC Overdimsを導入したNetherを使用する検証用コンテキストを用意する。対象9構造物のレジストリ、テンプレート、生成タグを読み込む。

Action:

各構造物についてDescriptionの生成条件を満たす場所から通常の構造物生成経路を実行し、生成したStructureStart、次元、対象バイオームと起点を観測する。

Expected Result:

Overworldの7構造物およびNetherのAncient BattlegroundとCitadelが、それぞれ規定の次元・地形条件で生成する。対象IDはDescriptionの9件と一致する。元の配置起点と既存の地形適応に従い、TFCの海面Y=63に旧版由来の一律補正を加えない。

##### AC-F001-002: 元の生成頻度と地形条件の維持

Preconditions:

基準版の元Structure Setと、TFCSpells適用後の9件のStructure Set・生成タグを読み込む。気候値の異なる同じ地形分類のコンテキストを用意する。

Action:

構造物生成に使用する配置設定と有効な生成条件を確認し、対応する生成経路を呼び出す。

Expected Result:

spacing、separation、saltはDescriptionの全9行と一致し、random_spreadとweight1を維持する。同一構造物の追加Setを重複登録しない。TFCSpells独自の気温・降水量・植生密度条件を加えず、元の地形分類から定義したTFCバイオーム・タグで生成対象を決める。

##### AC-F001-003: 全16パターンと一棟単位の選択

Preconditions:

対象9構造物の全テンプレート部品と16パターンの定義を読み込む。各候補を通る決定的な入力と、単一・複数部品の構造物を用意する。

Action:

通常生成と直接配置の両経路で、構造物の生成開始から建材の変換まで実行する。各部品・付属建築・既存の基礎・対象木製設備に適用したパターンと置換後の材を確認する。

Expected Result:

主材表の16パターンすべてを実際の生成経路に適用する。2候補は各1/2、単一候補は確率1とする。一棟について一度だけ選択し、部品・チャンク・ブロック単位で再抽選しない。材種は主材表と一致し、周辺の岩石・土壌・樹種によって変わらない。

##### AC-F001-004: 生成順と再読込に対するパターンの再現性

Preconditions:

同一ワールドシード、構造物ID、開始位置、パターン定義を持つ複数の生成コンテキストを用意する。構造物は複数チャンクにまたがるものを含める。

Action:

部品とチャンクの処理順を変えて生成する。生成途中または生成後に必要な保存・再読込を行い、残りの部品の生成と読み込みを実行する。

Expected Result:

すべての経路で一棟に選ばれるパターンが同じとなる。保存・再読込や生成順による候補の再選択、異なる材の部品の混入がない。新しいシードへの変更で必ず別のパターンになることは要求しない。

##### AC-F001-005: 元の形状と加工形態の保持

Preconditions:

各対象構造物の部品について、元MODの配置処理が決める相対座標・形状と、変換前の石材・木材の種類を用意する。

Action:

全パターンのブロック置換を適用し、元の配置結果と比較する。

Expected Result:

置換対象の相対座標、部屋、通路、部品接続、元の基礎を維持する。追加の支柱・基礎・部屋・通路を作らない。原石・磨いた石・丸石・苔・ひび・石レンガ・階段・ハーフブロック・塀、木材の形状と樹皮の状態をDescriptionの規則で対応させる。明示した対応がない固有ブロックは元のままとする。

##### AC-F001-006: BlockStateと木製設備の変換

Preconditions:

向き、軸、上下、階段形状、ドアの蝶番・開閉、フェンス接続、チェスト連結、水没を含む、対象構造物で生じる有効な状態を用意する。

Action:

対応するパターンの石材・木材、チェスト、トラップチェスト、書見台、作業台、ボタン、感圧板へ変換する。

Expected Result:

同名で置換先にも有効な状態値を保持する。木製設備には規定の樹種を使用し、作業台は対応するworkbenchとなる。ダブルチェストとドアの構成を壊さず、無効な状態値を設定しない。

##### AC-F001-007: 炉3種の焚き火への置換

Preconditions:

対象構造物内に各水平方向のfurnace、blast_furnace、smokerを用意し、元設備には内容物・燃料・処理状態のデータを設定する。

Action:

構造物生成時の設備変換を適用する。

Expected Result:

3種すべてがtfc:firepitとなり、元の水平方向に対応するX軸またはZ軸を設定する。元設備のBlock Entityデータ、内容物、燃料、処理状態を引き継がず、空のTFC焚き火を配置する。

##### AC-F001-008: 保持対象設備と建材の保存データ

Preconditions:

対象構造物に、維持対象設備、設置金属ブロック、およびLootTable・LootTableSeed・名前・保持対象内容物を持つチェストを用意する。

Action:

対象構造物の置換を実行した後に保存・再読込し、ブロックとBlock Entityの型・データを確認する。

Expected Result:

大釜類、樽、金床類、鍛冶台、焚き火類、ランタン類、石切台と設置金属ブロックは規定どおり維持する。変換したチェスト等では対応するBlock Entity型を使用し、LootTable、Seed、名前、保持対象内容物を維持する。炉3種の破棄規則を他の設備へ適用しない。

##### AC-F001-009: 固有設備と攻略経路の保持

Preconditions:

対象構造物に含まれるIron’s固有設備、魔法データ、鍵、Vault、ボスへの導線、スポナーと仕掛けを含む部品を用意する。

Action:

通常の構造物生成経路へブロック置換を適用し、置換前後の固有ID・参照・データ・部品接続を確認する。

Expected Result:

TFCSpellsの置換によって、固有ブロック・Entity・召喚や鍵の参照・Vault設定・魔法データ・仕掛けの接続を失わない。依存MOD自体のボスAIや呪文計算を再実装・再試験することは要求しない。

##### AC-F001-010: 構造物生成に限定した置換

Preconditions:

対象構造物の生成対象と、その外側にプレイヤーが設置した同種のブロック・設備を用意する。

Action:

対象構造物を生成し、続けてチャンクの再読込と通常のワールド処理を行う。

Expected Result:

構造物の生成対象にだけ所定の置換を適用する。対象外のプレイヤー設置設備を変換する全世界走査や、既存ワールドの一括移行を行わない。

##### AC-F001-011: 固定パターンの建築外観

Preconditions:

F-001で生成した16パターンの代表的な外壁・屋内・木製設備を、パターンごとに識別した固定シーンへ配置する。各シーンは実際の構造物部品と変換処理から作成する。

Action:

MC PilotのE2Eシナリオで比較に必要な視点から撮影する。候補違いは同じシーンへ並べ、必要な視点だけを使用する。

Expected Result:

各構造物の外観に、次表の16パターンの主材の組合せが一貫して反映される。英字はTFCの材種識別子であり、「元の」と記載した材はIron’sの元ブロックを示す。

| 構造物 | パターンA | パターンB |
|---|---|---|
| Mountain Tower | 閃緑岩`diorite`とトウヒ`spruce`を主材とする。 | 花崗岩`granite`とマツ`pine`を主材とする。 |
| Pyromancer Tower | 流紋岩`rhyolite`とセコイア`sequoia`を主材とする。 | 玄武岩`basalt`とブラックウッド`blackwood`を主材とする。 |
| Mangrove Hut | 石灰岩`limestone`とマングローブ`mangrove`を主材とする。 | チャート`chert`とヤナギ`willow`を主材とする。 |
| Evoker Fort | 安山岩`andesite`とオーク`oak`を主材とする。 | 斑れい岩`gabbro`とブラックウッド`blackwood`を主材とする。 |
| Ice Spider Den | 閃緑岩`diorite`を主材とし、元の氷雪を維持する。 | チョーク`chalk`を主材とし、元の氷雪を維持する。 |
| Impaled Icebreaker | トウヒ`spruce`を主材とし、船体と氷の構成を維持する。 | マツ`pine`を主材とし、船体と氷の構成を維持する。 |
| Catacombs | 粘板岩`slate`とブラックウッド`blackwood`を主材とする。 | 石灰岩`limestone`とオーク`oak`を主材とする。 |
| Ancient Battleground | 玄武岩`basalt`と元のブラックストーンを主材とする。 | 単一パターンとする。 |
| Citadel | 元のブラックストーンと玄武岩`basalt`を主材とする。 | 単一パターンとする。 |

石材の加工形態、木材の形状、苔・ひびの区別を保ち、主材だけの単一ブロックへ統一しない。Ice Spider Denの氷雪、Impaled Icebreakerの船体と氷、Ancient BattlegroundとCitadelの元のブラックストーンの構成を維持する。TFCSpellsの変換に起因する部品間の材の混在、表と異なる材への誤対応がない。既存の依存MODのモデル単体を網羅的に再試験することは要求しない。

### F-002: Necromancerの自然出現対応

#### Description

**Necromancerの出現**

TFCのOverworldバイオームについて、Iron’sのNecromancerの自然出現登録を補う。元MODの一般Overworld出現対象に相当するTFCバイオームを対象とし、元の出現除外条件を維持する。元MODまたは共通タグの設定によって既に登録済みのバイオームへ重複登録しない。

| 項目 | 基準版の設定 |
|---|---|
| Entity ID | `irons_spellbooks:necromancer`を使用する。 |
| MobCategory | `MONSTER`とする。 |
| 出現weight | 18とする。 |
| 群れの最小・最大数 | ともに1とする。 |
| 配置種別 | `ON_GROUND`を使用する。 |
| 高さ判定 | `MOTION_BLOCKING_NO_LEAVES`を使用する。 |

Peacefulおよび`NO_DEFAULT_MONSTERS`対象バイオームでは自然出現を認めず、Iron’s側の暗さ・足場条件を維持する。Catacombsの構造物固有の出現設定は別に維持し、一般バイオーム用のweight18で上書きしない。基準版のCatacombs内のNecromancerはweight2、群れの数1である。

Necromancerは既存の`minecraft:undead`と、それを包含する`tfc:monsters`の分類を通じてTFCの制約に従わせる。TFCのチャンク生成器での自然出現、チャンク生成時出現、増援出現について、`enableVanillaMonsters=false`なら出現を認めない。`enableVanillaMonstersOnSurface=false`なら、Necromancerに明るさ0、地表より下、足元が`tfc:monster_spawns_on`というTFC側の条件を適用する。

これらの条件をTFCSpells独自の常時地下限定規則へ置き換えない。スポナーや構造物配置による出現まで、自然スポーン対応の名目で一括変更しない。

#### Acceptance Criteria

##### AC-F002-001: 一般バイオームの出現登録

Preconditions:

TFCのOverworldバイオームと元のNecromancer登録を読み込む。既に登録済みのバイオームと、追加対応を要するバイオームを含める。

Action:

TFCSpellsの出現登録を適用し、実際に使用するスポーンリストを確認する。

Expected Result:

対象バイオームにirons_spellbooks:necromancerをMONSTER、weight18、minCount1、maxCount1として登録する。既存登録を重複させない。ON_GROUNDとMOTION_BLOCKING_NO_LEAVES、および元の出現対象・除外条件を維持する。

##### AC-F002-002: TFCの自然出現制約への委譲

Preconditions:

TFCチャンク生成器のコンテキストで、追加登録されたNecromancerの自然出現を試す。TFCのモンスター許可設定、地表設定、明るさ、足元を変える有効な条件を用意する。

Action:

TFCSpellsの登録後に、NATURAL、CHUNK_GENERATION、REINFORCEMENTの各出現理由について、実際の出現判定と既存TFCの判定経路を実行する。

Expected Result:

Necromancerがminecraft:undeadとtfc:monstersの分類を通じてTFC側の判定を受ける。enableVanillaMonsters=falseでは自然出現しない。地表出現を無効とする設定では明るさ0、地表より下、tfc:monster_spawns_onに従う。独自の常時地下限定規則を追加せず、元のPeaceful・NO_DEFAULT_MONSTERS・暗さ・足場条件を維持する。

##### AC-F002-003: 構造物固有設定と出現理由の分離

Preconditions:

Catacombsの元のスポーン設定と、構造物配置・スポナーによるNecromancer出現経路を読み込む。

Action:

一般バイオームの出現登録を適用した後、構造物固有のスポーン設定と各出現経路を確認する。

Expected Result:

基準版Catacombsのweight2・群れ1を、一般用weight18で上書きしない。自然出現対応のために構造物配置やスポナー出現へ新しい一括制限を加えない。

### F-003: 構造物のLootTable報酬のTFC変換

#### Description

**戦利品の適用範囲と区分**

**対象となる報酬**

対象構造物のチェスト、樽、装飾壺、Bone Vault、Citadel Vault、試練スポナーがLootTableから生成する報酬を変換する。魔法の本棚・壁などのブロックドロップ、敵のドロップ、他MOD・バニラ構造物への追加戦利品は対象外とする。

LootTableを通さず容器へ固定配置されたItemStackの一括変換は行わない。額縁と防具立ての展示装備は、後述の別規則で変換する。元MODの特殊報酬、鍵、呪文スクロール、魔法素材は、明示した変換対象でない限り維持する。

**構造物別の区分**

区分は戦利品変換の金属候補を選ぶための固定値である。実行時の敵数、難易度、攻略済みか否かによって切り替えない。

| 構造物・報酬経路 | 区分 |
|---|---|
| Mountain Tower | `ordinary`とする。 |
| Mangrove Hut | `ordinary`とする。 |
| Pyromancer Tower | `ordinary`とする。 |
| Impaled Icebreaker | `ordinary`とする。 |
| Ancient Battleground | `ordinary`とする。 |
| Evoker Fort | `dangerous`とする。 |
| Ice Spider Den | `dangerous`とする。 |
| CatacombsのVault・共有テーブル以外の対象報酬 | `dangerous`とする。 |
| CitadelのVault・共有テーブル以外の対象報酬 | `dangerous`とする。 |
| Bone Vaultの報酬 | `lategame`とする。 |
| Citadel Vaultの報酬 | `lategame`とする。 |

分類の基本は、多数の敵またはボス級の強敵を伴う構造物をdangerous、その他をordinaryとすることである。Ancient Battlegroundはordinaryとして固定する。lategameは上表の2種類のVault報酬に限定し、他の構造物や報酬へ自動的に拡張しない。

**VaultのLootTable**

| Vault | 元MODのLootTable ID | 区分 |
|---|---|---|
| Bone Vault | `irons_spellbooks:chests/catacombs/dead_king_vault` | `lategame`とする。 |
| Citadel Vault | `irons_spellbooks:chests/citadel/citadel_vault` | `lategame`とする。 |

この2つのLootTableは、元MODでも通常のチェスト用テーブルとは分離されている。専用IDに対するlategameの割当を、所属構造物のdangerousより優先する。Vaultの周囲にあるチェストや展示装備へlategameを適用しない。

共有テーブルの直接抽選には固定の区分を使う。参照元がdangerous以上だけの共有テーブルはdangerousとし、ordinaryの参照元を含む場合はordinaryとする。基準版では `irons_spellbooks:chests/component_storage`、`irons_spellbooks:chests/filler_storage_loot`、`irons_spellbooks:chests/generic_magic_treasure`、`irons_spellbooks:spawners/ancient_battleground/ominous_projectiles` の4件すべてにordinaryの参照元がある。

**金属候補**

以下の英字は出力IDに使用する金属識別子である。候補は各欄の集合内で等確率とする。

| 区分 | 通常インゴット・ダブルインゴット | 道具・武器・防具・加工途中品 |
|---|---|---|
| ordinary | `copper`、`bronze`、`bismuth_bronze`、`black_bronze`、`wrought_iron`を各1/5とする。 | `copper`、`bronze`、`bismuth_bronze`、`black_bronze`を各1/4とする。 |
| dangerous | `wrought_iron`、`steel`を各1/2とする。 | `wrought_iron`を使用する。 |
| lategame | `steel`、`black_steel`を各1/2とする。 | `steel`を使用する。 |

`copper`は銅、`bronze`は青銅、`bismuth_bronze`はビスマス青銅、`black_bronze`は黒青銅、`wrought_iron`は錬鉄、`steel`は鋼、`black_steel`は黒鋼を指す。赤鋼`red_steel`と青鋼`blue_steel`は候補に含めない。黒鋼は通常の装備や加工途中品の抽選候補に含めない。呪文付きネザライト剣の固定置換には黒鋼を使用する。

**戦利品変換の共通処理**

元LootTableのJSONを上書き・複製せず、元の抽選を完了した後のItemStackをNeoForgeのGlobal Loot Modifierで変換する。以下ではGlobal Loot ModifierをGLMと略記する。

元の`pool`、`rolls`、`bonus_rolls`、`weight`、`quality`、`conditions`、空entry、`functions`による抽選を維持する。報酬の存在確率や個数を増やす独自poolを追加しない。元MOD固有の報酬を独自の抽選表で作り直さない。

一つの元ItemStackについて、置換先の種類、金属、形状、加工状態を一度決定し、その選択をスタック内の全個数へ適用する。元の合計個数を維持し、最大スタック数を超える場合だけ同じ置換先の複数スタックへ分割する。例えばlategameの金インゴット5個は、鋼インゴット5個または黒鋼インゴット5個へ変換し、5個を個別抽選して混在させない。

置換対象外、対応する置換先が存在しないもの、置換先と元アイテムが同じものは、元スタックを保持する。元アイテムの用途、装備部位、区分が不明な場合も推測で変換しない。

対象40件のLootTableごとにデータ生成でGLMを作成し、`neoforge:loot_table_id` で対象IDを指定する。各定義に `profile` と、そのテーブルのエンチャント関数がある場合は `enchantments` を持たせる。構造物名やテーブル名の文字列だけで、すべてのLootTableを広く変換する処理は使用しない。同じ抽選結果を複数回変換しない。

構造物専用テーブルが抽選の起点となる場合、内部で参照する共有テーブルの結果にも起点の区分を適用する。Bone Vaultから呼び出された共有テーブルの結果はlategameとなるが、同じ共有テーブルをordinaryの構造物から呼び出した結果はordinaryとなる。共有テーブルを直接抽選した場合は、そのテーブル自身のordinaryを使う。

`getRandomItemsRaw`などで生成された結果でも、親テーブルのGLM入力に合流する場合は、その親の抽選結果として処理する。GLMを一度も通らず、親のGLM入力にも合流しない報酬生成経路は、この変換の対象外とする。Iron’sの追加戦利品処理と併用する際は、対象の最終出力が一度だけ変換される処理順を使用する。

**資源の変換**

この節の入力IDは列挙したものに限定する。MOD固有の素材や、似た名前のアイテムを同じ分類へ自動追加しない。

**宝石**

`minecraft:diamond`、`minecraft:emerald`、`minecraft:lapis_lazuli`、`minecraft:amethyst_shard`は、次の9候補から各1/9で選択する。元の宝石種には固定しない。

| 出力ID | 宝石 |
|---|---|
| `tfc:gem/amethyst` | アメジストとする。 |
| `tfc:gem/diamond` | ダイヤモンドとする。 |
| `tfc:gem/emerald` | エメラルドとする。 |
| `tfc:gem/lapis_lazuli` | ラピスラズリとする。 |
| `tfc:gem/opal` | オパールとする。 |
| `tfc:gem/pyrite` | 黄鉄鉱とする。 |
| `tfc:gem/ruby` | ルビーとする。 |
| `tfc:gem/sapphire` | サファイアとする。 |
| `tfc:gem/topaz` | トパーズとする。 |

**金属と鉱石**

表中の`<metal>`は、構造物・報酬経路の区分に対応する汎用インゴット候補から選択する。

| 入力ID | 出力 |
|---|---|
| `minecraft:iron_ingot`、`minecraft:gold_ingot`、`minecraft:copper_ingot` | `tfc:metal/ingot/<metal>`へ変換する。 |
| `minecraft:iron_block`、`minecraft:gold_block`、`minecraft:copper_block` | `tfc:metal/double_ingot/<metal>`へ変換する。 |
| `minecraft:iron_nugget` | `tfc:ore/small_hematite`、`tfc:ore/small_magnetite`、`tfc:ore/small_limonite`から各1/3で選択する。 |
| `minecraft:raw_iron` | `tfc:ore/rich_hematite`、`tfc:ore/rich_magnetite`、`tfc:ore/rich_limonite`から各1/3で選択する。 |
| `minecraft:gold_nugget` | `tfc:ore/small_native_gold`へ固定置換する。 |
| `minecraft:chain` | `tfc:metal/chain/wrought_iron`へ固定置換する。 |

金属ブロックの報酬1個はダブルインゴット1個へ変換する。インゴット9個へ分解しない。この規則を、ワールドへ設置された金属ブロックに適用しない。

黒鋼の通常インゴットとダブルインゴットは、lategameの該当報酬が抽選された場合の置換候補である。Vaultへ黒鋼専用の新しい抽選枠を追加しない。

棒・板へ分類する入力IDは0.2.0では追加しない。インゴットの候補へ棒・板・ナゲット・粉を混在させない。`minecraft:raw_gold`、ネザライトインゴット、ネザライトの欠片、古代の残骸など、この表にないアイテムは保持する。

**石炭類**

`minecraft:coal`と`minecraft:charcoal`は、以下から各1/4で選択する。

| 出力ID | 扱い |
|---|---|
| `minecraft:charcoal` | 木炭を出力する。 |
| `tfc:ore/bituminous_coal` | 瀝青炭を出力する。 |
| `tfc:ore/lignite` | 褐炭を出力する。 |
| `tfc:ore/graphite` | 黒鉛鉱石を出力する。 |

黒鉛粉末`tfc:powder/graphite`は使用しない。入力が木炭で出力にも木炭が選ばれた場合は、元スタックを保持する。

**その他の資材**

`minecraft:crying_obsidian`と`minecraft:quartz`は、以下から各1/7で選択する。

| 出力ID | 資材 |
|---|---|
| `tfc:powder/flux` | 融剤を出力する。 |
| `minecraft:glass` | ガラスを出力する。 |
| `minecraft:glass_pane` | 板ガラスを出力する。 |
| `tfc:kaolin_clay` | カオリン粘土を出力する。 |
| `tfc:powder/wood_ash` | 木灰を出力する。 |
| `tfc:powder/saltpeter` | 硝石粉を出力する。 |
| `tfc:powder/sylvite` | カリ岩塩粉を出力する。 |

これらを独立した追加報酬として出力しない。石炭類をこの候補群に混ぜない。バニラ宝石や泣く黒曜石が魔法の製作に必要であることを理由に、本文にない保持例外を追加しない。

**食品と種子の変換**

**食品**

食品は金属区分による再抽選を行わず、同じ種類・調理状態のTFC食品へ固定置換する。

| 入力ID | 出力ID |
|---|---|
| `minecraft:porkchop` | `tfc:food/pork` |
| `minecraft:cooked_porkchop` | `tfc:food/cooked_pork` |
| `minecraft:beef` | `tfc:food/beef` |
| `minecraft:cooked_beef` | `tfc:food/cooked_beef` |
| `minecraft:chicken` | `tfc:food/chicken` |
| `minecraft:cooked_chicken` | `tfc:food/cooked_chicken` |
| `minecraft:mutton` | `tfc:food/mutton` |
| `minecraft:cooked_mutton` | `tfc:food/cooked_mutton` |
| `minecraft:rabbit` | `tfc:food/rabbit` |
| `minecraft:cooked_rabbit` | `tfc:food/cooked_rabbit` |
| `minecraft:cod` | `tfc:food/cod` |
| `minecraft:cooked_cod` | `tfc:food/cooked_cod` |
| `minecraft:salmon` | `tfc:food/salmon` |
| `minecraft:cooked_salmon` | `tfc:food/cooked_salmon` |
| `minecraft:apple` | `tfc:food/red_apple` |
| `minecraft:melon_slice` | `tfc:food/melon_slice` |
| `minecraft:carrot` | `tfc:food/carrot` |
| `minecraft:potato` | `tfc:food/potato` |
| `minecraft:baked_potato` | `tfc:food/baked_potato` |
| `minecraft:beetroot` | `tfc:food/beet` |
| `minecraft:bread` | `tfc:food/wheat_bread` |
| `minecraft:wheat` | `tfc:food/wheat` |
| `minecraft:dried_kelp` | `tfc:food/dried_kelp` |

置換先は新しいTFC食品として生成し、個数を維持する。腐敗・栄養に関するComponentは置換先の既定状態を使用する。元食品から未対応のComponentを複製しない。

`minecraft:golden_carrot`、`minecraft:golden_apple`、`minecraft:enchanted_golden_apple`は保持する。この戦利品変換は、Gluttonyなどの呪文・効果とTFC食品の機能互換を修正する処理ではない。

**種子**

| 入力ID | 出力ID |
|---|---|
| `minecraft:wheat_seeds` | `tfc:seeds/wheat` |
| `minecraft:beetroot_seeds` | `tfc:seeds/beet` |
| `minecraft:pumpkin_seeds` | `tfc:seeds/pumpkin` |
| `minecraft:melon_seeds` | `tfc:seeds/melon` |

種子は栽培用途を維持し、食品・宝石・金属へ振り替えない。`minecraft:nether_wart`と、明示した対応先がない植物・地表ブロックは保持する。

**道具と防具の変換**

**入力の分類**

対象は実在するバニラの道具・武器・防具IDに限定する。道具の素材は`wooden`、`stone`、`golden`、`iron`、`diamond`、`netherite`とする。防具の素材は`leather`、`chainmail`、`golden`、`iron`、`diamond`、`netherite`とする。

カメの甲羅などの特殊装備やIron’s固有装備を、ID末尾が似ているという理由だけで変換しない。ハサミ、盾、釣竿、および鉄・金・ダイヤモンドの馬鎧は、下表に従って扱う。革の馬鎧は変換対象に追加しない。

**加工状態と形状**

加工途中品が存在する種類では、加工途中品全体を2/3、完成品全体を1/3で選択する。その分岐内の形状は等確率とし、金属は該当区分の装備用候補から等確率で選択する。出力IDは`tfc:metal/<形状>/<metal>`とする。

| 入力の種類 | 加工途中品の形状 | 完成品の形状 |
|---|---|---|
| ツルハシ | `pickaxe_head`、`propick_head`を使用する。 | `pickaxe`、`propick`を使用する。 |
| 斧 | `axe_head`、`saw_blade`を使用する。 | `axe`、`saw`を使用する。 |
| クワ | `hoe_head`、`scythe_blade`を使用する。 | `hoe`、`scythe`を使用する。 |
| 剣 | `sword_blade`、`javelin_head`、`mace_head`を使用する。 | `sword`、`javelin`、`mace`を使用する。 |
| シャベル | `shovel_head`を使用する。 | `shovel`を使用する。 |
| ヘルメット | `unfinished_helmet`を使用する。 | `helmet`を使用する。 |
| チェストプレート | `unfinished_chestplate`を使用する。 | `chestplate`を使用する。 |
| レギンス | `unfinished_greaves`を使用する。 | `greaves`を使用する。 |
| ブーツ | `unfinished_boots`を使用する。 | `boots`を使用する。 |
| ハサミ | 加工途中品を使用しない。 | `shears`を使用する。 |
| 盾 | 加工途中品を使用しない。 | `shield`を使用する。 |
| 鉄・金・ダイヤモンドの馬鎧 | 加工途中品を使用しない。 | `horse_armor`を使用する。 |
| `minecraft:fishing_rod` | 加工途中品を使用しない。 | `fishing_rod`を使用する。 |

ツルハシ・斧・クワでは、途中品の各形状が1/3、完成品の各形状が1/6となる。剣では、途中品の各形状が2/9、完成品の各形状が1/9となる。シャベルと各防具部位では、途中品2/3・完成品1/3となる。複数の金属候補がある場合は、この形状確率に金属の選択確率を掛ける。

`minecraft:bow`と`minecraft:crossbow`は元アイテムを保持する。弓とクロスボウを相互に置換しない。ナイフへ分類する入力IDは追加せず、他の道具からナイフを出力しない。

Componentとエンチャントの処理には、Global Requirementsの同名節を適用する。額縁・防具立ての完成品限定処理はF-004で実装する。

**呪文付き剣の固定置換**

対象LootTableから出た鉄剣・ダイヤ剣・ネザライト剣で、`irons_spellbooks:spell_container` に呪文が入っている場合は、それぞれ `tfc:metal/sword/wrought_iron`・`tfc:metal/sword/steel`・`tfc:metal/sword/black_steel` へ固定置換する。報酬区分による金属・形状の抽選は省き、既存の呪文 Component と個数を維持する。通常エンチャントには元の関数による完成品の再抽選と出自不明時の保護を適用する。他の未対応 Component が付いている場合は元スタックを保持する。

#### Acceptance Criteria

##### AC-F003-001: 対象となる容器と報酬経路

Preconditions:

対象構造物のチェスト、樽、装飾壺、Bone Vault、Citadel Vault、試練スポナーについて、実際のLootTable参照と出力経路を読み込む。

Action:

各経路から、明示した変換対象とIron’s固有報酬を含む抽選結果を生成する。

Expected Result:

GLMを経由する対象報酬だけに規定の変換を適用する。鍵、魔法素材、スクロールなどの非対象報酬を維持する。容器に固定配置されたItemStackや、名前にchests/を含むだけの対象外ブロックドロップを無条件に変換しない。

##### AC-F003-002: 構造物別区分と2種類のVault

Preconditions:

Descriptionの9構造物と2種類のVaultについて、同じ変換対象スタックを出力する経路を用意する。

Action:

各経路の報酬を生成し、適用された金属候補と専用LootTableの割当を確認する。

Expected Result:

ordinary5構造物、dangerous4構造物の割当が全件一致し、Ancient Battlegroundはordinaryとなる。dead_king_vaultとcitadel_vaultの専用IDだけにlategameを適用する。CatacombsとCitadelの構造物専用報酬はdangerous、共有4件の直接抽選はordinaryとし、敵数・難易度・攻略状況で切り替えない。

##### AC-F003-003: 元の抽選と個数の保持

Preconditions:

元LootTableの重み、条件、空entry、set_count、固有報酬を含む実際の抽選結果を用意し、変換前後を比較する。複数個の元スタックと、置換先の最大スタック数を超える個数を含める。

Action:

元の抽選を先に完了させ、TFCSpellsのGLMによる変換を実行する。

Expected Result:

元JSONの上書き・複製や追加poolを使用せず、元の抽選構造と固有報酬の存在を維持する。元スタックごとに一度だけ種類・形状・金属・加工状態を決め、合計個数を維持する。最大数超過時だけ同種スタックへ分割する。ordinaryの鉄インゴット10個を個別の10回抽選に分解しない。

##### AC-F003-004: 宝石と汎用金属の全候補

Preconditions:

宝石4入力、インゴット3入力、金属ブロック3入力を、ordinary・dangerous・lategameの各報酬経路から生成する。候補・確率を確認する決定的な乱数入力を用意する。

Action:

各入力へ資源変換を適用し、出力ID、個数、候補集合、選択確率を確認する。

Expected Result:

宝石は記載の9種を各1/9で選ぶ。インゴットとダブルインゴットは各区分の汎用金属候補と確率に従う。金属ブロック1個はダブルインゴット1個であり、9個へ分解しない。lategameの金インゴット5個は鋼5個または黒鋼5個となる。赤鋼・青鋼や別形態を混ぜず、黒鋼の追加報酬枠を作らない。

##### AC-F003-005: 鉱石と石炭類とその他資材

Preconditions:

鉄・金ナゲット、生鉄、chain、松明、coal、charcoal、crying_obsidian、quartzを対象報酬として用意する。

Action:

Descriptionに記載した全分岐へ変換を適用する。

Expected Result:

鉄ナゲットは小鉱石3種を各1/3、生鉄は高品位鉄鉱石3種を各1/3とする。金ナゲット、chain、松明は固定出力となる。石炭類は4候補を各1/4、その他資材は7候補を各1/7とする。黒鉛はtfc:ore/graphiteとし、黒鉛粉末や別カテゴリの候補を混ぜない。独立した追加報酬を作らない。

##### AC-F003-006: 食品23件と種子4件の固定変換

Preconditions:

Descriptionの食品23件、種子4件、および保持対象の金系食品・nether_wartを複数の報酬区分で用意する。

Action:

各スタックへ変換を適用し、出力ID、個数、食品Componentを確認する。

Expected Result:

全件が表の対応IDへ固定変換され、個数・食品の種類・調理状態・種子の用途を維持する。食品は新しいTFC食品の既定Componentを使用し、未対応Componentを複製しない。金属区分によって食品や種子を再抽選せず、金系食品とnether_wartを保持する。

##### AC-F003-007: 装備の種類と加工状態の全分岐

Preconditions:

規定のバニラ素材によるツルハシ・斧・クワ・剣・シャベル・各防具部位、ハサミ・盾・釣竿・指定馬鎧を各区分で用意する。特殊Componentを持たず、エンチャントの保護判定に該当しないものを使用する。

Action:

装備の変換を実行し、全候補・形状・金属・加工状態の確率を確認する。

Expected Result:

Descriptionの全種類の対応表を満たす。途中品がある種類は途中品全体2/3・完成品全体1/3、分岐内は等確率、金属候補も該当区分の等確率とする。レギンスの途中品はunfinished_greavesとなる。途中品のないハサミ・盾・釣竿・指定馬鎧は完成品だけとし、通常の装備抽選からは黒鋼装備を出力しない。

##### AC-F003-008: 特殊装備と未定義アイテムの保持

Preconditions:

カメの甲羅、革の馬鎧、弓、クロスボウ、Iron’s固有装備・素材、未定義アイテム、raw_gold、骨粉、ネザライト系素材を対象報酬経路に用意する。

Action:

通常の保護判定と変換規則を実行する。

Expected Result:

明示的な入力分類に該当しないものを元のItemStackのまま保持する。弓とクロスボウを相互変換せず、ナイフの入力分類や棒・板の推測分類を追加しない。Ice and Fire専用規則を適用しない。

##### AC-F003-009: Componentの保護と既定性能

Preconditions:

通常のバニラ装備、意味を維持する名前・Loreを持つ完成品への変換対象、Iron’sの呪文付き剣、未対応の特殊Componentを持つスタックを用意する。

Action:

各スタックへ変換を適用し、置換後のComponentを確認する。

Expected Result:

変換時のdamage・attribute・tool性能は置換先の既定値を使用する。名前・Loreは意味を維持する完成品に限り引き継ぐ。対象の呪文付き剣は固定先で呪文 Component を維持し、保存後も Iron’s の詠唱候補になる。未対応特殊Componentを持つ場合は元スタック全体を保持する。

##### AC-F003-010: エンチャントの出自と再抽選

Preconditions:

元entryのエンチャント生成条件を特定した装備と、同じ元IDに複数の条件があり出自を特定しない装備を用意する。途中品と完成品の双方の変換分岐を使用する。

Action:

エンチャント済み装備への保護判定と変換を実行する。

Expected Result:

出自を特定した完成品は元のレベル・条件で再抽選し、元一覧の単純コピーや一律レベル化を行わない。途中品にはENCHANTMENTSとSTORED_ENCHANTMENTSを付与しない。出自不明の装備は途中品化も含めて変換せず、元スタックを保持する。

##### AC-F003-011: 共有テーブルとRaw経路の起点

Preconditions:

ordinaryの親テーブルとVault専用テーブルが同じ共有テーブルを参照する経路を用意する。Raw出力が親GLMへ合流する経路と、GLMを一度も経由しない経路を区別する。

Action:

それぞれの起点から報酬を生成する。

Expected Result:

共有テーブルの結果には起点の区分を適用し、Vault由来だけがlategameとなる。Raw出力が親GLMへ合流する場合は親の結果として扱い、GLMへ合流しない経路は対象外とする。共有4件の直接抽選は報酬位置に関係なくordinaryとする。

##### AC-F003-012: 追加戦利品と二重変換の防止

Preconditions:

Iron’sの追加戦利品処理や他のGLMと組み合わさる対象報酬を用意し、元スタックと追加スタックの出自を追跡する。

Action:

実際のGLM処理順で最終報酬を生成する。

Expected Result:

対象の最終出力に必要な変換が一度だけ適用される。同じスタックを親子の経路や複数のGLMで重複変換せず、すでに変換されたTFC報酬を再び別候補へ変えない。対象外の追加報酬は保持する。

##### AC-F003-013: 対象外の構造物とドロップへの非適用

Preconditions:

バニラまたは他MODの構造物へのIron’s追加loot、敵ドロップ、魔法の本棚・壁のドロップ、固定配置の容器内容物、および通常の対象報酬を用意する。

Action:

それぞれの生成・ドロップ経路を実行する。

Expected Result:

通常の対象報酬だけを変換する。外部構造物にIron’sのアイテムが混ざること、テーブル名にchests/が含まれることだけを根拠に対象を拡張しない。固定配置の容器内容物をLootTable抽選結果として扱わない。

### F-004: 展示装備のTFC完成品への置換

#### Description

**対象と変換規則**

対象構造物に初期配置された額縁・防具立ての変換対象装備には、完成品の候補だけを使用する。加工途中品の分岐は行わない。同じ種類に完成品候補が複数ある場合は、候補間で等確率に選択する。例えば剣は、剣・投槍・メイスから各1/3で選択する。

金属は所属構造物の装備用候補に従う。Ancient Battlegroundの展示装備はordinary、CatacombsとCitadelの展示装備はdangerousとする。Vaultの近くに配置されていてもlategameへ変更しない。

完成品限定は展示装備の規則であり、Vaultが排出する装備には通常の途中品2/3・完成品1/3を適用する。未対応の特殊データを持つ展示装備は、後述の保護規則に従って元のまま保持する。敵の装備・敵ドロップを展示装備として一括変換しない。

変換対象のバニラ素材、種類別の完成品候補、金属候補は、F-003の表をそのまま使用する。Componentとエンチャントの保護はGlobal Requirementsを適用する。実装はF-001の構造物生成時処理およびF-003の変換規則に依存する。

#### Acceptance Criteria

##### AC-F004-001: 展示装備の完成品限定

Preconditions:

対象構造物の額縁・防具立てに、変換対象のバニラ装備を初期配置する。完成品候補が複数ある種類と各防具部位を含める。

Action:

構造物生成時の展示装備変換を適用し、Entityが保持する装備スタックを確認する。

Expected Result:

変換後はF-003の対応表の完成品だけとなり、途中品分岐を使用しない。種類内の完成品候補は等確率とし、剣は剣・投槍・メイスを各1/3で選ぶ。額縁・防具立ての位置・向き・保持スロットを維持する。

##### AC-F004-002: 所属構造物の装備金属

Preconditions:

ordinaryとdangerousの各構造物に展示装備を用意する。Ancient Battleground、Catacombs、Citadel、およびVault付近の展示装備を含める。

Action:

展示装備の変換を実行し、金属候補を確認する。

Expected Result:

所属構造物の装備用金属を使用する。Ancient Battlegroundはordinaryの4候補、CatacombsとCitadelは錬鉄となる。Vault付近でも展示装備を鋼へ変更しない。Vaultから排出される装備はF-003のlategameと通常の途中品分岐を使用する。

##### AC-F004-003: 展示装備の特殊データ保護

Preconditions:

Iron’s固有装備、未対応特殊Component、出自不明のエンチャントを持つ展示装備と、変換対象の通常装備を用意する。

Action:

構造物生成時の展示装備変換を実行する。

Expected Result:

Global Requirementsの保護規則に該当する展示装備は元スタック全体を保持する。通常の変換対象だけをTFC完成品へ置換し、特殊データを削除して変換しない。

##### AC-F004-004: 初期配置への限定と保存

Preconditions:

対象構造物の初期配置の額縁・防具立て、プレイヤーが後から置いた展示装備、敵の装備を用意する。

Action:

構造物の生成処理を実行した後、生成済みEntityを保存・再読込する。

Expected Result:

初期配置の変換対象だけを置換し、保存・再読込で同じ装備を再抽選しない。プレイヤー配置装備や敵の装備・ドロップをこの処理で一括変換しない。

## Global Requirements

### Componentとエンチャント

ItemStackに付随するComponentについては、置換先の既定性能を使用する。元装備のdamage、属性、道具性能などを無条件にコピーしない。カスタム名とLoreは、置換後の完成品でも意味が維持される場合に限って引き継ぐ。

未対応の特殊Componentを含む場合は、元スタック全体を保持する。呪文 Component の移植はF-003の呪文付き剣の固定置換に適用する。通常のバニラ耐久値や既知のエンチャント処理は、以下の個別規則で扱う。

加工途中品にはエンチャントを付与しない。`ENCHANTMENTS`と`STORED_ENCHANTMENTS`を加工途中品へ移植しない。

元entryの`enchant_with_levels`などの生成条件は、データ生成時に依存ModのLootTableから抽出してテーブルIDとアイテムIDごとにGLMへ記録する。関数を一意に特定できる場合は、完成品への置換後に元のLootContextで関数を実行する。置換先でエンチャントが付かない場合は、その結果を採用する。

同じ元アイテムに異なるエンチャント関数が設定されている場合や、元の関数を特定できない場合は、そのエンチャント済み装備を保持する。

処理順は、報酬経路と区分の特定、特殊報酬・未対応Component・出自不明エンチャントの保護、明示的な固定置換、装備分類による変換、資源分類による変換、対象外スタックの保持とする。食品・種子の固定置換にも同じ保護判定を先に適用する。

### 実装データと処理の分担

構造物の生成条件、固定パターン、元ブロックと置換先の対応、LootTableと区分の対応、明示的な除外を、それぞれ識別したデータとして管理する。主材・形態規則から展開する個別ブロックIDや、地形分類から展開する個別バイオームIDは実装データに収録し、配布物に含める。

対象構造物のテンプレートと生成経路を検査し、置換対象の通常ブロック、Block Entity、額縁、防具立て、LootTable参照、スポナー報酬を取りこぼさない。部品のランダム選択がある場合は、出現するすべての部品について同じ規則を適用する。

LootTableの登録は、専用テーブル、共有テーブル、Vault専用テーブル、対象外のドロップ経路を区別する。例えば名前に`chests/`を含むという理由だけで、魔法の本棚や壁のブロックドロップを変換対象へ追加しない。共有テーブルの直接抽選は参照元にかかわらず登録したIDと固定区分で扱う。外部構造物でも参照される`component_storage`の基準版出力はIron’s固有アイテムであり、既存の変換ルールでは保持する。

YUNG’s Better TFCを併用する場合も、それぞれが担当する構造物と報酬経路に限定して処理する。同じ元スタックへの二重変換を防ぐ。全世界のアイテム・ブロック・スポーン規則を一括置換する実装を使用しない。

パターン選択のハッシュ方式、内部クラス構成、保存形式などの技術詳細は、本文の決定性・適用範囲・保存データ保持・受入条件を満たす範囲で選定する。これらの選定によって新しいゲーム進行条件や設定必須項目を追加しない。

### 共通の受入条件

以下を0.2.0の実装に対する受入条件とする。条件の記載は実行結果を表すものではなく、配布前の検証で満たすべき要件を表す。

| 対象 | 合格条件 |
|---|---|
| クライアントとサーバー | 必須依存を導入した対応版の組合せで、クライアントと専用サーバーが起動する。 |
| 対象範囲 | 9構造物に対応し、Priest Houseの生成対応を追加しない。 |
| 生成先 | Overworldの7構造物、NetherのAncient BattlegroundとCitadelを、それぞれ規定の次元に生成する。 |
| 生成条件 | 対象地形に対応するTFCバイオームで生成し、独自の気温・降水量・植生条件を追加しない。 |
| 生成頻度 | 元のStructure Setの設定を維持し、二重登録による頻度増加を生じない。 |
| 全パターン | 16パターンすべてについて、自然生成と直接配置を確認する。 |
| パターン選択 | 2候補は等確率、単一候補は常にその候補となる。一つの構造物に意図しないパターン混在を生じない。 |
| 再現性 | 同一のワールドシード・構造物ID・開始位置・定義で、チャンク生成順と保存・再読込によって選択結果を変えない。 |
| 形状 | 元の部品配置と形状を維持し、TFCSpells独自の支柱・基礎・部屋・通路を追加しない。 |
| ブロック状態 | 向き、接続、上下、軸、ドア、チェスト連結、水没などの状態が置換後も正しい。 |
| 構造物の機能 | 置換に起因するボス戦、鍵、Vault、交易、呪文設備、仕掛けの破損を生じない。 |
| 設備データ | 保持対象のLootTable、Seed、名前、内容物、魔法データを保持する。炉3種から焚き火への置換だけは、規定に従って元設備データを破棄する。 |
| Necromancer | 一般出現のweight18・群れ1を重複登録せず、TFCの設定による許可・拒否を維持する。Catacombs固有の出現設定を上書きしない。 |
| 抽選の維持 | 元の抽選構造、空報酬、合計個数、MOD固有報酬を維持し、追加poolと二重変換を生じない。 |
| 候補と確率 | 本文の資源候補、金属候補、加工状態、形状の確率と一致する。元スタック内の各個数を別抽選しない。 |
| スタック分割 | 最大スタック数を超える場合だけ同じ置換先へ分割し、合計個数を維持する。 |
| Vault区分 | 2種類のVaultだけにlategameを適用する。CatacombsとCitadelの構造物専用報酬・展示装備はdangerousとする。 |
| 共有テーブル | 共有4件の直接抽選はordinaryとし、親のGLMに合流した結果は親の区分を適用する。 |
| 展示装備 | 変換対象の額縁・防具立て装備は完成品だけとなり、所属構造物の金属候補に従う。 |
| エンチャントと特殊データ | 未対応データと出自不明のエンチャント装備を保持する。途中品へエンチャントを移植しない。完成品の再抽選は元条件に従う。 |
| 食品・種子 | 本文のID対応と個数を維持し、食品は置換先のTFC Componentで生成する。 |
| 範囲外への影響 | 対象外構造物、敵ドロップ、対象外ブロックドロップ、プレイヤー設置設備を変換しない。 |
| 後続版への対応 | 依存MOD更新時に、対象構造物、部品、ブロック、LootTable、素材、出現登録、注入先の差分を確認する。 |

検証用の具体例として、ordinaryの鉄インゴット10個は候補金属1種類のインゴット10個へ変換する。lategameの金インゴット5個は鋼5個または黒鋼5個へ変換する。lategameの鉄ブロック2個は鋼または黒鋼のダブルインゴット2個へ変換する。同じ鉄ブロックが構造物の建材として設置されている場合は、元のブロックを維持する。

Catacombsの展示用の剣は、錬鉄の剣・投槍・メイスのいずれかの完成品へ変換する。Bone Vaultから出た変換対象の剣は、鋼の途中品・完成品を通常の確率で選択する。これらの例には特殊データによる保護対象でない元スタックを使用する。

### harnessの仕様と実行契約

本プロジェクトは[modding-harness](https://github.com/lau-mods/modding-harness/tree/c1512e57b5c9cc044f591324377d74beced67614)のcommit `c1512e57b5c9cc044f591324377d74beced67614`と、その[PROJECT.mdテンプレート](https://github.com/lau-mods/modding-harness/blob/c1512e57b5c9cc044f591324377d74beced67614/templates/PROJECT.md)を基準とする。このファイルをプロジェクトルートの `PROJECT.md` として配置する。過去の会話、回答番号、外部の仕様ページを読むことを実装の前提としない。製品仕様は本文で完結し、外部リンクは元コードと根拠の確認に使用する。

実装担当エージェントは、最初に既存リポジトリの構成、依存定義、対象版の配布物、本文に示した元MODのコードとデータを確認する。既存コードの参照先は[TFC-spells](https://github.com/lau-mods/TFC-spells)とする。0.1.xの処理と本書が異なる場合は本書を適用する。0.1.xの地形依存パレット、生成バイオーム一覧、全体的な高度補正、不要となった変換処理を根拠なく継承しない。

harnessの計画では、各Featureを一つのmilestoneへ割り当て、そのFeatureに属する全ACを同じmilestoneで完了させる。Featureを複数のmilestoneへ分割しない。実装を共有するFeatureは同じmilestoneへまとめてよい。F-004はF-001の構造物初期配置処理とF-003の装備分類・金属・Component保護規則を使用するため、それらの完了を前提とする。F-002は共通のMOD登録を除き独立した機能とする。F-003の起点識別などがF-001の実装を使用する場合は、その依存も計画の `dependsOn` に明示する。並行作業で他milestoneのクラス・登録・リソースを使用する場合も同様とする。

すべてのACを `tests/acceptance.json` に登録する。ゲーム内の状態とロジックは対象版のMinecraft/NeoForge GameTestで検証し、各テストは対応ACのPreconditionsを用意し、Actionを実行し、Expected Resultをassertする。一つのACに複数のtestcaseを割り当ててよい。登録内容は `gameTests` の `acId`、プロジェクト相対のJUnit XML `report`、`classname`、`name` と一致させる。XMLにtestcaseが実在し、failure・error・skippedがない場合に合格とする。

描画を扱うAC-F001-011はMC PilotのE2Eで検証する。シナリオを `tests/e2e/` に置き、`tests/acceptance.json` の `e2e` へ `acId` と `scenario` を登録する。シナリオは `HARNESS_E2E_LIB` のAPIを使用してシーンの準備、カメラ設定、スクリーンショット取得を行い、harnessにビルド・配備・サーバーとクライアントの起動停止を委ねる。同一ACの材・向き・候補違いは同じシーンへ並べ、ACの確認に必要な視点だけを撮影する。各対象ACに少なくとも1枚を対応させ、不要な画像を残さない。

harnessの標準E2Eは新規のスーパーフラット環境を使用し、モンスターの自然出現を無効にする。この環境だけでは、TFCの自然地形生成と自然出現制約を検証したことにならない。F-001の生成判定とF-002の出現判定には、実際のTFCチャンク生成器・バイオーム・設定を用いるGameTest側の検証コンテキストを用意する。単に分類用の内部関数を呼ぶだけで、実際の生成・登録経路の検証を代替しない。E2Eの固定シーンは建材の表示確認に使用する。

確率の検証は候補集合と各分岐の重みを確認し、決定的な乱数入力によって全分岐を通す。少数回の偶然の出力だけで等確率と判定しない。保護・非適用・再読込の確認は、このMODが変更する境界の検証として行う。Minecraft、NeoForge、依存MODが既に保証する一般動作を再実装したり、全アイテム・全モデル・全ボスAIについて無関係なテストを追加したりしない。

各milestoneの完了は、対象ACの実装、harnessのコンパイル・ビルド・コードレビュー・GameTest・必要なE2E、および指摘の解消によって判定する。全Featureと関連するGlobal Requirementsを満たして0.2.0を完了とする。本書のAC一覧やテスト方式の記載自体を、実行済みの検証結果として扱わない。

### ACと検証方式

| AC | 検証方式 | 検証対象 |
|---|---|---|
| `AC-F001-001` | GameTest | 9構造物の生成先と地形対応 |
| `AC-F001-002` | GameTest | 元の生成頻度と地形条件の維持 |
| `AC-F001-003` | GameTest | 全16パターンと一棟単位の選択 |
| `AC-F001-004` | GameTest | 生成順と再読込に対するパターンの再現性 |
| `AC-F001-005` | GameTest | 元の形状と加工形態の保持 |
| `AC-F001-006` | GameTest | BlockStateと木製設備の変換 |
| `AC-F001-007` | GameTest | 炉3種の焚き火への置換 |
| `AC-F001-008` | GameTest | 保持対象設備と建材の保存データ |
| `AC-F001-009` | GameTest | 固有設備と攻略経路の保持 |
| `AC-F001-010` | GameTest | 構造物生成に限定した置換 |
| `AC-F001-011` | E2E | 固定パターンの建築外観 |
| `AC-F002-001` | GameTest | 一般バイオームの出現登録 |
| `AC-F002-002` | GameTest | TFCの自然出現制約への委譲 |
| `AC-F002-003` | GameTest | 構造物固有設定と出現理由の分離 |
| `AC-F003-001` | GameTest | 対象となる容器と報酬経路 |
| `AC-F003-002` | GameTest | 構造物別区分と2種類のVault |
| `AC-F003-003` | GameTest | 元の抽選と個数の保持 |
| `AC-F003-004` | GameTest | 宝石と汎用金属の全候補 |
| `AC-F003-005` | GameTest | 鉱石と石炭類とその他資材 |
| `AC-F003-006` | GameTest | 食品23件と種子4件の固定変換 |
| `AC-F003-007` | GameTest | 装備の種類と加工状態の全分岐 |
| `AC-F003-008` | GameTest | 特殊装備と未定義アイテムの保持 |
| `AC-F003-009` | GameTest | Componentの保護と既定性能 |
| `AC-F003-010` | GameTest | エンチャントの出自と再抽選 |
| `AC-F003-011` | GameTest | 共有テーブルとRaw経路の起点 |
| `AC-F003-012` | GameTest | 追加戦利品と二重変換の防止 |
| `AC-F003-013` | GameTest | 対象外の構造物とドロップへの非適用 |
| `AC-F004-001` | GameTest | 展示装備の完成品限定 |
| `AC-F004-002` | GameTest | 所属構造物の装備金属 |
| `AC-F004-003` | GameTest | 展示装備の特殊データ保護 |
| `AC-F004-004` | GameTest | 初期配置への限定と保存 |

### 対応版と実装データの記録

Minecraft 1.21.1向けの初期ビルドにはNeoForge 21.1.268を使用する。この値は2026年12月2日に確認した[公式Mavenメタデータ](https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml)に基づく。対応環境の表に定めた21.1系列内の保守方針は維持する。依存MODの実際の解決版、必須ライブラリ、検証した組合せをプロジェクト内の依存定義と検証記録へ残す。TFC Overdimsおよび各ライブラリの具体的な対応版の解決は、記載した基準MODとMC版に対する技術的な依存確認として行う。

ソースコードの確認で展開した個別のバイオームID、ブロックID、部品、LootTable起点、共有参照と除外は、本文の規則から導出した明示的な実装データとする。実装担当者の推測で報酬区分、候補金属、装備の形態、建材パターン、対象構造物を変更しない。将来の依存更新では差分を確認し、必要な対応と検証を行ってから、検証済み組合せを更新する。

### 参照資料

仕様の動作は本文を基準とする。戦利品の基本規則はclaustra01の指定Gistを採用し、設備の変換と黒鋼の形態についてはTFC x YUNG’s Better Series 0.5.0の実装を確認した。参照実装との差分がある場合、本文で定めたComponent保護、適用範囲、展示装備の例外を優先する。

| 資料 | 固定版・参照先 |
|---|---|
| 戦利品置換規則 | [Minecraft 1.21.1 NeoForge TFC戦利品置換ルール](https://gist.github.com/claustra01/f79f29bdb0f5952e080181b712f461a7/ec3dc074e67c7f8872d488b2a87de28278085488)のrevision `ec3dc074e67c7f8872d488b2a87de28278085488`を使用する。 |
| YUNG’s参照実装 | [TFC x YUNG’s Better Series](https://github.com/lau-mods/YUNGs-better-TFC/tree/1899f37eb43444b35cdd18c66b8f94cd325b2028)の0.5.0、commit `1899f37eb43444b35cdd18c66b8f94cd325b2028`を使用する。 |
| YUNG’sの設備と状態 | [UtilityConversions.java](https://github.com/lau-mods/YUNGs-better-TFC/blob/1899f37eb43444b35cdd18c66b8f94cd325b2028/src/main/java/net/claustra01/yungsbettertfc/world/conversion/UtilityConversions.java)、[WoodConversions.java](https://github.com/lau-mods/YUNGs-better-TFC/blob/1899f37eb43444b35cdd18c66b8f94cd325b2028/src/main/java/net/claustra01/yungsbettertfc/world/conversion/WoodConversions.java)、[StateCopier.java](https://github.com/lau-mods/YUNGs-better-TFC/blob/1899f37eb43444b35cdd18c66b8f94cd325b2028/src/main/java/net/claustra01/yungsbettertfc/world/conversion/StateCopier.java)を参照する。 |
| YUNG’sの戦利品 | [StructureLootRules.java](https://github.com/lau-mods/YUNGs-better-TFC/blob/1899f37eb43444b35cdd18c66b8f94cd325b2028/src/main/java/net/claustra01/yungsbettertfc/loot/StructureLootRules.java)を参照する。Componentの一括コピーなど本文と異なる処理は継承しない。 |
| Iron’sの基準コード | [1.21.1-3.16.4のコード](https://github.com/iron431/irons-spells-n-spellbooks/tree/3d6165c75f374e2924016201699f4aa1f573baea)、commit `3d6165c75f374e2924016201699f4aa1f573baea`を使用する。 |
| 構造物と生成頻度 | [構造物設定](https://github.com/iron431/irons-spells-n-spellbooks/tree/3d6165c75f374e2924016201699f4aa1f573baea/src/main/resources/data/irons_spellbooks/worldgen/structure)、[Structure Set](https://github.com/iron431/irons-spells-n-spellbooks/tree/3d6165c75f374e2924016201699f4aa1f573baea/src/main/resources/data/irons_spellbooks/worldgen/structure_set)、[生成バイオームタグ](https://github.com/iron431/irons-spells-n-spellbooks/tree/3d6165c75f374e2924016201699f4aa1f573baea/src/main/resources/data/irons_spellbooks/tags/worldgen/biome/has_structure)を参照する。 |
| Vaultの参照先 | [BoneVaultBlock.java](https://github.com/iron431/irons-spells-n-spellbooks/blob/3d6165c75f374e2924016201699f4aa1f573baea/src/main/java/io/redspace/ironsspellbooks/block/BoneVaultBlock.java)、[CinderousVaultBlock.java](https://github.com/iron431/irons-spells-n-spellbooks/blob/3d6165c75f374e2924016201699f4aa1f573baea/src/main/java/io/redspace/ironsspellbooks/block/CinderousVaultBlock.java)を参照する。 |
| Necromancerの登録 | [necromancer_spawns.json](https://github.com/iron431/irons-spells-n-spellbooks/blob/3d6165c75f374e2924016201699f4aa1f573baea/src/main/resources/data/irons_spellbooks/neoforge/biome_modifier/necromancer_spawns.json)を参照する。 |
| TFCの基準コード | [TerraFirmaCraft v4.2.16](https://github.com/TerraFirmaCraft/TerraFirmaCraft/tree/v4.2.16)を使用する。 |
| TFCの海面と出現制約 | [TFCChunkGenerator.java](https://github.com/TerraFirmaCraft/TerraFirmaCraft/blob/v4.2.16/src/main/java/net/dries007/tfc/world/TFCChunkGenerator.java)、[ForgeEventHandler.java](https://github.com/TerraFirmaCraft/TerraFirmaCraft/blob/v4.2.16/src/main/java/net/dries007/tfc/ForgeEventHandler.java)を参照する。 |

外部資料の変更を配布済みMODへ実行時に自動取得して反映する方式は使用しない。仕様と対応版の更新は、内容を確認した配布物の更新として行う。

## Constraints

### 対象外と保留範囲

以下は0.2.0の実装範囲に含めない。対象外の機能を追加して、戦利品置換による素材入手の変化を自動的に補償しない。

| 項目 | 扱い |
|---|---|
| Priest Houseの生成対応 | 対象外とする。独立生成を追加しない。 |
| 構造物に設置された金属ブロックのTFC素材化 | 行わず、元のブロックを維持する。 |
| レシピの追加・変更 | 対象外とする。TFC素材による設備・装備の製作経路はMODパック側の担当とする。 |
| 製作段階・次元限定素材の代替入手経路 | 設計・追加しない。 |
| Mithrilの自然生成対応 | 追加対応を行わず、既存の戦利品経路を利用する。 |
| 食品・動物・魔法ダメージ・装備属性・大釜などの機能互換修正 | 対象外とする。 |
| 呪文と魔法システムへの独自制限 | マナ、回復、採掘、移動、召喚、収納への追加制限を設けない。 |
| 新規コンテンツ | 新しい呪文、魔法学校、ボス、ディメンションを追加しない。 |
| 他MOD・バニラ構造物の戦利品 | 対象外とする。Iron’sによる追加報酬だけを理由に変換対象へ加えない。 |
| 敵・対象外ブロックのドロップ | 対象外とする。 |
| 既存ワールドへの移行処理 | 再生成、既存ブロックの一括変換、0.1.xからの移行を行わない。 |
| 将来追加された未対応構造物の暫定動作 | 0.2.0では規定しない。既存区分への推測分類や共通フォールバックを要件として追加しない。 |

Priest House、設置金属ブロックのTFC化、未知の将来構造物の暫定動作は、再検討を保留した範囲として扱う。Minecraft 1.21.1の後続版を保守対象とする方針は維持する。

Priest Houseの対応を再開する場合の主材候補として、石灰岩とトネリコ、大理石とシラカバの2組を記録する。これらは0.2.0で有効な16パターンに含めない。

戦利品としての骨粉と原金は元のItemStackを保持する。小麦と松明には本文の固定置換を適用する。

### 実装と作業範囲の制約

harnessの実装フェーズでは、この `PROJECT.md`、`.harness-state/`、`.harness/` を読み取り専用として扱う。実装都合によるACや対象範囲の書換えで合格条件を緩和しない。製品仕様を変更する場合は、実装フェーズとは別の仕様変更として扱う。

MinecraftとNeoForgeのレジストリ、データリソース、既存の基底クラスを優先し、必要な独自コードに限定する。TFCSpellsが追加・変更するJSONデータはdata providerと `runData` で生成し、生成物を配布対象のソースに含める。この要件を、禁止した元MODのLootTable全体のコピー・上書きに適用してはならない。テクスチャを `runData` で生成しない。テクスチャが必要な場合は既存の自MOD・依存MODの素材を再利用し、色替え・切り抜き・その組合せの範囲とする。

処理経路を直接的に保ち、小さなクラスと明確な責務を使用する。抽象化、共通helper、設定項目は、実際に二つ以上の呼出箇所が使用するときに導入する。ゲームが生成する有効な状態を扱い、MinecraftとNeoForgeの保証を利用する。現行仕様で使用しない旧コード・リソース・コメントは削除し、名前とコメントを現行の動作に一致させる。

実装エージェントは変更をcommitせず、harnessによるGit checkpointに委ねる。Gradleはプロジェクトルートから `./gradlew` を独立したコマンドとして実行し、シェルラッパー、絶対実行パス、行内環境変数代入を使用しない。Gradle用のharness実行規則を変更しない。

README、ビルド設定、依存定義、MODメタデータなどは、対象ACまたはGameTest/E2Eの実行に必要な行だけ変更する。無関係な再整形や並替えを行わない。名前にLICENSEまたはLICENCEを含むファイルを作成・変更・削除しない。公開対象のファイルとJARへ、環境固有の絶対パス、個人・端末情報、メールアドレス、資格情報、個別アセットのライセンス・帰属注記を追加しない。本書の公開ソース参照URLは実装根拠であり、環境固有情報には当たらない。

Node.js、各CLI、Gradle wrapper、MC Pilot、依存物の設置先、harness設定などの実行環境はharnessのセットアップ要件に従う。端末のパスや資格情報を製品仕様へ埋め込まない。環境設定とゲーム内の機能仕様を分離し、未定義のユーザー向け設定や新しいゲーム進行条件を追加しない。

## Open Questions

None.
