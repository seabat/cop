# seabat-skills プロジェクトプロファイル（COP）

seabat-skills プラグインのスキル・エージェント（`seabat-skills:feature-workflow` 一式や、単独で使う verify-regression・operate-android-app 等）が読む、
**このプロジェクト固有の値**をまとめたファイル。エージェントやスキル本体にはプロジェクト固有の値を
書かず、すべてここから読む。読むのは開発エージェントと汎用スキル（write-design-doc / gather-project-context / verify-build /
write-unit-tests / verify-acceptance / verify-regression / operate-android-app / operate-ios-app /
propose-agent-doc-updates / apply-agent-doc-updates / check-project-rule-compliance / update-readme。いずれも `seabat-skills:` 付き）。

- 見出し（`## …`）と表の列名は各スキルが参照するため変更しないこと
- 項目が存在しない・空欄の場合、その工程は「未実施（プロファイル未定義）」として報告し、フローは止めない

---

## 基本

| 項目 | 値 |
|---|---|
| 言語 | 日本語（コード内コメント・commit メッセージ・PR・ドキュメント） |
| ルール索引 | `.claude/CLAUDE.md` の「詳細ルール（必要時に参照）」節 |
| ルールディレクトリ | `.claude/rules/` |

## ブランチ

| 項目 | 値 |
|---|---|
| 開発ブランチ | `develop`（Git Flow。feature ブランチの起点、差分の比較基準） |
| feature ブランチのプレフィックス | `feature/` |

- Git Flow の feature ブランチのみを扱う（hotfix・release は対象外）
- ブランチの作成は `seabat-skills:create-feature-branch` スキル（seabat-skills プラグイン）が行う。このスキルは本ファイルを読まず、
  `git config gitflow.branch.develop` / `gitflow.prefix.feature`、なければ既定値 `develop` / `feature/` を使う。
  上の表の値は `seabat-skills:check-project-rule-compliance`・`seabat-skills:verify-regression` が差分の基準に使うため、スキル側の値と一致させること
- 機能名（`feature/` の後ろ）は、スキルが要件から作る（動詞始まりの kebab-case、2〜5単語、最大 40 文字）

## 設計書

| 項目 | 値 |
|---|---|
| 置き場所 | `docs/design/` |
| ファイル名 | `<機能名>.md`（例: `docs/design/add-shop.md`。機能名は `seabat-skills:create-feature-branch estimate` の結果） |

## コマンド

| 用途 | コマンド | 実行条件 |
|---|---|---|
| 整形 | `./gradlew ktlintFormat` | 常に |
| 簡易検証 | `./gradlew :androidApp:assembleDebug` | 常に（実装者の引き渡し前確認） |
| lint | `./gradlew ktlintCheck` | 常に |
| 単体テスト | `./gradlew :sharedLogic:allTests :sharedUI:allTests` | 常に |
| ビルド | `./gradlew :androidApp:assembleDebug` | 常に |
| ビルド | `./gradlew :sharedUI:linkDebugFrameworkIosSimulatorArm64` | 常に（iOS の klib の問題を検出するため必須） |
| 追加検証 | `./gradlew :sharedUI:generatePreviewGallery` | 差分に `*Screen.kt` または `@Preview` の変更がある場合 |
| 再実行オプション | 上記コマンドに `--rerun-tasks` を付ける | `gradle/libs.versions.toml` 等の依存を変更した場合のみ |

- `:androidApp:testDebugUnitTest` は NO-SOURCE で何も実行しないため**使わない**（テストは `commonTest` にある）
- Gradle を並列に複数起動しない（同一プロジェクトのロック競合を避ける）

## アプリのコード

| 項目 | 値 |
|---|---|
| パス | `sharedLogic/`、`sharedUI/`、`androidApp/`、`iosApp/`、`gradle/`、`build.gradle.kts`、`settings.gradle.kts`、`gradle.properties`、`.editorconfig` |

