package dev.seabat.cop.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.chevron_left_24px
import cop.sharedui.generated.resources.chevron_right_24px
import cop.sharedui.generated.resources.home_statistics_month
import cop.sharedui.generated.resources.home_statistics_next
import cop.sharedui.generated.resources.home_statistics_previous
import cop.sharedui.generated.resources.home_statistics_total
import cop.sharedui.generated.resources.home_statistics_year
import dev.seabat.cop.ui.theme.CopTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val MAX_BAR_HEIGHT = 96.dp

/** 棒の高さの基準にする、最小の件数。1件だけの月が、いっぱいの高さにならないようにする */
private const val MIN_SCALE = 4

/** 月別のレポートの件数。年を切り替えられる */
@Composable
fun ReportStatisticsCard(
    statistics: ReportStatistics,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp).padding(top = 4.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPreviousClick, enabled = statistics.hasPrevious) {
                    Icon(
                        painter = painterResource(Res.drawable.chevron_left_24px),
                        contentDescription = stringResource(Res.string.home_statistics_previous)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.home_statistics_year, statistics.year),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(Res.string.home_statistics_total, statistics.total),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onNextClick, enabled = statistics.hasNext) {
                    Icon(
                        painter = painterResource(Res.drawable.chevron_right_24px),
                        contentDescription = stringResource(Res.string.home_statistics_next)
                    )
                }
            }
            MonthlyBarChart(counts = statistics.monthlyCounts)
        }
    }
}

/** 月別の件数の棒グラフ。棒の上に件数を出すため、目盛りは付けない */
@Composable
private fun MonthlyBarChart(counts: List<Int>, modifier: Modifier = Modifier) {
    val scale = maxOf(counts.maxOrNull() ?: 0, MIN_SCALE)
    Row(modifier = modifier.fillMaxWidth()) {
        counts.forEachIndexed { index, count ->
            MonthBar(month = index + 1, count = count, scale = scale, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MonthBar(
    month: Int,
    count: Int,
    scale: Int,
    modifier: Modifier = Modifier
) {
    val description = stringResource(Res.string.home_statistics_month, month, count)
    val barHeight = MAX_BAR_HEIGHT * (count.toFloat() / scale)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clearAndSetSemantics { contentDescription = description }
    ) {
        Spacer(modifier = Modifier.height(MAX_BAR_HEIGHT - barHeight))
        // 0件の月も、同じ高さになるよう空の文字を置く
        Text(
            text = if (count == 0) "" else count.toString(),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            softWrap = false
        )
        Box(
            modifier =
                Modifier
                    .widthIn(max = 24.dp)
                    .fillMaxWidth(0.6f)
                    .height(barHeight)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                    )
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = month.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Preview
@Composable
private fun ReportStatisticsCardPreview() {
    CopTheme {
        ReportStatisticsCard(
            statistics =
                ReportStatistics(
                    year = 2026,
                    monthlyCounts = listOf(2, 5, 3, 0, 1, 4, 8, 6, 2, 3, 12, 1),
                    hasPrevious = true,
                    hasNext = false
                ),
            onPreviousClick = {},
            onNextClick = {}
        )
    }
}
