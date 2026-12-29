# COP iOS UI 操作レシピ

`seabat-skills:operate-ios-app` の操作基準を前提に、COP 固有のビルド手順・画面遷移・動作確認手順をまとめる。
機能を追加・改修したら、実際に動作確認したうえで変更点を反映すること。

## 起動手順（端末の決定 → ビルド → インストール → アプリ起動）

標準端末はプロファイルの「プラットフォーム」節に従う（`iPhone 17` シミュレータ）。

```bash
xcrun simctl list devices booted                 # 起動中の端末を確認し、UDID を決める
xcrun simctl boot "iPhone 17"                    # 0台なら起動
UDID=<確定した UDID>

LOG="${TMPDIR:-/tmp}/ios_build.log"
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination "platform=iOS Simulator,id=$UDID" build > "$LOG" 2>&1
grep -E "error:|BUILD (SUCCEEDED|FAILED)" "$LOG"

APP_PATH=$(xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination "platform=iOS Simulator,id=$UDID" -showBuildSettings 2>/dev/null \
  | awk -F' = ' '/ CODESIGNING_FOLDER_PATH/{print $2; exit}')
xcrun simctl install "$UDID" "$APP_PATH"
xcrun simctl launch "$UDID" dev.seabat.cop
```

- バンドルID: `dev.seabat.cop`
- ビルドは内部で Gradle（`:sharedUI:embedAndSignAppleFrameworkForXcode`）を呼ぶ。同時に別の Gradle を動かさない

## 画面遷移マップ

まだ画面がない（起動すると中央に「C.O.P」と表示されるだけ）。画面を作るときに追記する。
