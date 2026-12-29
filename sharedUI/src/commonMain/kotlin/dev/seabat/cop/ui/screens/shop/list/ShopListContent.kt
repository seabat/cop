package dev.seabat.cop.ui.screens.shop.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.add_24px
import cop.sharedui.generated.resources.shop_add
import cop.sharedui.generated.resources.shop_empty
import cop.sharedui.generated.resources.store_24px
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.RatingStars
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** スイーツタブの「お店」に出す一覧 */
@Composable
fun ShopListContent(
    goToShopDetail: (Long) -> Unit,
    goToShopAdd: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShopListViewModelContract = koinViewModel<ShopListViewModel>()
) {
    val status by viewModel.shops.collectAsStateWithLifecycle()
    val bottomPadding = tabBarContentPadding()

    when (val current = status) {
        is RunStatus.Idle, is RunStatus.Loading -> AppProgress(modifier.padding(bottom = bottomPadding))
        is RunStatus.Error ->
            EmptyState(
                icon = Res.drawable.store_24px,
                message = current.message.orEmpty(),
                modifier = modifier.padding(bottom = bottomPadding)
            )
        is RunStatus.Success -> {
            val shops = current.data.orEmpty()
            if (shops.isEmpty()) {
                EmptyState(
                    icon = Res.drawable.store_24px,
                    message = stringResource(Res.string.shop_empty),
                    modifier = modifier.padding(bottom = bottomPadding),
                    actionLabel = stringResource(Res.string.shop_add),
                    onActionClick = goToShopAdd
                )
            } else {
                Box(modifier = modifier.fillMaxSize()) {
                    LazyColumn(
                        // 最後のカードが追加ボタンに隠れないよう、ボタンの高さも空ける
                        contentPadding =
                            PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = bottomPadding + 72.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(items = shops, key = { it.id }) { shop ->
                            ShopCard(shop = shop, onClick = { goToShopDetail(shop.id) })
                        }
                    }
                    FloatingActionButton(
                        onClick = goToShopAdd,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottomPadding)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.add_24px),
                            contentDescription = stringResource(Res.string.shop_add)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopCard(shop: Shop, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RecordImage(
                image = shop.imagePath,
                emptyIcon = Res.drawable.store_24px,
                modifier = Modifier.size(96.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = shop.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (shop.area.isNotEmpty()) {
                    Text(
                        text = shop.area,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                RatingStars(rating = shop.rating)
            }
        }
    }
}

@Preview
@Composable
private fun ShopListContentPreview() {
    CopTheme {
        ShopListContent(goToShopDetail = {}, goToShopAdd = {}, viewModel = MockShopListViewModel())
    }
}
