# mcmods 共通開発ガイド

このディレクトリ直下の各Modリポジトリでは、各リポジトリ内の `AGENTS.md` に加えて以下を共通規約とする。子リポジトリは単独でcheckoutされることがあるため、共通規約を変更した場合は各 `AGENTS.md` にも同じ変更を反映する。

## 共通開発ルール

### 仕様書と正本

- 仕様ファイル名は大文字の `AGENTS.md` に統一し、小文字の `agents.md` は作らない。
- `AGENTS.md` は将来案ではなく現在維持すべき仕様を記録する。未実装事項を残す場合は、実装済みと混同しないよう状態を明記する。
- `AGENTS.md` は実装仕様も兼ね、意図を決める数値、ID、条件、例外、優先順位を保持する。同じ規則の反復は共通式や表へ畳むが、コードを読めば分かるという理由だけで仕様を削らない。
- `README.md` は利用者向けの名称、短い概要、配布先、build入口に絞り、実装仕様、作業履歴、長い使用例を重複掲載しない。
- ライセンスと第三者表示は各リポジトリrootの `LICENCE` 一つへ統合する。`LICENSE`、template license、別noticeファイルを追加しない。
- ユーザーに見える挙動、対応バージョン、依存関係、ID、登録内容、有効化条件、データ生成規則、検証手順を変更した場合は、同じ変更で `AGENTS.md` も更新する。
- 現在値の正本は `gradle.properties`、Gradle設定、Mod metadata、実装コード、同梱dataとする。文書と食い違う場合は実物を確認し、文書も追従させる。
- バージョン番号や依存バージョンは、依頼または実装上の必要がない限り変更しない。

### 調査と互換実装

- Minecraft、loader、TFC、連携Modの仕様は、対象バージョンの公式ソース、依存ソース、または実際のJAR/dataを確認してから固定する。別バージョンの記憶だけでID、API、JSON形式を決めない。
- 連携は公開API、registry、tag、recipe・loot・worldgen等のdataを優先し、Mixin、accessor、reflectionは必要な対象へ狭く限定する。
- 必須・任意依存の区別とmetadata上のorderingを維持する。任意Modがない環境では、そのModのクラスを通常ロード経路から参照しない。
- クライアント専用クラスを共通・サーバー側から参照しない。登録、event、Mixinを変更する際は専用サーバーでのclass loadingを考慮する。
- 公開済みのregistry ID、resource namespace、config keyを変える場合は、ワールドとdata packの互換性を優先する。破壊的変更は明示された要件なしに行わない。
- 自Modのresourceは自Mod namespaceを基本とし、他Mod namespaceへ置くのはtag追加や同名上書きなど、意図した互換dataだけに限定する。

### ファイルと生成物

- 依存JAR、展開物、比較画像、解析・生成・検証スクリプトは各リポジトリ直下の `.tmp/` に置き、Git管理外にする。
- Git管理するscriptはGradle wrapper、build、CI等、clone直後の通常工程に必須なものだけに限定する。子 `AGENTS.md` が正式generatorとして明示したものを除き、補助scriptを `tools/` や `scripts/` としてcommitしない。
- 仕様と生成済みresourceを正本とし、`.tmp/` の補助scriptを唯一の仕様にしない。再生成時も同じ入力から決定的な結果になるよう検証する。
- JSONはBOMなしUTF-8で保存し、対象Minecraft版のpack layoutと形式に合わせる。
- `.gradle/`、`build/`、`run/`、`runs/`、IDE metadata、依存JAR、展開物を変更対象やcommitへ含めない。
- 各子ディレクトリは独立したGitリポジトリとして扱い、コマンドと差分確認は対象リポジトリ内で行う。既存の無関係な変更は編集しない。

### 実装と検証

