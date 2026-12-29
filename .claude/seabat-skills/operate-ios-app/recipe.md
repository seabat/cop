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

起動するとホームが開く。中身があるのはスイーツ・お店・設定で、ほかの画面には空の案内だけが出る。

| 画面 | 行き方 | 戻り方 |
|---|---|---|
| ホーム・予約・スイーツ・レポート | タブバーの同名のタブ | － |
| スイーツの一覧 | `スイーツ` タブ（上部の `スイーツ` が選ばれた状態で開く） | タブで移る |
| スイーツの登録 | スイーツの一覧の `スイーツを登録`（0件なら中央のボタン、1件以上なら右下の「+」） | `戻る` ボタンか左端からのスワイプ |
| スイーツの詳細 | スイーツの一覧のカード | `戻る` ボタンか左端からのスワイプ |
| スイーツの編集 | スイーツの詳細の `編集`（鉛筆） | `戻る` ボタンか左端からのスワイプ |
| お店の一覧 | `スイーツ` タブ → 上部の `お店` | タブで移る |
| お店の登録 | お店の一覧の `お店を登録`（0件なら中央のボタン、1件以上なら右下の「+」） | `戻る` ボタンか左端からのスワイプ |
| お店の詳細 | お店の一覧のカード、またはスイーツの詳細の `お店` の行 | `戻る` ボタンか左端からのスワイプ |
| お店の編集 | お店の詳細の `編集`（鉛筆） | `戻る` ボタンか左端からのスワイプ |
| 設定 | ホーム右上の `設定`（歯車） | `戻る` ボタンか左端からのスワイプ |
| 種類の管理 | 設定の `種類の管理` | `戻る` ボタンか左端からのスワイプ |

- タブバーはタブの一番上の画面にだけ出る（スイーツ・お店の登録・詳細・編集、設定、種類の管理では隠れる）
- 画面名とタブ名は同じ文字のため、タブを押すときは下にあるほうを選ぶ

## スイーツの一覧・登録・編集

- 絞り込みのチップは、スイーツがある種類だけが出る。並べ替えは右上の `並べ替え`（`新しい順` / `評価順`）
- メニューやダイアログが閉じる途中のタップは無視される。閉じたことを確かめてから次を押す
- スイーツ名と店名が空の間は `保存` を押せない。種類は初めから `その他` が選ばれている
- 店名の欄の下に、登録済みのお店が候補として出る。未登録の店名で保存すると、お店にも登録される
- 値段は数字だけを受け付ける。画像の取り込み方は「お店の登録・編集」と同じ
- 種類の管理では、`その他` に編集と削除のボタンが出ない。右下の「+」に隠れた行は、上へスクロールして押す

## お店の登録・編集

- 保存すると、登録は一覧へ、編集は詳細へ戻る。店名が空の間は `保存` を押せない
- 画像は `写真`・`カメラ`・`URL` のどれかから取り込む。取り込むと `画像を外す` が出る
- `URL` は https の画像だけを受け付ける。確認には `https://www.gstatic.com/webp/gallery/1.jpg` を使える
- 写真の選択画面では、写真を1枚押すと閉じて取り込まれる
- カメラは許可のダイアログが出る。やり直すときは `xcrun simctl privacy <UDID> reset camera dev.seabat.cop`。
  シミュレータではカメラの画面は開くが、シャッターが効かないため、撮影は実機で確認する
- キーボードが日本語だと、送った英字はかなに変換される。URL は `xcrun simctl pbcopy <UDID>` で
  クリップボードに入れ、入力欄を長押しして貼り付ける
- 保存した画像はアプリのデータ領域の `Documents/images` にある（お店やスイーツを削除すると消える）
