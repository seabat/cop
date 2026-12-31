# C.O.P

お店のお気に入りスイーツを記録する Kotlin Multiplatform アプリです。Android と iOS で動作します。

## 概要

スイーツ・お店・食べたレポート・予約を記録します。仕様と開発計画は [docs/plan.md](docs/plan.md) を参照してください。

## 技術スタック

- **Kotlin Multiplatform** / **Compose Multiplatform**: UI を含めた共通化
- **Room**: ローカルデータベース
- **Koin**: 依存性注入
- **Ktor**: 画像のダウンロード
- **Coil**: 画像の表示
- **Navigation Compose**: 画面遷移
- **Firebase Crashlytics**: クラッシュの記録（iOS の Kotlin の例外は NSExceptionKt を通して記録）
- **compose-nav-graph**: 画面遷移図とプレビュー一覧の生成（開発用）
- **ktlint**: コードの整形と lint

## 開発環境

- Android: minSdk 32（Android 12L）/ targetSdk 37
- iOS: 18.2 以上
- バージョンの正は [gradle/libs.versions.toml](gradle/libs.versions.toml)

## プロジェクト構造

```
cop/
├── sharedLogic/   # KMP ライブラリ: data / domain / config 層
├── sharedUI/      # Compose Multiplatform ライブラリ: ui / di 層
├── androidApp/    # Android アプリのエントリーポイント
├── iosApp/        # iOS アプリ（Swift / Xcode）
└── gradle/        # バージョンカタログ
```

## セットアップ

1. git フックを有効にします（クローンごとに1回）。

   ```bash
   git config core.hooksPath .githooks
   ```

2. フックのルール検査で使う seabat-skills プラグインを導入します（マシンごとに1回）。

   ```bash
   claude plugin marketplace add seabat/seabat-skills
   ```

   ```bash
   claude plugin install seabat-skills@seabat
   ```

3. iPhone の実機で動かす場合は、`iosApp/Configuration/Local.xcconfig` を作り、開発チームの ID を書きます
   （クローンごとに1回。シミュレータだけなら不要）。

   ```
   TEAM_ID=<チーム ID>
   ```

   このファイルは Git の対象外です。Xcode の「Signing & Capabilities」でチームを選ぶと `project.pbxproj` に ID が
   直接書かれるため、このファイルで設定します。

## コマンド

| 用途 | コマンド |
|---|---|
| Android のビルド | `./gradlew :androidApp:assembleDebug` |
| iOS のフレームワークのリンク | `./gradlew :sharedUI:linkDebugFrameworkIosSimulatorArm64` |
| テスト | `./gradlew :sharedLogic:allTests :sharedUI:allTests` |
| lint / 整形 | `./gradlew ktlintCheck` / `./gradlew ktlintFormat` |
| プレビュー一覧 | `./gradlew :sharedUI:generatePreviewGallery` |

iOS アプリは `iosApp/iosApp.xcodeproj` を Xcode で開いて実行します。

## 開発の進め方

Git Flow です。機能ごとに `develop` から `feature/` ブランチを切り、PR で戻します。
