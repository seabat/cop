package dev.seabat.cop.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.sweets_shop_name
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 店名の入力欄。登録済みのお店のうち、入力した文字を含むものを候補として下に並べる
 *
 * @param isShopSelected 候補からお店を選んだ状態か。選んだ後は候補を出さない
 * @param hint 候補の下に出す案内。null なら出さない
 */
@Composable
fun ShopNameField(
    shopName: String,
    isShopSelected: Boolean,
    shops: List<Shop>,
    onShopNameChange: (String) -> Unit,
    onShopSelect: (Shop) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    state: SuggestTextState = rememberSuggestTextState(shopName)
) {
    val candidates =
        if (isShopSelected) emptyList() else shops.filter { it.name.contains(shopName.trim(), ignoreCase = true) }

    SuggestTextField(
        state = state,
        label = stringResource(Res.string.sweets_shop_name),
        // 同じ店名のお店を見分けられるように、地域も出す
        suggestions = candidates.map { Suggestion(id = it.id, name = it.name, detail = it.area) },
        hint = hint,
        onValueChange = onShopNameChange,
        onSelect = { id -> candidates.find { it.id == id }?.let(onShopSelect) },
        modifier = modifier
    )
}

@Preview
@Composable
private fun ShopNameFieldPreview() {
    CopTheme {
        ShopNameField(
            shopName = "パティスリー",
            isShopSelected = false,
            shops = listOf(Shop(id = 1, name = "パティスリー さくら", area = "東京")),
            onShopNameChange = {},
            onShopSelect = {},
            hint = "未登録の店名です。保存すると、お店にも登録します"
        )
    }
}
