package dev.seabat.cop.ui.screens.report.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.cake_24px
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
import dev.seabat.cop.ui.components.RatingStars
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.dateTimeText
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val IMAGE_WIDTH = 112.dp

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

@Composable
private fun ReportCard(report: Report, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.CenterStart) {
            // 感想の分だけカードが高くなるため、画像はカードの高さに合わせて伸ばす
            RecordImage(
                image = report.displayImagePath,
                emptyIcon = Res.drawable.cake_24px,
                modifier = Modifier.matchParentSize().wrapContentWidth(Alignment.Start).width(IMAGE_WIDTH)
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                modifier =
                    Modifier
                        .padding(start = IMAGE_WIDTH)
                        .heightIn(min = IMAGE_WIDTH)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = dateTimeText(report.dateTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = report.sweetsName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = report.shopName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                RatingStars(rating = report.rating)
                if (report.comment.isNotEmpty()) {
                    Text(
                        text = report.comment,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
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
