# コーディング規約

クリーンアーキテクチャ + MVVM の3層構造（`UI → Domain → Data`）における各要素の実装規約。
各層は **Contract（インターフェース）** を介して依存する（実装クラスを直接参照しない）。

## 各レイヤーの規約

- **ViewModel**: Contract + 実装 + Mock の3点セット。状態は `MutableStateFlow`（private）+ `StateFlow`（public）。UseCase の Contract に依存する
- **UseCase**: Contract + 実装。単一責任（1操作）。`operator fun invoke()` で呼び出し。結果は `RunStatus<T>` でラップ
- **Repository**: Contract + 実装。Entity ↔ Domain モデル変換を担当。DataSource の Contract に依存する
- **DataSource**: プラットフォーム固有処理は `expect/actual` + Contract パターン（詳細は `.claude/rules/platform-specific.md`）
- **Database（Room）**: DB の定義は `CopDatabase.common.kt`。**ストア公開までは作り直しを許す**（`fallbackToDestructiveMigration`）。公開時にこれを外し、以後はマイグレーションを必須にする

## ファイル命名規則

- **expect/actual**: `Xxxx.common.kt` / `Xxxx.android.kt` / `Xxxx.ios.kt`
- **ViewModel**: `XxxxViewModelContract.kt` / `XxxxViewModel.kt` / `MockXxxxViewModel.kt`
- **UseCase**: `XxxxUseCaseContract.kt` / `XxxxUseCase.kt`
- **Repository**: `XxxxRepositoryContract.kt` / `XxxxRepository.kt`

---

## 判定基準

**チェック対象ファイル**: `*ViewModel.kt` / `*ViewModelContract.kt` / `Mock*ViewModel.kt` / `*UseCase.kt` /
`*UseCaseContract.kt` / `*Repository.kt` / `*RepositoryContract.kt` / `*DataSource*.kt` / `*.common.kt` /
`*.android.kt` / `*.ios.kt` / Room の `*Entity.kt` / `*Dao.kt` / `CopDatabase*.kt` / `DataModule.common.kt`

| ID | 区分 | チェック項目 |
|---|---|---|
| CC-1 | 必須 | 新規 ViewModel に Contract・実装・Mock の3点セットが揃っている |
| CC-2 | 必須 | ViewModel の状態が private `MutableStateFlow` + public `StateFlow` で公開されている |
| CC-3 | 必須 | UseCase が Contract + 実装で、`operator fun invoke()` で呼び出し、結果を `RunStatus<T>` でラップしている |
| CC-4 | 必須 | Repository が Contract + 実装で、Entity ↔ Domain モデル変換を担っている |
| CC-5 | 必須 | 各層が Contract 経由で依存し、実装クラスを直接参照していない |
| CC-6 | 必須 | ファイル命名規則（`Xxxx.common.kt` / `XxxxViewModelContract.kt` 等）に沿っている |
| CC-7 | 必須 | Room の Entity・スキーマを変更した場合、DB バージョンの更新が差分に含まれている。`fallbackToDestructiveMigration` を外した後（ストア公開後）は、マイグレーションの追加も含まれている |
| CC-8 | 推奨 | UseCase が単一責任（1操作）になっている |
