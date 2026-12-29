package dev.seabat.cop.ui.screens.report.edit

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.rate_review_24px
import cop.sharedui.generated.resources.report_add_title
import cop.sharedui.generated.resources.report_comment
import cop.sharedui.generated.resources.report_date_time
import cop.sharedui.generated.resources.report_edit_title
import cop.sharedui.generated.resources.report_rating
import cop.sharedui.generated.resources.report_sweets_new_hint
import cop.sharedui.generated.resources.save
import cop.sharedui.generated.resources.sweets_name
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.DateTimeInput
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.components.ImageInput
import dev.seabat.cop.ui.components.RatingInput
import dev.seabat.cop.ui.components.ShopNameField
import dev.seabat.cop.ui.components.SuggestTextField
import dev.seabat.cop.ui.components.Suggestion
import dev.seabat.cop.ui.components.rememberSuggestTextState
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import kotlinx.datetime.atDate
import kotlinx.datetime.atTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * レポートの登録・編集画面
 *
 * @param reportId 編集するレポート。新しく登録するときは [Screen.ReportEdit.NEW_REPORT_ID]
 */
@NavDestination(route = Screen.ReportEdit::class)
@Composable
fun ReportEditScreen(
    reportId: Long,
    onBackClick: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportEditViewModelContract = koinViewModel<ReportEditViewModel> { parametersOf(reportId) }
) {
    val loadStatus by viewModel.loadStatus.collectAsStateWithLifecycle()
    val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()
    val isNew = reportId == Screen.ReportEdit.NEW_REPORT_ID

    LaunchedEffect(saveStatus) {
        if (saveStatus is RunStatus.Success) onCompleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(if (isNew) Res.string.report_add_title else Res.string.report_edit_title),
            onBackClick = onBackClick
        )
        when (val current = loadStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.rate_review_24px, message = current.message.orEmpty())
            is RunStatus.Success -> ReportEditForm(viewModel = viewModel, saveStatus = saveStatus)
        }
    }
}

@Composable
private fun ReportEditForm(
    viewModel: ReportEditViewModelContract,
    saveStatus: RunStatus<Long>,
    modifier: Modifier = Modifier
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val image by viewModel.image.collectAsStateWithLifecycle()
    val shops by viewModel.shops.collectAsStateWithLifecycle()
    val sweets by viewModel.sweets.collectAsStateWithLifecycle()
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
                imageUrl = "",
                emptyIcon = Res.drawable.cake_24px,
                isImporting = isImporting,
                importError = importStatus.message,
                onImagePick = viewModel::importImage,
                onUrlSubmit = viewModel::importImageFromUrl,
                onRemoveClick = viewModel::removeImage
            )
            DateTimeInput(
                label = stringResource(Res.string.report_date_time),
                dateTime = form.dateTime,
                onDateChange = { date -> viewModel.updateForm { it.copy(dateTime = it.dateTime.time.atDate(date)) } },
                onTimeChange = { time -> viewModel.updateForm { it.copy(dateTime = it.dateTime.date.atTime(time)) } }
            )
            ShopAndSweetsInput(form = form, shops = shops, sweets = sweets, onFormChange = viewModel::updateForm)
            Column {
                Text(
                    text = stringResource(Res.string.report_rating),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RatingInput(
                    rating = form.rating,
                    onRatingChange = { rating -> viewModel.updateForm { it.copy(rating = rating) } },
                    isClearable = false
                )
            }
            FormTextField(
                initialValue = form.comment,
                onValueChange = { text -> viewModel.updateForm { it.copy(comment = text) } },
                label = stringResource(Res.string.report_comment),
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

/** 店名とスイーツ名の入力。スイーツを選ぶと、店名も入る */
@Composable
private fun ShopAndSweetsInput(
    form: ReportForm,
    shops: List<Shop>,
    sweets: List<Sweets>,
    onFormChange: ((ReportForm) -> ReportForm) -> Unit,
    modifier: Modifier = Modifier
) {
    val shopNameState = rememberSuggestTextState(form.shopName)
    val sweetsNameState = rememberSuggestTextState(form.sweetsName)
    val candidates = form.sweetsCandidates(sweets)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        ShopNameField(
            shopName = form.shopName,
            isShopSelected = form.shopId != null,
            shops = shops,
            onShopNameChange = { text -> onFormChange { it.withShopName(text) } },
            onShopSelect = { shop -> onFormChange { it.withShop(shop) } },
            state = shopNameState
        )
        SuggestTextField(
            state = sweetsNameState,
            label = stringResource(Res.string.sweets_name),
            suggestions = candidates.map { Suggestion(id = it.id, name = it.name, detail = it.shopName) },
            hint = if (form.isUnregisteredSweets(sweets)) stringResource(Res.string.report_sweets_new_hint) else null,
            onValueChange = { text -> onFormChange { it.withSweetsName(text) } },
            onSelect = { id ->
                candidates.find { it.id == id }?.let { selected ->
                    shopNameState.replace(selected.shopName)
                    onFormChange { it.withSweets(selected) }
                }
            }
        )
    }
}

@NavPreview(route = Screen.ReportEdit::class, primary = true)
@Preview
@Composable
fun ReportEditScreenPreview() {
    CopTheme {
        ReportEditScreen(
            reportId = Screen.ReportEdit.NEW_REPORT_ID,
            onBackClick = {},
            onCompleted = {},
            viewModel = MockReportEditViewModel()
        )
    }
}
