package dev.seabat.cop.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.sweets_name
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 店名とスイーツ名の入力。スイーツを選ぶと、店名も入る
 *
 * @param onChange 今の値を受け取って、新しい値を返す処理を渡す
 * @param newShopHint 登録済みのお店につながらないときの案内。null なら出さない
 * @param newSweetsHint 登録済みのスイーツにつながらないときの案内。null なら出さない
 */
@Composable
fun ShopAndSweetsInput(
    value: ShopAndSweets,
    shops: List<Shop>,
    sweets: List<Sweets>,
    onChange: ((ShopAndSweets) -> ShopAndSweets) -> Unit,
    modifier: Modifier = Modifier,
    newShopHint: String? = null,
    newSweetsHint: String? = null
) {
    val shopNameState = rememberFormTextState(value.shopName)
    val sweetsNameState = rememberFormTextState(value.sweetsName)
    val candidates = value.sweetsCandidates(sweets)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        ShopNameField(
            shopName = value.shopName,
            isShopSelected = value.shopId != null,
            shops = shops,
            onShopNameChange = { text -> onChange { it.withShopName(text) } },
            onShopSelect = { shop -> onChange { it.withShop(shop) } },
            hint = newShopHint?.takeIf { value.isUnregisteredShop(shops) },
            state = shopNameState
        )
        SuggestTextField(
            state = sweetsNameState,
            label = stringResource(Res.string.sweets_name),
            suggestions = candidates.map { Suggestion(id = it.id, name = it.name, detail = it.shopName) },
            hint = newSweetsHint?.takeIf { value.isUnregisteredSweets(sweets) },
            onValueChange = { text -> onChange { it.withSweetsName(text) } },
            onSelect = { id ->
                candidates.find { it.id == id }?.let { selected ->
                    shopNameState.replace(selected.shopName)
                    onChange { it.withSweets(selected) }
                }
            }
        )
    }
}

@Preview
@Composable
private fun ShopAndSweetsInputPreview() {
    CopTheme {
        ShopAndSweetsInput(
            value = ShopAndSweets(shopId = 1, shopName = "パティスリー さくら", sweetsName = "いちご"),
            shops = emptyList(),
            sweets = listOf(Sweets(id = 1, name = "いちごのタルト", shopId = 1, shopName = "パティスリー さくら")),
            onChange = {}
        )
    }
}
