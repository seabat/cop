package dev.seabat.cop.ui.screens.report.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import cop.sharedui.generated.resources.rate_review_24px
import cop.sharedui.generated.resources.report_comment
import cop.sharedui.generated.resources.report_date_time
import cop.sharedui.generated.resources.report_delete_message
import cop.sharedui.generated.resources.report_delete_title
import cop.sharedui.generated.resources.report_detail_title
import cop.sharedui.generated.resources.report_sweets
import cop.sharedui.generated.resources.store_24px
import cop.sharedui.generated.resources.sweets_shop
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.ConfirmDialog
import dev.seabat.cop.ui.components.DetailItem
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.LinkRow
import dev.seabat.cop.ui.components.MemoSection
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.RatingStars
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.dateTimeText
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@NavDestination(route = Screen.ReportDetail::class)
@NavEdge(to = Screen.ReportEdit::class, label = "レポートの編集へ")
@NavEdge(to = Screen.SweetsDetail::class, label = "スイーツの詳細へ")
@NavEdge(to = Screen.ShopDetail::class, label = "お店の詳細へ")
@Composable
fun ReportDetailScreen(
    reportId: Long,
    onBackClick: () -> Unit,
    onDeleted: () -> Unit,
    goToEdit: () -> Unit,
    goToSweetsDetail: (Long) -> Unit,
    goToShopDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportDetailViewModelContract = koinViewModel<ReportDetailViewModel> { parametersOf(reportId) }
) {
    val reportStatus by viewModel.report.collectAsStateWithLifecycle()
    val deleteStatus by viewModel.deleteStatus.collectAsStateWithLifecycle()
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deleteStatus) {
        if (deleteStatus is RunStatus.Success) onDeleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.report_detail_title),
            onBackClick = onBackClick,
            actions = {
                if (reportStatus is RunStatus.Success) {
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
        when (val current = reportStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.rate_review_24px, message = current.message.orEmpty())
            is RunStatus.Success ->
                current.data?.let {
                    ReportDetail(report = it, goToSweetsDetail = goToSweetsDetail, goToShopDetail = goToShopDetail)
                }
        }
    }

    if (isConfirmingDelete) {
        ConfirmDialog(
            title = stringResource(Res.string.report_delete_title),
            message = stringResource(Res.string.report_delete_message),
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
private fun ReportDetail(
    report: Report,
    goToSweetsDetail: (Long) -> Unit,
    goToShopDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val sweetsId = report.sweetsId
    val shopId = report.shopId
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding()
    ) {
        RecordImage(
            image = report.displayImagePath,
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
                text = report.sweetsName,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            RatingStars(rating = report.rating)
            DetailItem(label = stringResource(Res.string.report_date_time), value = dateTimeText(report.dateTime))
            // 登録済みのお店につながっていなければ、移動先がないため店名だけを表示する
            if (shopId == null) {
                DetailItem(label = stringResource(Res.string.sweets_shop), value = report.shopName)
            }
        }
        if (shopId != null) {
            LinkRow(
                icon = Res.drawable.store_24px,
                label = stringResource(Res.string.sweets_shop),
                value = report.shopName,
                onClick = { goToShopDetail(shopId) }
            )
        }
        if (sweetsId != null) {
            LinkRow(
                icon = Res.drawable.cake_24px,
                label = stringResource(Res.string.report_sweets),
                value = report.sweetsName,
                onClick = { goToSweetsDetail(sweetsId) }
            )
        }
        if (report.comment.isNotEmpty()) {
            MemoSection(label = stringResource(Res.string.report_comment), memo = report.comment)
        }
    }
}

@NavPreview(route = Screen.ReportDetail::class, primary = true)
@Preview
@Composable
fun ReportDetailScreenPreview() {
    CopTheme {
        ReportDetailScreen(
            reportId = 1,
            onBackClick = {},
            onDeleted = {},
            goToEdit = {},
            goToSweetsDetail = {},
            goToShopDetail = {},
            viewModel = MockReportDetailViewModel()
        )
    }
}
