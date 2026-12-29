package dev.seabat.cop.ui.screens.shop.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.call_24px
import cop.sharedui.generated.resources.delete
import cop.sharedui.generated.resources.delete_24px
import cop.sharedui.generated.resources.edit
import cop.sharedui.generated.resources.edit_24px
import cop.sharedui.generated.resources.image_description
import cop.sharedui.generated.resources.link_24px
import cop.sharedui.generated.resources.open_failed
import cop.sharedui.generated.resources.place_24px
import cop.sharedui.generated.resources.shop_call
import cop.sharedui.generated.resources.shop_delete_message
import cop.sharedui.generated.resources.shop_delete_title
import cop.sharedui.generated.resources.shop_detail_title
import cop.sharedui.generated.resources.shop_memo
import cop.sharedui.generated.resources.shop_open_map
import cop.sharedui.generated.resources.shop_open_url
import cop.sharedui.generated.resources.store_24px
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.ConfirmDialog
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.RatingStars
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.toOpenableUrl
import dev.seabat.cop.ui.util.toTelUri
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@NavDestination(route = Screen.ShopDetail::class)
@NavEdge(to = Screen.ShopEdit::class, label = "お店の編集へ")
@Composable
fun ShopDetailScreen(
    shopId: Long,
    onBackClick: () -> Unit,
    onDeleted: () -> Unit,
    goToEdit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShopDetailViewModelContract = koinViewModel<ShopDetailViewModel> { parametersOf(shopId) }
) {
    val shopStatus by viewModel.shop.collectAsStateWithLifecycle()
    val deleteStatus by viewModel.deleteStatus.collectAsStateWithLifecycle()
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deleteStatus) {
        if (deleteStatus is RunStatus.Success) onDeleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.shop_detail_title),
            onBackClick = onBackClick,
            actions = {
                if (shopStatus is RunStatus.Success) {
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
        when (val current = shopStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.store_24px, message = current.message.orEmpty())
            is RunStatus.Success -> current.data?.let { ShopDetail(shop = it) }
        }
    }

    if (isConfirmingDelete) {
        ConfirmDialog(
            title = stringResource(Res.string.shop_delete_title),
            message = stringResource(Res.string.shop_delete_message),
            confirmLabel = stringResource(Res.string.delete),
            onConfirm = {
                isConfirmingDelete = false
                viewModel.delete()
            },
            onDismiss = { isConfirmingDelete = false }
        )
    }
    if (deleteStatus is RunStatus.Error) {
        MessageDialog(message = deleteStatus.message.orEmpty(), onDismiss = viewModel::clearDeleteError)
    }
}

@Composable
private fun ShopDetail(shop: Shop, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    var isOpenFailed by remember { mutableStateOf(false) }

    // 開けるアプリがない・形式が正しくないときは、落ちずに知らせる
    fun open(uri: String?) {
        isOpenFailed = uri == null || runCatching { uriHandler.openUri(uri) }.isFailure
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()
    ) {
        RecordImage(
            image = shop.imagePath,
            emptyIcon = Res.drawable.store_24px,
            contentDescription = stringResource(Res.string.image_description),
            iconSize = 64.dp,
            modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = shop.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            RatingStars(rating = shop.rating)
            if (shop.area.isNotEmpty()) {
                Text(
                    text = shop.area,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (shop.phoneNumber.isNotEmpty()) {
            LinkRow(Res.drawable.call_24px, stringResource(Res.string.shop_call), shop.phoneNumber) {
                open(toTelUri(shop.phoneNumber))
            }
        }
        if (shop.url.isNotEmpty()) {
            LinkRow(Res.drawable.link_24px, stringResource(Res.string.shop_open_url), shop.url) {
                open(toOpenableUrl(shop.url))
            }
        }
        if (shop.mapUrl.isNotEmpty()) {
            LinkRow(Res.drawable.place_24px, stringResource(Res.string.shop_open_map), shop.mapUrl) {
                open(toOpenableUrl(shop.mapUrl))
            }
        }
        if (shop.memo.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.shop_memo),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = shop.memo, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    if (isOpenFailed) {
        MessageDialog(message = stringResource(Res.string.open_failed), onDismiss = { isOpenFailed = false })
    }
}

@Composable
private fun LinkRow(
    icon: DrawableResource,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@NavPreview(route = Screen.ShopDetail::class, primary = true)
@Preview
@Composable
fun ShopDetailScreenPreview() {
    CopTheme {
        ShopDetailScreen(
            shopId = 1,
            onBackClick = {},
            onDeleted = {},
            goToEdit = {},
            viewModel = MockShopDetailViewModel()
        )
    }
}
