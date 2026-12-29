package dev.seabat.cop.ui.screens.sweets.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.save
import cop.sharedui.generated.resources.sweets_add_title
import cop.sharedui.generated.resources.sweets_category
import cop.sharedui.generated.resources.sweets_edit_title
import cop.sharedui.generated.resources.sweets_memo
import cop.sharedui.generated.resources.sweets_name
import cop.sharedui.generated.resources.sweets_price
import cop.sharedui.generated.resources.sweets_shop_new_hint
import cop.sharedui.generated.resources.sweets_size
import cop.sharedui.generated.resources.sweets_url
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.components.ImageInput
import dev.seabat.cop.ui.components.ShopNameField
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.toPriceInput
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * スイーツの登録・編集画面
 *
 * @param sweetsId 編集するスイーツ。新しく登録するときは [Screen.SweetsEdit.NEW_SWEETS_ID]
 */
@NavDestination(route = Screen.SweetsEdit::class)
@Composable
fun SweetsEditScreen(
    sweetsId: Long,
    onBackClick: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SweetsEditViewModelContract = koinViewModel<SweetsEditViewModel> { parametersOf(sweetsId) }
) {
    val loadStatus by viewModel.loadStatus.collectAsStateWithLifecycle()
    val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()
    val isNew = sweetsId == Screen.SweetsEdit.NEW_SWEETS_ID

    LaunchedEffect(saveStatus) {
        if (saveStatus is RunStatus.Success) onCompleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(if (isNew) Res.string.sweets_add_title else Res.string.sweets_edit_title),
            onBackClick = onBackClick
        )
        when (val current = loadStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.cake_24px, message = current.message.orEmpty())
            is RunStatus.Success -> SweetsEditForm(viewModel = viewModel, saveStatus = saveStatus)
        }
    }
}

@Composable
private fun SweetsEditForm(
    viewModel: SweetsEditViewModelContract,
    saveStatus: RunStatus<Long>,
    modifier: Modifier = Modifier
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val image by viewModel.image.collectAsStateWithLifecycle()
    val shops by viewModel.shops.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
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
                emptyIcon = Res.drawable.cake_24px,
                isImporting = isImporting,
                importError = importStatus.message,
                onImagePick = viewModel::importImage,
                onUrlSubmit = viewModel::importImageFromUrl,
                onRemoveClick = viewModel::removeImage
            )
            FormTextField(
                initialValue = form.name,
                onValueChange = { text -> viewModel.updateForm { it.copy(name = text) } },
                label = stringResource(Res.string.sweets_name)
            )
            ShopNameField(
                shopName = form.shopName,
                isShopSelected = form.shopId != null,
                shops = shops,
                onShopNameChange = { text -> viewModel.updateForm { it.copy(shopId = null, shopName = text) } },
                onShopSelect = { shop -> viewModel.updateForm { it.copy(shopId = shop.id, shopName = shop.name) } },
                hint = if (form.registersShop(shops)) stringResource(Res.string.sweets_shop_new_hint) else null
            )
            CategoryInput(
                categories = categories,
                selectedCategoryId = form.categoryId,
                onSelect = { categoryId -> viewModel.updateForm { it.copy(categoryId = categoryId) } }
            )
            FormTextField(
                initialValue = form.price,
                onValueChange = { text -> viewModel.updateForm { it.copy(price = text) } },
                label = stringResource(Res.string.sweets_price),
                keyboardType = KeyboardType.Number,
                filter = ::toPriceInput
            )
            FormTextField(
                initialValue = form.size,
                onValueChange = { text -> viewModel.updateForm { it.copy(size = text) } },
                label = stringResource(Res.string.sweets_size)
            )
            FormTextField(
                initialValue = form.url,
                onValueChange = { text -> viewModel.updateForm { it.copy(url = text) } },
                label = stringResource(Res.string.sweets_url),
                keyboardType = KeyboardType.Uri
            )
            FormTextField(
                initialValue = form.memo,
                onValueChange = { text -> viewModel.updateForm { it.copy(memo = text) } },
                label = stringResource(Res.string.sweets_memo),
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

/** 種類の選択 */
@Composable
private fun CategoryInput(
    categories: List<Category>,
    selectedCategoryId: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(Res.string.sweets_category),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { category ->
                FilterChip(
                    selected = category.id == selectedCategoryId,
                    onClick = { onSelect(category.id) },
                    label = { Text(category.name) }
                )
            }
        }
    }
}

@NavPreview(route = Screen.SweetsEdit::class, primary = true)
@Preview
@Composable
fun SweetsEditScreenPreview() {
    CopTheme {
        SweetsEditScreen(
            sweetsId = Screen.SweetsEdit.NEW_SWEETS_ID,
            onBackClick = {},
            onCompleted = {},
            viewModel = MockSweetsEditViewModel()
        )
    }
}
