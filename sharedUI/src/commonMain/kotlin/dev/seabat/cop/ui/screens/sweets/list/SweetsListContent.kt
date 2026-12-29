package dev.seabat.cop.ui.screens.sweets.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.sort_24px
import cop.sharedui.generated.resources.sweets_add
import cop.sharedui.generated.resources.sweets_empty
import cop.sharedui.generated.resources.sweets_filter_all
import cop.sharedui.generated.resources.sweets_price_value
import cop.sharedui.generated.resources.sweets_sort
import cop.sharedui.generated.resources.sweets_sort_newest
import cop.sharedui.generated.resources.sweets_sort_rating
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.components.AddButton
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.AverageRating
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FavoriteButton
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.formatPrice
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val SweetsSort.label: StringResource
    get() =
        when (this) {
            SweetsSort.NEWEST -> Res.string.sweets_sort_newest
            SweetsSort.RATING -> Res.string.sweets_sort_rating
        }

/** スイーツタブの「スイーツ」に出す一覧 */
@Composable
fun SweetsListContent(
    goToSweetsDetail: (Long) -> Unit,
    goToSweetsAdd: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SweetsListViewModelContract = koinViewModel<SweetsListViewModel>()
) {
    val status by viewModel.state.collectAsStateWithLifecycle()
    val favoriteStatus by viewModel.favoriteStatus.collectAsStateWithLifecycle()
    val bottomPadding = tabBarContentPadding()

    when (val current = status) {
        is RunStatus.Idle, is RunStatus.Loading -> AppProgress(modifier.padding(bottom = bottomPadding))
        is RunStatus.Error ->
            EmptyState(
                icon = Res.drawable.cake_24px,
                message = current.message.orEmpty(),
                modifier = modifier.padding(bottom = bottomPadding)
            )
        is RunStatus.Success -> {
            val state = current.data ?: return
            if (state.sweets.isEmpty()) {
                EmptyState(
                    icon = Res.drawable.cake_24px,
                    message = stringResource(Res.string.sweets_empty),
                    modifier = modifier.padding(bottom = bottomPadding),
                    actionLabel = stringResource(Res.string.sweets_add),
                    onActionClick = goToSweetsAdd
                )
            } else {
                Box(modifier = modifier.fillMaxSize()) {
                    Column {
                        CategoryFilter(
                            categories = state.categories,
                            selectedCategoryId = state.selectedCategoryId,
                            onSelect = viewModel::selectCategory
                        )
                        SortMenu(
                            sort = state.sort,
                            onSelect = viewModel::selectSort,
                            modifier = Modifier.align(Alignment.End).padding(end = 8.dp)
                        )
                        // 絞り込みか並び順を変えたら、一覧の先頭から表示する
                        key(state.selectedCategoryId, state.sort) {
                            LazyColumn(
                                // 最後のカードが追加ボタンに隠れないよう、ボタンの高さも空ける
                                contentPadding =
                                    PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomPadding + 72.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(items = state.sweets, key = { it.id }) { sweets ->
                                    SweetsCard(
                                        sweets = sweets,
                                        onClick = { goToSweetsDetail(sweets.id) },
                                        onFavoriteChange = { viewModel.setFavorite(sweets.id, it) }
                                    )
                                }
                            }
                        }
                    }
                    AddButton(
                        description = stringResource(Res.string.sweets_add),
                        onClick = goToSweetsAdd,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottomPadding)
                    )
                }
            }
        }
    }

    if (favoriteStatus is RunStatus.Error) {
        MessageDialog(message = favoriteStatus.message.orEmpty(), onDismiss = viewModel::clearFavoriteError)
    }
}

@Composable
private fun CategoryFilter(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelect: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        item {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(Res.string.sweets_filter_all)) }
            )
        }
        items(items = categories, key = { it.id }) { category ->
            FilterChip(
                selected = category.id == selectedCategoryId,
                onClick = { onSelect(category.id) },
                label = { Text(category.name) }
            )
        }
    }
}

@Composable
private fun SortMenu(sort: SweetsSort, onSelect: (SweetsSort) -> Unit, modifier: Modifier = Modifier) {
    var isOpen by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        TextButton(onClick = { isOpen = true }) {
            Icon(
                painter = painterResource(Res.drawable.sort_24px),
                contentDescription = stringResource(Res.string.sweets_sort),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(sort.label))
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            SweetsSort.entries.forEach { item ->
                DropdownMenuItem(
                    text = { Text(stringResource(item.label)) },
                    onClick = {
                        isOpen = false
                        onSelect(item)
                    }
                )
            }
        }
    }
}

@Composable
private fun SweetsCard(
    sweets: Sweets,
    onClick: () -> Unit,
    onFavoriteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RecordImage(
                image = sweets.imagePath,
                emptyIcon = Res.drawable.cake_24px,
                modifier = Modifier.size(112.dp)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f).padding(start = 16.dp, top = 12.dp, bottom = 12.dp)
            ) {
                Text(
                    text = sweets.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sweets.shopName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val price = sweets.price?.let { stringResource(Res.string.sweets_price_value, formatPrice(it)) }
                Text(
                    text = listOfNotNull(sweets.categoryName.ifEmpty { null }, price).joinToString("・"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    // 文字を大きくしても値段が隠れないようにする
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                AverageRating(rating = sweets.rating)
            }
            FavoriteButton(isFavorite = sweets.isFavorite, onFavoriteChange = onFavoriteChange)
        }
    }
}

@Preview
@Composable
private fun SweetsListContentPreview() {
    CopTheme {
        SweetsListContent(goToSweetsDetail = {}, goToSweetsAdd = {}, viewModel = MockSweetsListViewModel())
    }
}
