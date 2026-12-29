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

起動するとホームが開く。中身があるのはお店だけで、ほかの画面には空の案内だけが出る。

| 画面 | 行き方 | 戻り方 |
|---|---|---|
| ホーム・予約・スイーツ・レポート | タブバーの同名のタブ | － |
| お店の一覧 | `スイーツ` タブ → 上部の `お店` | タブで移る |
| お店の登録 | お店の一覧の `お店を登録`（0件なら中央のボタン、1件以上なら右下の「+」） | `戻る` ボタンか戻るキー |
| お店の詳細 | お店の一覧のカード | `戻る` ボタンか戻るキー |
| お店の編集 | お店の詳細の `編集`（鉛筆） | `戻る` ボタンか戻るキー |
| 設定 | ホーム右上の `設定`（歯車） | `戻る` ボタンか戻るキー |

- タブバーはタブの一番上の画面にだけ出る（お店の登録・詳細・編集と設定では隠れる）
- 画面名とタブ名は同じ文字のため、タブを押すときは下にあるほうを選ぶ

## お店の登録・編集

- 保存すると、登録は一覧へ、編集は詳細へ戻る。店名が空の間は `保存` を押せない
- 画像は `写真`・`カメラ`・`URL` のどれかから取り込む。取り込むと `画像を外す` が出る
- `URL` は https の画像だけを受け付ける。確認には `https://www.gstatic.com/webp/gallery/1.jpg` を使える
- 写真の選択画面は英語表示で、写真を選んだ後に `Done` を押す。カメラは `Shutter` → `Done`
- キーボードを閉じるには戻るキーを1回押す（出ていないときに押すと前の画面に戻る）
- 保存した画像は `adb shell run-as dev.seabat.cop ls files/images` で確認できる（お店を削除すると消える）
