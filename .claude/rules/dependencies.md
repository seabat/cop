# 依存バージョン管理

**バージョンの唯一の正は `gradle/libs.versions.toml`。** 他のファイルにバージョン番号を転記しない。
最新の安定版を使う。上げられないバージョンは今のところない。

## 注意が必要な設定

### `ksp.allow.all.target.configuration=true`（`gradle.properties`）

compose-nav-graph 0.3.0 は、KMP で廃止予定の `ksp` 構成に依存を足す。KSP 2.3.10 以降は、これを既定でエラーにする。

```
The 'ksp' configuration is deprecated in Kotlin Multiplatform projects.
```

この設定で警告に下げている。KSP がこの設定を廃止したら compose-nav-graph は動かなくなる。そのときは、
**Kotlin / KSP を下げずに compose-nav-graph を外す**（開発用の補助ツールで、アプリの機能ではないため）。
外すときは `navgraph-preview.md` の NAV-2 も外す。compose-nav-graph を上げたら、この設定が不要になったかを確かめる。

## バージョン更新時の手順

### 1. 最新の安定版を調べる

```bash
curl -s https://repo1.maven.org/maven2/<group を / 区切り>/<artifact>/maven-metadata.xml \
  | grep -o '<version>[^<]*' | sed 's/<version>//' \
  | grep -Ev 'alpha|beta|rc|RC|Beta|dev|M[0-9]|eap' | tail -5
# Google Maven は https://dl.google.com/dl/android/maven2/ に差し替え
```

### 2. 検証（iOS を必ず含める）

```bash
./gradlew ktlintCheck :androidApp:assembleDebug \
          :sharedLogic:allTests :sharedUI:allTests \
          :sharedUI:generatePreviewGallery \
          :sharedUI:linkDebugFrameworkIosSimulatorArm64
```

- **iOS のリンクまで通すこと**。KMP ライブラリの klib がプロジェクトより新しい Kotlin でビルドされていると、
  Android は成功しても iOS だけ `KLIB resolver: Could not find ...` で失敗する
- テストは `allTests` を使う（`:androidApp:testDebugUnitTest` は何も実行しない）

## その他の対応関係

- **AGP ↔ Gradle**: AGP を上げたら、必要な Gradle の版を確認して `gradle-wrapper.properties` も更新する
- **Room ↔ androidx.sqlite**: Room の POM が参照する `sqlite` のバージョンを確認する

---

## 判定基準

**チェック対象ファイル**: `gradle/libs.versions.toml`、`gradle/wrapper/gradle-wrapper.properties`、`gradle.properties`

| ID | 区分 | チェック項目 |
|---|---|---|
| DEP-1 | 必須 | compose-nav-graph を使っている間、`ksp.allow.all.target.configuration=true` が消えていない |
| DEP-2 | 必須 | AGP を上げた場合、Gradle wrapper がその要件を満たしている |
| DEP-3 | 推奨 | バージョン更新の検証が iOS のリンク（`linkDebugFrameworkIosSimulatorArm64`）まで行われたことが報告・commit メッセージ等で示されている |