- 変更前に既存の登録方法、命名、resource配置、生成scriptを確認し、同じ責務を重複実装しない。
- 変更範囲は依頼された挙動に絞り、無関係なformat変更、rename、依存更新、生成物の全面置換を混ぜない。
- 通常の途中確認は `./gradlew compileJava`、完了確認は `./gradlew build` を基本とする。wrapperに実行権限がない場合は `sh gradlew ...` を使う。
- data変更時は全JSONの構文解析を行い、tag、recipe、loot、model、texture、生成scriptには内容に応じた整合性検査を追加する。
- optional連携、Mixin、client/server境界を変更した場合は、対象Modの有無と専用サーバーでの安全性を重点的に確認する。
- Minecraftクライアントの起動は通常の完了条件にせず、ランタイムでしか確認できない変更または明示依頼がある場合に行う。
- 実行できなかった検証は成功扱いにせず、理由と未確認範囲を作業報告へ残す。

# TFC Spells の Harness E2E 環境

## 構造物の落下対策

対象構造物の配置時、既存の建材変換を適用した状態を下から確認する。直下の上面に全面の支持がなければ、落下ブロック、TFC の原石、`#tfc:can_landslide` のブロックを選択済みパターンの `tfc:rock/hardened/<stone>` に置換する。ネザーラックには `tfcoverdims:hardened_netherrack` を使う。支持判定では今回の配置範囲内のブロックを優先し、直下に配置予定がない場合は地形を参照する。金床類と Block Entity または NBT を持つブロックは維持する。

製品仕様と受入条件は `PROJECT.md`、Harness の接続設定は `.harness-config.json` に置く。E2E と開発ビルドは Minecraft 1.21.1、NeoForge 21.1.268、Java 21 を使用する。

## F-001 構造物互換

- Iron's 3.16.4の9件のStructureとStructure Setをそのまま使用し、Overworld 7件にはTFCの地形分類タグを追加する。Ancient BattlegroundとCitadelは元のNetherタグを使用する。追加のStructure Set、高度補正、気候・植生条件は登録しない。
- 9件のStructureStart配置中だけテンプレートprocessorを有効にする。ワールドseed、構造物ID、先頭pieceの開始位置から16パターンの一つを決定的に選び、全pieceとチャンクで同じ選択を再計算する。
- 石材と木材は形態を保ったTFCブロックへ変換し、共通する有効なBlockState値を引き継ぐ。未知のブロック、Iron's固有設備、金属ブロック、氷雪と維持対象設備は変更しない。炉3種だけは向きの軸を保った空の`tfc:firepit`へ変換する。
- `runData`は構造物バイオームタグ、GameTest用空テンプレート、16パターンのE2E固定シーンを`src/generated/resources`へ生成する。GameTestのJUnit XMLは`run/build/test-results/gametest/TEST-tfcspells.xml`へ出力する。

## F-003 戦利品

- 対象 LootTable の呪文付き鉄剣・ダイヤ剣・ネザライト剣は、順に錬鉄・鋼・黒鋼の完成剣へ固定置換し、`irons_spellbooks:spell_container` を引き継ぐ。他の未対応 Component や出自不明の通常エンチャントがあるスタックは保護する。
- 鉄ナゲットは小鉱石、生鉄は高品位鉱石を出力する。どちらも赤鉄鉱・磁鉄鉱・褐鉄鉱から各1/3でスタックごとに選び、個数を維持する。
- `minecraft:wheat` は `tfc:food/wheat`、`minecraft:torch` は `tfc:torch` に固定置換する。釣竿は `tfc:metal/fishing_rod/<metal>` の完成品に置換する。候補は ordinary が銅・青銅・ビスマス青銅・黒青銅、dangerous が錬鉄、lategame が鋼。
- `runData` は Iron’s の対象LootTable 40件に個別のGLMを生成する。各定義は `neoforge:loot_table_id`、`profile`、該当するエンチャント関数を持つ。基準版の共有4件にはいずれもordinaryの参照元があり、直接抽選ではordinaryを使う。親のGLMへ合流するRaw出力は親の区分とする。
- Iron’s の対象テーブルを更新したらGLMを再生成する。実行時は LootContext を引き継ぎ、完成品に元の関数を適用する。関数が一意に定まらない装備は元の状態を保持する。

