package dev.seabat.cop.ui.screens.sweets.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.sweets_shop_name
import cop.sharedui.generated.resources.sweets_shop_new_hint
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 店名の入力欄。登録済みのお店のうち、入力した文字を含むものを候補として下に並べる
 *
 * @param isShopSelected 候補からお店を選んだ状態か。選んだ後は候補を出さない
 * @param isNewShop 保存すると、お店も新しく登録されるか
 */
@Composable
fun ShopNameField(
    shopName: String,
    isShopSelected: Boolean,
    isNewShop: Boolean,
    shops: List<Shop>,
    onShopNameChange: (String) -> Unit,
    onShopSelect: (Shop) -> Unit,
    modifier: Modifier = Modifier
) {
    // 入力欄の文字は入力欄自身が持つため、候補を選んだら入力欄を作り直して店名を入れる
    var initialName by remember { mutableStateOf(shopName) }
    var selectCount by remember { mutableIntStateOf(0) }
    val suggestions =
        if (isShopSelected) emptyList() else shops.filter { it.name.contains(shopName.trim(), ignoreCase = true) }

    // 入力欄だけでなく候補と案内も、キーボードに隠れない位置まで動かす
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var isFocused by remember { mutableStateOf(false) }
    val imeHeight = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(isFocused, imeHeight, suggestions.isEmpty(), isNewShop) {
        if (isFocused) bringIntoViewRequester.bringIntoView()
    }

    Column(
        modifier =
            modifier
                .bringIntoViewRequester(bringIntoViewRequester)
                .onFocusChanged { isFocused = it.hasFocus }
    ) {
        key(selectCount) {
            FormTextField(
                initialValue = initialName,
                onValueChange = onShopNameChange,
                label = stringResource(Res.string.sweets_shop_name)
            )
        }
        if (suggestions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = suggestions, key = { it.id }) { shop ->
                    SuggestionChip(
                        onClick = {
                            initialName = shop.name
                            selectCount++
                            onShopSelect(shop)
                        },
                        // 同じ店名のお店を見分けられるように、地域も出す
                        label = { Text(if (shop.area.isEmpty()) shop.name else "${shop.name}（${shop.area}）") }
                    )
                }
            }
        }
        if (isNewShop) {
            Text(
                text = stringResource(Res.string.sweets_shop_new_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun ShopNameFieldPreview() {
    CopTheme {
        ShopNameField(
            shopName = "パティスリー",
            isShopSelected = false,
            isNewShop = true,
            shops = listOf(Shop(id = 1, name = "パティスリー さくら", area = "東京")),
            onShopNameChange = {},
            onShopSelect = {}
        )
    }
}
