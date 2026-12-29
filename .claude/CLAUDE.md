# COP プロジェクト

## 概要
KMP（Kotlin Multiplatform）の、お店のお気に入りスイーツを記録するアプリ（表示名は「C.O.P」）。Android / iOS 対応、Compose Multiplatform を使用。

**仕様・データモデル・進め方の正は `docs/plan.md`**。機能を作る前に読むこと。

## 言語・コミュニケーション
- コード内コメント・PR・ドキュメントは日本語で記述する
- commit メッセージの規約 → `.claude/rules/commit.md`

## 技術スタック
Compose Multiplatform（UI）/ Room（DB）/ Koin（DI）/ Ktor（画像のダウンロード）/ Coil（画像の表示）/
Navigation Compose（画面遷移）/ compose-nav-graph（NavGraph Graph ビュー）

- **バージョンは `gradle/libs.versions.toml` が唯一の正**。本ファイルには転記しない
- **Android SDK**: compileSdk 37, minSdk 32, targetSdk 37（`minSdk 32` は API ガードの要否を左右するため記載）
- **注意が必要なバージョンと設定** → `.claude/rules/dependencies.md`

## 実行コマンド
```bash
./gradlew :androidApp:assembleDebug                 # ビルド
./gradlew ktlintCheck                               # lint チェック
./gradlew ktlintFormat                              # lint 自動修正
./gradlew :sharedLogic:allTests :sharedUI:allTests  # テスト
./gradlew :sharedUI:generatePreviewGallery          # NavGraph Previews 生成
```

複数のタスクは1回の `./gradlew` にまとめる（`org.gradle.parallel=true` で並列に動く。同時に複数起動するとロック待ちになる）。

## プロジェクト構造

```
cop/
├── sharedLogic/   # KMP ライブラリ: data / domain / config 層
├── sharedUI/      # Compose Multiplatform ライブラリ: ui / di 層
├── androidApp/    # Android アプリのエントリーポイント（CopApplication・MainActivity）
├── iosApp/        # iOS アプリ（Swift / Xcode プロジェクト）
└── gradle/        # バージョンカタログ（libs.versions.toml）
```

- 依存の向き: `androidApp` / `iosApp` → `sharedUI` → `sharedLogic`

## アーキテクチャ
クリーンアーキテクチャ + MVVM の3層構造: `UI → Domain → Data`

- 各層は **Contract（インターフェース）** を介して依存する（実装クラスを直接参照しない）

## 詳細ルール（必要時に参照）
以下は状況に応じて該当ファイルを読むこと（コンテキスト節約のため本ファイルには自動展開しない）。

- **コーディング規約 / ファイル命名規則** → `.claude/rules/coding-conventions.md`
- **@Preview / NavGraph アノテーション規約** → `.claude/rules/navgraph-preview.md`
- **DI（Koin）登録ルール** → `.claude/rules/di-koin.md`
- **プラットフォーム固有 API** → `.claude/rules/platform-specific.md`
- **機密情報の管理** → `.claude/rules/secrets.md`
- **ktlint 設定** → `.claude/rules/ktlint.md`
- **依存バージョン管理** → `.claude/rules/dependencies.md`
- **過去のデグレ再発防止パターン** → `.claude/rules/regression-patterns.md`
- **UI/UX（Material Design 3・ユーザビリティ・アクセシビリティ）** → `.claude/rules/ui-ux.md`
- **Compose / KMP の落とし穴** → `.claude/rules/compose-kmp.md`
- **commit メッセージ規約** → `.claude/rules/commit.md`

各ルールファイル末尾の「## 判定基準」節に、チェック対象ファイルとチェック項目（必須 = FAIL / 推奨 = WARN）を定義している。
ルール検査（pre-commit・レビュー）はこの節を読んで判定するため、ルールを追加する際は同じ形式の節を設けること。

## 開発フロー
ブランチは Git Flow。機能ごとに `develop` から `feature/` を切り、PR で戻す。
エージェント・汎用スキルは seabat-skills プラグインにある（直すときはプラグイン側で行う）。
COP 固有の値はプロファイル `.claude/seabat-skills/profile.md`。

## pre-commit フック
commit 時に `.githooks/pre-commit` が ktlint 整形とルール検査を実行し、整形差分・FAIL・
プラグインの未導入や版の不足があれば commit を中止する。中止されたら出力に従って直す（`--no-verify` で飛ばさない）。
有効化は README の「セットアップ」。

## 注意事項
- iOS ビルドは Xcode から実行（`iosApp/` ディレクトリ）