- 差分がどれにも当たらなければ、`seabat-skills:feature-workflow` は単体テストとリグレッションテストを省く
  （`.claude/`・`docs/`・README だけの変更などで、アプリ向けのテストを回さないため）
- `build.gradle.kts` は `/` を含まないため、各モジュールの同名ファイルにも一致する。`.editorconfig` は ktlint の設定を含むため入れる

## 単体テスト

| 項目 | 値 |
|---|---|
| テストの置き場所 | `sharedLogic/src/commonTest/`、`sharedUI/src/commonTest/` |
| 必ず書く層 | UseCase、Repository、ViewModel |
| 書かない層 | プラットフォーム固有の DataSource、Composable、Swift（受け入れテストで確認する） |

## プラットフォーム

| プラットフォーム | 標準端末 | 物理端末 | 操作スキル | 操作レシピ |
|---|---|---|---|---|
| android | `Pixel 7a` 実機（ワイヤレス接続） | 標準端末が実機のため使用可（`--device android` の指定は不要） | `seabat-skills:operate-android-app` | `.claude/seabat-skills/operate-android-app/recipe.md` |
| ios | `iPhone 17` シミュレータ | 非対応（操作レシピに手順なし） | `seabat-skills:operate-ios-app` | `.claude/seabat-skills/operate-ios-app/recipe.md` |

- 端末の起動・ビルド・インストール・アプリ起動は、操作レシピの「起動手順」に従う
- テストで登録するデータの接頭辞: `[test]`（終了時にこの接頭辞のデータのみ削除する。既存データには触れない）
- 失敗時スクリーンショットの保存先: `.claude/seabat-skills/screenshots/`（リグレッションテストと受け入れテストの証跡。git の管理対象外）

### 環境起因とみなす事象（差し戻さない）

- 端末・シミュレータが起動しない、`adb` / `simctl` / Maestro MCP に接続できない
- SPM のパッケージ解決失敗など、コード変更と無関係なビルド環境の問題

## リグレッション

「リグレッションテスト」の行は `seabat-skills:feature-workflow` が読み、工程 7 を行うかを決める（行がなければ行わない）。
ほかの行は `seabat-skills:verify-regression` が読む。

| 項目 | 値 |
|---|---|
| リグレッションテスト | する |
| テストケース集 | `.claude/seabat-skills/verify-regression/test-cases.md` |
| 画面と機能の情報源 | `sharedUI/src/commonMain/kotlin/dev/seabat/cop/ui/screens/` 配下の `*Screen.kt`、各操作レシピ |
| 再発防止チェック | `.claude/rules/regression-patterns.md` の各 `CHECK-N`（「チェック対象ファイル」に差分が当たれば専用ケースを加える） |

### 影響範囲の求め方

| 変更ファイル | 影響範囲の求め方 |
|---|---|
| `*Screen.kt` | その画面 |
| ViewModel | それを使う画面 |
| UseCase・Repository・DataSource | 呼び出し元を Grep でたどり、最終的に使う画面すべて |
| 共通コンポーネント（`ui/components/`） | それを使う画面すべて |
| Entity・Dao・マイグレーション | そのデータを登録・表示・編集・削除する全ケース |
| ナビゲーション定義・DI モジュール | 画面遷移を含むケース全般 |
| 依存バージョン（`libs.versions.toml` 等）・ビルド設定 | 全件を推奨（選定理由にその旨を書く） |
| `iosApp/`・`androidApp/`・`ui/theme/`・`composeResources/`・expect/actual（`androidMain`/`iosMain`）など、上のどれにも当たらないアプリのコード | 全件を推奨（選定理由に「当たる行なし」と書く） |
| テストコード・ドキュメントのみ | 対象なし |

## commit

| 項目 | 値 |
|---|---|
| /feature-workflow の中の commit に付ける環境変数 | `FEATURE_WORKFLOW_SKIP_RULES_REVIEW=1` |

