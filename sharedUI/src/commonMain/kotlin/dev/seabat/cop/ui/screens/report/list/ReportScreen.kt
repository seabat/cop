package dev.seabat.cop.ui.screens.report.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.rate_review_24px
import cop.sharedui.generated.resources.report_add
import cop.sharedui.generated.resources.report_empty
import cop.sharedui.generated.resources.screen_report_title
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AddButton
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.ReportCard
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@NavDestination(route = Screen.Report::class)
@NavEdge(to = Screen.ReportDetail::class, label = "レポートの詳細へ")
@NavEdge(to = Screen.ReportEdit::class, label = "レポートの登録へ")
@Composable
fun ReportScreen(
    goToDetail: (Long) -> Unit,
    goToAdd: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportListViewModelContract = koinViewModel<ReportListViewModel>()
) {
    val status by viewModel.reports.collectAsStateWithLifecycle()
    val bottomPadding = tabBarContentPadding()

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(title = stringResource(Res.string.screen_report_title))
        when (val current = status) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress(Modifier.padding(bottom = bottomPadding))
            is RunStatus.Error ->
                EmptyState(
                    icon = Res.drawable.rate_review_24px,
                    message = current.message.orEmpty(),
                    modifier = Modifier.padding(bottom = bottomPadding)
                )
            is RunStatus.Success -> {
                val reports = current.data.orEmpty()
                if (reports.isEmpty()) {
                    EmptyState(
                        icon = Res.drawable.rate_review_24px,
                        message = stringResource(Res.string.report_empty),
                        modifier = Modifier.padding(bottom = bottomPadding),
                        actionLabel = stringResource(Res.string.report_add),
                        onActionClick = goToAdd
                    )
                } else {
                    ReportList(reports = reports, goToDetail = goToDetail, goToAdd = goToAdd)
                }
            }
        }
    }
}

@Composable
private fun ReportList(
    reports: List<Report>,
    goToDetail: (Long) -> Unit,
    goToAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bottomPadding = tabBarContentPadding()
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            // 最後のカードが追加ボタンに隠れないよう、ボタンの高さも空ける
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = bottomPadding + 72.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items = reports, key = { it.id }) { report ->
                ReportCard(report = report, onClick = { goToDetail(report.id) })
            }
        }
        AddButton(
            description = stringResource(Res.string.report_add),
            onClick = goToAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottomPadding)
        )
    }
}

@NavPreview(route = Screen.Report::class, primary = true)
@Preview
@Composable
fun ReportScreenPreview() {
    CopTheme {
        ReportScreen(goToDetail = {}, goToAdd = {}, viewModel = MockReportListViewModel())
    }
}
