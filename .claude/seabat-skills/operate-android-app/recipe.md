# COP Android UI 操作レシピ

`seabat-skills:operate-android-app` の操作基準を前提に、COP 固有のビルド手順・画面遷移・動作確認手順をまとめる。
機能を追加・改修したら、実際に動作確認したうえで変更点を反映すること。

## 重要な前提

Compose Multiplatform 製のため、`android layout` の出力に `resource-id` は含まれない。
UI 要素は `text` または `content-desc` で特定する。

## 起動手順（端末の決定 → ビルド・インストール → アプリ起動）

標準端末はプロファイルの「プラットフォーム」節に従う（`Pixel_9` AVD）。

```bash
adb devices -l
android emulator start Pixel_9                   # 未起動なら起動
export ANDROID_SERIAL=<serial>                   # 必ず固定する（未設定だと接続中の全端末に入る）

APK=androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb install -r "$APK"                            # APK がなければ ./gradlew :androidApp:assembleDebug
adb shell monkey -p dev.seabat.cop -c android.intent.category.LAUNCHER 1
```

- パッケージ名（applicationId）: `dev.seabat.cop`
- iOS の `xcodebuild` は内部で Gradle を呼ぶため、同時に Gradle を動かさない
- **`Pixel_9` にパターンロックがかかっていると操作できない**（2026-12-29 に発生）。`dumpsys lock_settings` の
  `CredentialType` が `NONE` 以外なら、エージェントは解除せずユーザーに確認する。ロック中に再起動すると、解除するまで
  アプリが見えず `Activity class ... does not exist` になる
- 起動が遅いときは `emulator -avd <名前> -gpu host` で起動する（ソフトウェア描画だと起動に約160秒かかった）
- 日本語は `adb shell input text` で入力できない。テストの入力値は ASCII に置き換える

## 画面遷移マップ

まだ画面がない（起動すると中央に「C.O.P」と表示されるだけ）。画面を作るときに追記する。
