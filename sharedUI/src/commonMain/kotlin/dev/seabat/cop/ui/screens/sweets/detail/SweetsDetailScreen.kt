package dev.seabat.cop.ui.screens.sweets.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.delete
import cop.sharedui.generated.resources.delete_24px
import cop.sharedui.generated.resources.edit
import cop.sharedui.generated.resources.edit_24px
import cop.sharedui.generated.resources.image_description
import cop.sharedui.generated.resources.link_24px
import cop.sharedui.generated.resources.store_24px
import cop.sharedui.generated.resources.sweets_category
import cop.sharedui.generated.resources.sweets_delete_message
import cop.sharedui.generated.resources.sweets_delete_title
import cop.sharedui.generated.resources.sweets_detail_title
import cop.sharedui.generated.resources.sweets_memo
import cop.sharedui.generated.resources.sweets_open_url
import cop.sharedui.generated.resources.sweets_price_label
import cop.sharedui.generated.resources.sweets_price_value
import cop.sharedui.generated.resources.sweets_shop
import cop.sharedui.generated.resources.sweets_size
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.AverageRating
import dev.seabat.cop.ui.components.ConfirmDialog
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.ExternalLinkRow
import dev.seabat.cop.ui.components.FavoriteButton
import dev.seabat.cop.ui.components.LinkRow
import dev.seabat.cop.ui.components.MemoSection
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.formatPrice
import dev.seabat.cop.ui.util.toOpenableUrl
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@NavDestination(route = Screen.SweetsDetail::class)
@NavEdge(to = Screen.SweetsEdit::class, label = "スイーツの編集へ")
@NavEdge(to = Screen.ShopDetail::class, label = "お店の詳細へ")
@Composable
fun SweetsDetailScreen(
    sweetsId: Long,
    onBackClick: () -> Unit,
    onDeleted: () -> Unit,
    goToEdit: () -> Unit,
    goToShopDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SweetsDetailViewModelContract = koinViewModel<SweetsDetailViewModel> { parametersOf(sweetsId) }
) {
    val sweetsStatus by viewModel.sweets.collectAsStateWithLifecycle()
    val deleteStatus by viewModel.deleteStatus.collectAsStateWithLifecycle()
    val favoriteStatus by viewModel.favoriteStatus.collectAsStateWithLifecycle()
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deleteStatus) {
        if (deleteStatus is RunStatus.Success) onDeleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.sweets_detail_title),
            onBackClick = onBackClick,
            actions = {
                sweetsStatus.data?.let { sweets ->
                    FavoriteButton(isFavorite = sweets.isFavorite, onFavoriteChange = viewModel::setFavorite)
                    IconButton(onClick = goToEdit) {
                        Icon(
                            painter = painterResource(Res.drawable.edit_24px),
                            contentDescription = stringResource(Res.string.edit)
                        )
                    }
                    IconButton(onClick = { isConfirmingDelete = true }) {
                        Icon(
                            painter = painterResource(Res.drawable.delete_24px),
                            contentDescription = stringResource(Res.string.delete)
                        )
                    }
                }
            }
        )
        when (val current = sweetsStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.cake_24px, message = current.message.orEmpty())
            is RunStatus.Success -> current.data?.let { SweetsDetail(sweets = it, goToShopDetail = goToShopDetail) }
        }
    }

    if (isConfirmingDelete) {
        ConfirmDialog(
            title = stringResource(Res.string.sweets_delete_title),
            message = stringResource(Res.string.sweets_delete_message),
            confirmLabel = stringResource(Res.string.delete),
            onConfirm = {
                isConfirmingDelete = false
                viewModel.delete()
            },
            onDismiss = { isConfirmingDelete = false }
        )
    }
    val error = listOf(deleteStatus, favoriteStatus).firstOrNull { it is RunStatus.Error }
    if (error != null) {
        MessageDialog(message = error.message.orEmpty(), onDismiss = viewModel::clearErrors)
    }
}

@Composable
private fun SweetsDetail(sweets: Sweets, goToShopDetail: (Long) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()
    ) {
        RecordImage(
            image = sweets.imagePath,
            emptyIcon = Res.drawable.cake_24px,
            contentDescription = stringResource(Res.string.image_description),
            iconSize = 64.dp,
            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = sweets.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            AverageRating(rating = sweets.rating)
            if (sweets.categoryName.isNotEmpty()) {
                DetailItem(label = stringResource(Res.string.sweets_category), value = sweets.categoryName)
            }
            sweets.price?.let { price ->
                DetailItem(
                    label = stringResource(Res.string.sweets_price_label),
                    value = stringResource(Res.string.sweets_price_value, formatPrice(price))
                )
            }
            if (sweets.size.isNotEmpty()) {
                DetailItem(label = stringResource(Res.string.sweets_size), value = sweets.size)
            }
            // お店が削除されていれば、移動先がないため店名だけを表示する
            if (sweets.shopId == null) {
                DetailItem(label = stringResource(Res.string.sweets_shop), value = sweets.shopName)
            }
        }
        val shopId = sweets.shopId
        if (shopId != null) {
            LinkRow(
                icon = Res.drawable.store_24px,
                label = stringResource(Res.string.sweets_shop),
                value = sweets.shopName,
                onClick = { goToShopDetail(shopId) }
            )
        }
        if (sweets.url.isNotEmpty()) {
            ExternalLinkRow(
                icon = Res.drawable.link_24px,
                label = stringResource(Res.string.sweets_open_url),
                value = sweets.url,
                uri = toOpenableUrl(sweets.url)
            )
        }
        if (sweets.memo.isNotEmpty()) {
            MemoSection(label = stringResource(Res.string.sweets_memo), memo = sweets.memo)
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.semantics(mergeDescendants = true) {}
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 72.dp)
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@NavPreview(route = Screen.SweetsDetail::class, primary = true)
@Preview
@Composable
fun SweetsDetailScreenPreview() {
    CopTheme {
        SweetsDetailScreen(
            sweetsId = 1,
            onBackClick = {},
            onDeleted = {},
            goToEdit = {},
            goToShopDetail = {},
            viewModel = MockSweetsDetailViewModel()
        )
    }
}
