package dev.seabat.cop.ui.screens.shop.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.page_capture_failed
import cop.sharedui.generated.resources.save
import cop.sharedui.generated.resources.shop_add_title
import cop.sharedui.generated.resources.shop_area
import cop.sharedui.generated.resources.shop_edit_title
import cop.sharedui.generated.resources.shop_map_url
import cop.sharedui.generated.resources.shop_memo
import cop.sharedui.generated.resources.shop_name
import cop.sharedui.generated.resources.shop_phone
import cop.sharedui.generated.resources.shop_rating
import cop.sharedui.generated.resources.shop_url
import cop.sharedui.generated.resources.store_24px
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.components.ImageInput
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.RatingInput
import dev.seabat.cop.ui.components.WebPageCapturePanel
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * お店の登録・編集画面
 *
 * @param shopId 編集するお店。新しく登録するときは [Screen.ShopEdit.NEW_SHOP_ID]
 */
@NavDestination(route = Screen.ShopEdit::class)
@Composable
fun ShopEditScreen(
    shopId: Long,
    onBackClick: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShopEditViewModelContract = koinViewModel<ShopEditViewModel> { parametersOf(shopId) }
) {
    val loadStatus by viewModel.loadStatus.collectAsStateWithLifecycle()
    val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()
    val pageCapture by viewModel.pageCapture.collectAsStateWithLifecycle()
    val isNew = shopId == Screen.ShopEdit.NEW_SHOP_ID

    LaunchedEffect(saveStatus) {
        if (saveStatus is RunStatus.Success) onCompleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(if (isNew) Res.string.shop_add_title else Res.string.shop_edit_title),
            onBackClick = onBackClick
        )
        when (val current = loadStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.store_24px, message = current.message.orEmpty())
            is RunStatus.Success -> {
                // お店は保存済みなので、画像を作っている間は入力欄を残さない
                when (val capture = pageCapture) {
                    is ShopPageCapture.Capturing ->
                        WebPageCapturePanel(
                            url = capture.url,
                            onCaptured = viewModel::onPageCaptured,
                            onFailed = viewModel::onPageCaptureFailed,
                            onSkipClick = viewModel::finishWithoutImage
                        )
                    else -> ShopEditForm(viewModel = viewModel, saveStatus = saveStatus)
                }
            }
        }
    }

    (pageCapture as? ShopPageCapture.Failed)?.let {
        MessageDialog(
            message = stringResource(Res.string.page_capture_failed, it.message),
            onDismiss = viewModel::finishWithoutImage
        )
    }
}

@Composable
private fun ShopEditForm(
    viewModel: ShopEditViewModelContract,
    saveStatus: RunStatus<Long>,
    modifier: Modifier = Modifier
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val image by viewModel.image.collectAsStateWithLifecycle()
    val importStatus by viewModel.importStatus.collectAsStateWithLifecycle()
    val isImporting = importStatus is RunStatus.Loading
    val isSaving = saveStatus is RunStatus.Loading || saveStatus is RunStatus.Success

    Column(modifier = modifier.fillMaxSize().navigationBarsPadding().imePadding()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            ImageInput(
                image = image.preview,
                imageUrl = form.imageUrl,
                emptyIcon = Res.drawable.store_24px,
                isImporting = isImporting,
                importError = importStatus.message,
                onImagePick = viewModel::importImage,
                onUrlSubmit = viewModel::importImageFromUrl,
                onRemoveClick = viewModel::removeImage
            )
            FormTextField(
                initialValue = form.name,
                onValueChange = { text -> viewModel.updateForm { it.copy(name = text) } },
                label = stringResource(Res.string.shop_name)
            )
            FormTextField(
                initialValue = form.area,
                onValueChange = { text -> viewModel.updateForm { it.copy(area = text) } },
                label = stringResource(Res.string.shop_area)
            )
            Text(
                text = stringResource(Res.string.shop_rating),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RatingInput(rating = form.rating, onRatingChange = { rating -> viewModel.updateForm { it.copy(rating = rating) } })
            FormTextField(
                initialValue = form.phoneNumber,
                onValueChange = { text -> viewModel.updateForm { it.copy(phoneNumber = text) } },
                label = stringResource(Res.string.shop_phone),
                keyboardType = KeyboardType.Phone
            )
            FormTextField(
                initialValue = form.url,
                onValueChange = { text -> viewModel.updateForm { it.copy(url = text) } },
                label = stringResource(Res.string.shop_url),
                keyboardType = KeyboardType.Uri
            )
            FormTextField(
                initialValue = form.mapUrl,
                onValueChange = { text -> viewModel.updateForm { it.copy(mapUrl = text) } },
                label = stringResource(Res.string.shop_map_url),
                keyboardType = KeyboardType.Uri
            )
            FormTextField(
                initialValue = form.memo,
                onValueChange = { text -> viewModel.updateForm { it.copy(memo = text) } },
                label = stringResource(Res.string.shop_memo),
                isSingleLine = false
            )
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            if (saveStatus is RunStatus.Error) {
                Text(
                    text = saveStatus.message.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Button(
                onClick = viewModel::save,
                enabled = form.canSave && !isImporting && !isSaving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(stringResource(Res.string.save))
            }
        }
    }
}

@NavPreview(route = Screen.ShopEdit::class, primary = true)
@Preview
@Composable
fun ShopEditScreenPreview() {
    CopTheme {
        ShopEditScreen(
            shopId = Screen.ShopEdit.NEW_SHOP_ID,
            onBackClick = {},
            onCompleted = {},
            viewModel = MockShopEditViewModel()
        )
    }
}
