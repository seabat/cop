# 機密情報の管理

COP は API キーを使わない（外部サービスは Firebase Crashlytics のみ）。

- `local.properties`・`.env`・署名鍵（`*.jks` / `*.keystore`）はコミットしない（`.gitignore` 済み）
- Firebase の設定ファイル（`androidApp/google-services.json`・`iosApp/iosApp/GoogleService-Info.plist`）は
  アプリに同梱される値なので Git で管理する。内容は Firebase コンソールから取得したものを開発者が置く
- 上の設定ファイルと `local.properties`・`.env` は、Claude Code からの編集を Hooks でブロックしている
- API キーが必要になったら、ramen-note の `BuildSecrets`（`local.properties` から生成する方式）を参考に仕組みを足し、本ルールを更新する

---

## 判定基準

**チェック対象ファイル**: 差分に含まれるすべてのファイル（秘密情報はどこにでも混入しうるため）

| ID | 区分 | チェック項目 |
|---|---|---|
| SEC-1 | 必須 | 追加・変更行に API キーやトークンらしき文字列リテラルが直接書かれていない（上記の Firebase の設定ファイルを除く） |
| SEC-2 | 必須 | 差分に `local.properties` / `.env` / `*.jks` / `*.keystore` が含まれていない |
| SEC-3 | 推奨 | Firebase の設定ファイルの変更が、意図したもの（開発者による差し替え）である |
