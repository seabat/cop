# Compose / KMP の落とし穴

Compose Multiplatform・Kotlin Coroutines で起きやすい不具合のパターンと、その回避規約。
`regression-patterns.md` の CHECK-N は個別の再発防止チェックで、本ファイルはそれらを一般化した規約。

## 副作用は LaunchedEffect / イベントハンドラの中で行う

コンポーザブル本体はリコンポジションのたびに何度でも再実行される。ナビゲーション
（`popBackStack()` 等）・ViewModel の処理呼び出し・スナックバー表示などの副作用を本体に直接書くと、
多重実行される（ramen-note で `popBackStack()` が二重実行され、タブごと pop された事例。CHECK-1）。

```kotlin
// ✅ 状態を key にした LaunchedEffect 内で呼ぶ
is RunStatus.Success -> LaunchedEffect(status) { onCompleted() }

// ❌ 本体で直接呼ぶ
is RunStatus.Success -> onCompleted()
```

## LaunchedEffect のキーに頻繁に変わる値を入れない

キーが変わるたびに実行中の処理はキャンセルされ再起動される。Flow で1件ずつ追加されるリストの
State などをキーに含めると、処理が途中で打ち切られ続ける（ramen-note で一覧の自動スクロールが壊れた事例）。
キーは「処理をやり直すべき入力」だけにし、途中の状態は処理の中で待つ・読む。

## AndroidView に置く View は枠で切り取る

`AndroidView` は中身を枠で切り取らない。自分で背景を塗る View（`WebView` など）は枠の外まで描かれ、周りの部品を
隠すことがある（ページが描かれる前の白い背景で、タイトルと「戻る」が隠れた事例）。`Modifier.clipToBounds()` を付ける。

## コルーチンのスコープ

- `GlobalScope` を使わない。ViewModel では `viewModelScope`、Composable では `LaunchedEffect` /
  `rememberCoroutineScope()` を使う
- `runBlocking` を本番コードで使わない（メインスレッドをブロックする）
- 重い処理・I/O は `Dispatchers.Default` / `Dispatchers.IO` で行う

## 状態の購読と remember

- Composable で `StateFlow` を購読するときは `collectAsStateWithLifecycle()` を使う
  （画面が非表示の間も購読し続けないため）
- 引数から計算する値を `remember` するときは、その引数をキーに含める（`remember(id) { … }`）
- `LazyColumn` / `LazyRow` の `items` には安定した `key` を渡す（並べ替え・削除時の状態の取り違えを防ぐ）

## 画面の間でアプリ全体の置き場所を通してデータを渡すとき

撮った画像などを、アプリ全体で1つの置き場所（`PageCaptureResult` のような `object`）を通して渡すと、置き場所は
どの画面の分かを覚えていない。次の2つを守る。

- **画面が閉じる途中では、相手の画面を開かない**。開く処理で、呼び出し元の画面が `RESUMED` 以上かを確かめる
  （引数のない遷移は `dropUnlessResumed` でよい）
- **相手の画面を開くときに、置き場所の前のデータを消す**。受け取った側も、受け取ったら消す

閉じる途中の予約の画面から撮影画面を開くと、撮った画像の受け取り手がいなくなり、次に開いた別の予約に入った。

```kotlin
// ✅ MainNavigation の予約の登録・編集
goToPageCapture = { url ->
    if (entry.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
        PageCaptureResult.clear()
        navController.navigate(Screen.PageCapture(url)) { launchSingleTop = true }
    }
}
```

## 表示中のページの画像と URL を組にするとき

WebView の URL のプロパティは、画面に前のページが残っているうちに移動先の URL を返すことがある。撮った画像と
組にする URL には使わない。

- **Android**: `webView.url` を使わない（Pixel 7a では約0.1秒早く移動先へ替わる）。`doUpdateVisitedHistory` の後に
  `postVisualStateCallback` で描けるのを待って控えた URL を使い、画面を写した後に控えが替わっていたら写し直す。
  `onPageCommitVisible` は pushState などのページ内の移動では呼ばれないため、控えるきっかけにしない
- **iOS**: `webView.URL`（読み込みの途中）と `backForwardList.currentItem`（「前のページ」で戻る途中）を使わない。
  ページ自身から `location.href` を、待つ時間に上限を付けて取る。ユーザーが見ているページは
  `WKSnapshotConfiguration.afterScreenUpdates = false` で写す（描かれるのを待つと、移動先が写る）
- iOS では、この形でも「前のページ」の直後（約0.15秒）に撮ると画像と URL が食い違うことがある

実装は `WebPageView.android.kt` / `WebPageView.ios.kt`。

---

## 判定基準

**チェック対象ファイル**: `sharedUI/src/**` および `sharedLogic/src/**` の `*.kt` のうち、Composable・
ViewModel・コルーチンを扱うもの（`@Composable`・`LaunchedEffect`・`viewModelScope`・`launch`・
`Flow` を含むもの）

| ID | 区分 | チェック項目 |
|---|---|---|
| CK-1 | 必須 | 追加・変更した副作用（ナビゲーション・ViewModel の処理呼び出し・スナックバー表示等）がコンポーザブル本体で直接実行されていない（`LaunchedEffect` かイベントハンドラ内にある） |
| CK-2 | 必須 | `LaunchedEffect` のキーに、頻繁に変化する値（逐次追加されるリストの State 等）が含まれておらず、処理が途中で打ち切られる構造になっていない |
| CK-3 | 必須 | `GlobalScope` / `runBlocking` を本番コードで使っていない |
| CK-4 | 推奨 | Composable での `StateFlow` 購読に `collectAsStateWithLifecycle()` を使っている |
| CK-5 | 推奨 | 引数から計算する値の `remember` に、その引数がキーとして含まれている |
| CK-6 | 推奨 | 重い処理・I/O がメインスレッドで実行されていない |
| CK-7 | 推奨 | `LazyColumn` / `LazyRow` の `items` に安定した `key` を渡している |
| CK-8 | 推奨 | `AndroidView` に自分で背景を塗る View（`WebView` など）を置くとき、`clipToBounds()` を付けている |
| CK-9 | 必須 | アプリ全体で1つの置き場所を通して画面の間でデータを渡すとき、閉じる途中の画面からは相手の画面を開かず、相手の画面を開くときに置き場所の前のデータを消している |
| CK-10 | 推奨 | WebView の画像と URL を組にするとき、`webView.url`（Android）や `webView.URL`・`backForwardList.currentItem`（iOS）を使わず、Android は描けるようになったページの URL を控えて使い、iOS はページ自身の `location.href` を使っている |