## ローカル環境の準備

リポジトリ root で以下を設定する。Apple Silicon では arm64 の Java 21 を使用する。

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$PATH"
export TFCSPELLS_RUNTIME="$PWD/.harness-state/runtime"
export MCT_HOME="$TFCSPELLS_RUNTIME/mct-home"
export MCT_CACHE_DIR="$TFCSPELLS_RUNTIME/mct-cache"
export MCT_SKILL_TARGETS=none
```

1. `git submodule update --init .harness`、`npm --prefix .harness ci`、`npm --prefix .harness run build` で Harness を準備する。
2. `npm install --prefix "$TFCSPELLS_RUNTIME/pilot" @kzheart_/mc-pilot@0.20.2` で MC Pilot を準備する。インストール先の `node_modules/@kzheart_/mc-pilot/data/variants.json` で variant `1.21.1-neoforge` の `neoforgeVersion` を `21.1.268` に合わせる。
3. [NeoForge 21.1.268 installer](https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-installer.jar) を Java 21 で実行し、`--installServer "$TFCSPELLS_RUNTIME/server"` にサーバーを作る。Minecraft EULA に同意した環境で `server/eula.txt` を設定する。`server/server.properties` に `server-ip=127.0.0.1`、`server-port=25597`、`server/user_jvm_args.txt` に `-Xmx3G` と `-Dneoforge.readTimeout=120` を各1行で設定する。
4. `"$TFCSPELLS_RUNTIME/pilot/node_modules/.bin/mct" client create tfcspells-a --version 1.21.1 --loader neoforge --account tfcspells_a --width 1280 --height 720 --java "$JAVA_HOME/bin/java"` でクライアントを作る。loader の準備に失敗した場合は同じ installer の `--installClient "$MCT_CACHE_DIR/client/runtime/1.21.1"` でキャッシュを完成させ、クライアント作成を再実行する。instance.json の `launchArgs` の最大 heap は `3072m`、`env.JAVA_TOOL_OPTIONS` は `-Dneoforge.readTimeout=120`、`env.MCT_CLIENT_LANGUAGE` は `en_us` にする。
5. `$TFCSPELLS_RUNTIME/server/mods/` と `$MCT_HOME/clients/tfcspells-a/minecraft/mods/` の両方に下記の依存 JAR を配置する。クライアントのみ MC Pilot 操作用 Mod を追加する。兄弟 Mod の製品 JAR、ワールド、状態ファイルは引き継がない。

| Mod | E2E 配布版 |
|---|---|
| TerraFirmaCraft | 4.2.16 |
| Iron's Spells 'n Spellbooks | 1.21.1-3.16.4 |
| TFC Overdims | 0.1.5 (CurseForge file 9719778) |
| Patchouli | 1.21.1-93-NEOFORGE |
| GeckoLib | 4.9.6 |
| Player Animator | 2.0.4+1.21.1 |
| Curios API | 9.6.1+1.21.1 |
| Iron's Lib | 1.21.1-2.4.0 |

## 検証

```sh
node .harness/dist/cli/main.js doctor
node .harness/dist/cli/main.js validate
node tests/e2e/runtime-smoke.mjs
```

スモークテストでは専用 superflat ワールド `harness-world` を作り直し、`tfcspells-a` が `127.0.0.1:25597` に参加することを確認する。実行ごとの `.harness-state/runtime/smoke-*` に `joined.png` とログを保存し、サーバー・クライアントを停止する。このテストは依存環境の確認用であり、製品の機能や自然生成を検証するものではない。製品 JAR は今後 Harness がビルド・自動配備し、機能別のシナリオを `tests/acceptance.json` に登録する。