- commit は `seabat-skills:commit-changes`（seabat-skills プラグイン）で作る。このスキルはプロファイルを読まないため、
  /feature-workflow とエージェントは上の環境変数を `--env FEATURE_WORKFLOW_SKIP_RULES_REVIEW=1` として渡す。
  commit メッセージの形式は `.claude/rules/commit.md`（commit ルール）から読まれる。ルールがない事項はリポジトリの commit の前例に従う

- pre-commit のルール検査（`claude -p`、約 0.4 ドル・30〜60秒/回）を省くための指定。本当は commit ごとに検査したいが、
  /feature-workflow は小さな commit を多数作るため、トークン節約のために省いている。同じ検査は seabat-skills:code-reviewer が
  ブランチの差分全体に対して必ず行う。ktlint の整形は省かない。人が手で行う commit では付けない

## レビュー

| 項目 | 値 |
|---|---|
| `/code-review` のレベル | `high`（差戻し2周目以降は `medium`） |

- `xhigh` 以上は複数のサブエージェントを起動する前提のため、サブエージェント内では使わない
- 結果は非同期（task-notification）で届く。呼び出し側は通知を待ってから返答すること

## README

`seabat-skills:update-readme` が読む。表にないセクションは更新しない。

| README | 管轄するセクション | 情報源 |
|---|---|---|
| `README.md` | 「技術スタック」「開発環境」「コマンド」 | `gradle/libs.versions.toml`・`androidApp/build.gradle.kts`（バージョン・SDK）、`gradle/wrapper/gradle-wrapper.properties`（Gradle の版）、`.claude/seabat-skills/profile.md`（コマンド） |

- 管轄外（手動管理）: 「概要」「プロジェクト構造」「セットアップ」「開発の進め方」
- バージョンの唯一の正は `gradle/libs.versions.toml`（`.claude/rules/dependencies.md`）

## README 更新のきっかけ

| 項目 | 値 |
|---|---|
| パス | `.claude/CLAUDE.md`、`.claude/rules/`、`.claude/seabat-skills/profile.md`、`.claude/settings.json`、`.githooks/pre-commit`、`gradle/libs.versions.toml`、`gradle/wrapper/gradle-wrapper.properties`、`gradle.properties`、`build.gradle.kts` |

- 「README」節の情報源のうち、リポジトリ内のファイルを並べたもの。反映する提案がなく、差分がどれにも当たらなければ、
  `seabat-skills:feature-workflow` は工程 9 で README を更新しない
- 情報源を増やしたら、ここにも加える

## 役割とスキル

| 役割 | スキル | 備考 |
|---|---|---|
| ブランチ作成 | `seabat-skills:create-feature-branch` | Git Flow 向け。起点は `develop` |
| ルール検査 | `seabat-skills:check-project-rule-compliance` | `--base <起点ブランチ>` を渡せる |
| リグレッション | `seabat-skills:verify-regression` | 選定モード `--affected --base <起点> --design <設計書>`（棚卸し＋選定）、実行モード `<platform> <No.一覧> --skip-inventory --no-record`（`--no-record` は記録しない指定。記録値を返す） |
| README 更新 | `seabat-skills:update-readme` | 「README 更新のきっかけ」節のパスを変更したとき（/feature-workflow では工程 9 で `seabat-skills:doc-updater` が呼ぶ） |
| PR 作成 | `seabat-skills:create-pr` | ユーザーの確認後のみ |

## 更新運用

| 区分 | 対象 |
|---|---|
| 直接更新してよい | `.claude/seabat-skills/operate-android-app/recipe.md`、`.claude/seabat-skills/operate-ios-app/recipe.md` |
| 提案 → 承認が必要 | `.claude/rules/*.md`、本ファイル |
| プラグインのスキル・エージェント | COP からは反映しない。提案は承認時に示し、seabat-skills リポジトリで別途対応する |
