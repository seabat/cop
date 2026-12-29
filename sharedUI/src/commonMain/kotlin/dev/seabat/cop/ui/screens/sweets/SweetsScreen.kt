package dev.seabat.cop.ui.screens.sweets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.screen_sweets_title
import cop.sharedui.generated.resources.segment_shop
import cop.sharedui.generated.resources.segment_sweets
import cop.sharedui.generated.resources.sweets_empty
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.screens.shop.list.MockShopListViewModel
import dev.seabat.cop.ui.screens.shop.list.ShopListContent
import dev.seabat.cop.ui.screens.shop.list.ShopListViewModel
import dev.seabat.cop.ui.screens.shop.list.ShopListViewModelContract
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** スイーツタブの表示の切り替え */
private enum class SweetsSegment(
    val label: StringResource
) {
    SWEETS(Res.string.segment_sweets),
    SHOP(Res.string.segment_shop)
}

@NavDestination(route = Screen.Sweets::class)
@NavEdge(to = Screen.ShopDetail::class, label = "お店の詳細へ")
@NavEdge(to = Screen.ShopEdit::class, label = "お店の登録へ")
@Composable
fun SweetsScreen(
    goToShopDetail: (Long) -> Unit,
    goToShopAdd: () -> Unit,
    modifier: Modifier = Modifier,
    shopListViewModel: ShopListViewModelContract = koinViewModel<ShopListViewModel>()
) {
    var segment by rememberSaveable { mutableStateOf(SweetsSegment.SWEETS) }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(title = stringResource(Res.string.screen_sweets_title))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            SweetsSegment.entries.forEachIndexed { index, item ->
                SegmentedButton(
                    selected = item == segment,
                    onClick = { segment = item },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = SweetsSegment.entries.size)
                ) {
                    Text(stringResource(item.label))
                }
            }
        }
        when (segment) {
            SweetsSegment.SWEETS ->
                EmptyState(
                    icon = Res.drawable.cake_24px,
                    message = stringResource(Res.string.sweets_empty),
                    modifier = Modifier.padding(bottom = tabBarContentPadding())
                )
            SweetsSegment.SHOP ->
                ShopListContent(
                    goToShopDetail = goToShopDetail,
                    goToShopAdd = goToShopAdd,
                    viewModel = shopListViewModel
                )
        }
    }
}

@NavPreview(route = Screen.Sweets::class, primary = true)
@Preview
@Composable
fun SweetsScreenPreview() {
    CopTheme {
        SweetsScreen(goToShopDetail = {}, goToShopAdd = {}, shopListViewModel = MockShopListViewModel())
    }
}
