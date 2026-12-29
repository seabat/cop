package dev.seabat.cop.ui.screens.settings.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cancel
import cop.sharedui.generated.resources.category_add
import cop.sharedui.generated.resources.category_delete_item
import cop.sharedui.generated.resources.category_delete_message
import cop.sharedui.generated.resources.category_delete_title
import cop.sharedui.generated.resources.category_edit
import cop.sharedui.generated.resources.category_edit_item
import cop.sharedui.generated.resources.category_name
import cop.sharedui.generated.resources.delete
import cop.sharedui.generated.resources.delete_24px
import cop.sharedui.generated.resources.edit_24px
import cop.sharedui.generated.resources.label_24px
import cop.sharedui.generated.resources.save
import cop.sharedui.generated.resources.settings_category
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AddButton
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.ConfirmDialog
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val NEW_CATEGORY_ID = 0L

/** 種類の管理画面 */
@NavDestination(route = Screen.CategoryList::class)
@Composable
fun CategoryListScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryListViewModelContract = koinViewModel<CategoryListViewModel>()
) {
    val categoriesStatus by viewModel.categories.collectAsStateWithLifecycle()
    val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()
    val deleteStatus by viewModel.deleteStatus.collectAsStateWithLifecycle()
    // 名前を入力中・削除の確認中の種類の ID。null ならダイアログを出さない
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<Long?>(null) }
    val categories = categoriesStatus.data.orEmpty()

    LaunchedEffect(saveStatus) {
        if (saveStatus is RunStatus.Success) {
            editingId = null
            viewModel.clearStatus()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(title = stringResource(Res.string.settings_category), onBackClick = onBackClick)
        when (val current = categoriesStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.label_24px, message = current.message.orEmpty())
            is RunStatus.Success ->
                CategoryList(
                    categories = categories,
                    onAddClick = { editingId = NEW_CATEGORY_ID },
                    onEditClick = { editingId = it.id },
                    onDeleteClick = { deletingId = it.id }
                )
        }
    }

    editingId?.let { id ->
        // 復元した直後は一覧がまだ空のため、読み込んでから出す
        val category = if (id == NEW_CATEGORY_ID) Category(name = "") else categories.find { it.id == id }
        if (category != null) {
            CategoryNameDialog(
                category = category,
                saveStatus = saveStatus,
                onSave = viewModel::save,
                onDismiss = {
                    editingId = null
                    viewModel.clearStatus()
                }
            )
        }
    }
    categories.find { it.id == deletingId }?.let { category ->
        ConfirmDialog(
            title = stringResource(Res.string.category_delete_title, category.name),
            message = stringResource(Res.string.category_delete_message),
            confirmLabel = stringResource(Res.string.delete),
            onConfirm = {
                deletingId = null
                viewModel.delete(category.id)
            },
            onDismiss = { deletingId = null }
        )
    }
    if (deleteStatus is RunStatus.Error) {
        MessageDialog(message = deleteStatus.message.orEmpty(), onDismiss = viewModel::clearStatus)
    }
}

@Composable
private fun CategoryList(
    categories: List<Category>,
    onAddClick: () -> Unit,
    onEditClick: (Category) -> Unit,
    onDeleteClick: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            // 最後の行が追加ボタンに隠れないよう、ボタンの高さも空ける
            contentPadding = PaddingValues(bottom = bottomPadding + 72.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items = categories, key = { it.id }) { category ->
                CategoryRow(
                    category = category,
                    onEditClick = { onEditClick(category) },
                    onDeleteClick = { onDeleteClick(category) }
                )
            }
        }
        AddButton(
            description = stringResource(Res.string.category_add),
            onClick = onAddClick,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottomPadding)
        )
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = 4.dp)
    ) {
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        if (!category.isOther) {
            IconButton(onClick = onEditClick) {
                Icon(
                    painter = painterResource(Res.drawable.edit_24px),
                    contentDescription = stringResource(Res.string.category_edit_item, category.name),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(Res.drawable.delete_24px),
                    contentDescription = stringResource(Res.string.category_delete_item, category.name),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/** 種類の名前の入力。保存に失敗した理由も、この中に出す */
@Composable
private fun CategoryNameDialog(
    category: Category,
    saveStatus: RunStatus<Unit>,
    onSave: (Category) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf(category.name) }
    val title = if (category.id == NEW_CATEGORY_ID) Res.string.category_add else Res.string.category_edit
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(stringResource(title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormTextField(
                    initialValue = name,
                    onValueChange = { name = it },
                    label = stringResource(Res.string.category_name)
                )
                if (saveStatus is RunStatus.Error) {
                    Text(
                        text = saveStatus.message.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(category.copy(name = name)) },
                enabled = name.isNotBlank() && saveStatus !is RunStatus.Loading
            ) {
                Text(stringResource(Res.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) }
        }
    )
}

@NavPreview(route = Screen.CategoryList::class, primary = true)
@Preview
@Composable
fun CategoryListScreenPreview() {
    CopTheme {
        CategoryListScreen(onBackClick = {}, viewModel = MockCategoryListViewModel())
    }
}
