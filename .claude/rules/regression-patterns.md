# 過去のデグレ再発防止パターン

実際に発生したデグレの原因と再発防止策を蓄積する。**このファイルは二重の役割を持つ**。

- **予防**: 該当箇所を新規実装・変更する前に読み、同じ原因を作り込まないようにする
- **検知**: ルール検査（pre-commit・レビュー）が他のルールと同様に
  このファイルを読み込み、差分が各チェック項目に抵触していないか照合する（commit 時は pre-commit 経由）

新たなデグレが発生した際は、本ファイルに `CHECK-N` セクションを追記して蓄積していく。
各セクションには「チェック対象ファイル」を明記すること（ルール検査はこの記述を
読んで対象判定を行うため、このファイルへの追記だけで完結する）。

## 判定基準

**チェック対象ファイル**: 各 `CHECK-N` セクションの「チェック対象ファイル」欄に従う。

**区分**: 各 `CHECK-N` の確認項目（`N-A`、`N-B`、…）はすべて**必須**とする。ただし項目内で
「⚠️ 要確認」と明記されたパターンは推奨（WARN）、「明示的なガード節がなくても PASS」と明記された
仕様上の確認済み事項はその記述に従う。

---

## CHECK-1: RunStatus.Success 完了コールバックの LaunchedEffect ラップ

**チェック対象ファイル**:
`onCompleted: () -> Unit` / `onBackClick` など、呼び出し元でナビゲーション（`popBackStack()` 等）を
行うコールバックを引数に持つ `*Screen.kt` 全般。特に `RunStatus<T>` を購読し、`Success` 時に
そのコールバックを呼ぶ画面（登録・編集の画面など）。

**背景**: 参考元の ramen-note の `AddAreaScreen.kt` で、`RunStatus.Success` になった際に `onCompleted()`
（= `navController.popBackStack()`）を `LaunchedEffect` で囲まずコンポーザブル本体で直接呼んでいた。
副作用がリコンポジションのたびに再実行されうるため、`popBackStack()` が二重実行され、
`Note` タブごと pop されて `Home` タブへ意図せず遷移し、遷移後の画面が空白になるデグレが発生した
（2026-09-23、AddAreaScreen / AddShopScreen / EditAreaSortScreen の3箇所で同一パターンを確認）。

**確認項目（すべて満たすこと）**:

### 1-A: `RunStatus.Success` 分岐内でのコールバック呼び出しが `LaunchedEffect` で囲まれていること

```kotlin
// ✅ 正しい（state を key にした LaunchedEffect 内で呼ぶ）
is RunStatus.Success -> {
    LaunchedEffect(addStatus) {
        onCompleted()
    }
}

// ❌ 誤り（コンポーザブル本体で副作用を直接実行。リコンポジションのたびに
//          再実行され、ナビゲーションコールバックが二重・多重実行されうる）
is RunStatus.Success -> {
    onCompleted()
}
```

**理由**: Compose ではコンポーザブル本体は何度でも再実行されうる。`RunStatus.Success` が
StateFlow に保持されたまま何らかの理由で再コンポジションが走ると、`LaunchedEffect` なしでは
副作用（ここではナビゲーション呼び出し）が毎回再実行される。`popBackStack()` が意図せず
複数回呼ばれると、想定より多くのバックスタックエントリが pop され、タブ画面（`Note` 等）ごと
pop されて別タブに着地し、遷移先が不整合な状態（空白画面）になることがある。

### 1-B: `LaunchedEffect` のキーに該当する `RunStatus` の State 自体（または同等に変化する値）が使われていること

```kotlin
// ✅ 正しい
LaunchedEffect(addStatus) { onCompleted() }

// ⚠️ 要確認（Unit key だと画面初回表示時にしか発火しないため、
//           ボタン押下 → Success 遷移のタイミングによっては動作しないことがある）
LaunchedEffect(Unit) { onCompleted() }
```

**注意**: `RunStatus<T>` を購読して `Success` 時に `onCompleted` 等のナビゲーション系コールバックを
呼ぶ画面を新規追加・変更した場合、必ず本チェックを実行すること（`*Screen.kt` 全般が対象）。
