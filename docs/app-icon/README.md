# アプリアイコンの元データ

アクリルケースに、チェリー・ブルーベリー・レモンメレンゲのカットパイが並ぶアイコンです。

| ファイル | 用途 |
|---|---|
| `generate_app_icon.py` | 下の SVG 4つを書き出す。絵を直すときはここを変える |
| `ios.svg` | iOS のアイコン |
| `android_foreground.svg` / `android_background.svg` | Android アダプティブアイコンの前景・背景 |
| `android_monochrome.svg` | Android 13 以降のテーマアイコン（単色） |
| `play_store_512.png` | Google Play の掲載用（512px） |
| `flatten_png.swift` | PNG の透過情報を外す（iOS のアイコンは透過不可） |
| `build_android_icons.swift` | Android の各解像度の PNG と XML を書き出す |

## 作り直す手順（macOS）

リポジトリの直下で実行します。

```bash
OUT=$(mktemp -d)
python3 docs/app-icon/generate_app_icon.py
for f in ios android_foreground android_background android_monochrome; do
  size=1536; [ "$f" = ios ] && size=1024
  sips -s format png -z $size $size "docs/app-icon/$f.svg" --out "$OUT/$f.png"
done

# iOS と Google Play
swift docs/app-icon/flatten_png.swift "$OUT/ios.png"
cp "$OUT/ios.png" iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png
sips -z 512 512 "$OUT/ios.png" --out docs/app-icon/play_store_512.png

# Android（preview.png で丸・角丸の切り抜きを確認できる）
swift docs/app-icon/build_android_icons.swift "$OUT/android_background.png" \
  "$OUT/android_foreground.png" "$OUT/android_monochrome.png" "$OUT" "$OUT/preview.png"
cp -R "$OUT/res/" androidApp/src/main/res/
```
