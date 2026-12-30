package dev.seabat.cop.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import cop.sharedui.generated.resources.cake_24px
import cop.sharedui.generated.resources.home_24px
import cop.sharedui.generated.resources.home_favorite
import cop.sharedui.generated.resources.home_favorite_empty
import cop.sharedui.generated.resources.home_report
import cop.sharedui.generated.resources.home_reservation_empty
import cop.sharedui.generated.resources.home_statistics
import cop.sharedui.generated.resources.home_waiting
import cop.sharedui.generated.resources.home_waiting_hint
import cop.sharedui.generated.resources.rate_review_24px
import cop.sharedui.generated.resources.report_add
import cop.sharedui.generated.resources.report_empty
import cop.sharedui.generated.resources.reservation_add
import cop.sharedui.generated.resources.reservation_upcoming
import cop.sharedui.generated.resources.screen_home_title
import cop.sharedui.generated.resources.screen_settings_title
import cop.sharedui.generated.resources.settings_24px
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.AverageRating
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.LinkRow
import dev.seabat.cop.ui.components.RecordImage
import dev.seabat.cop.ui.components.ReportCard
import dev.seabat.cop.ui.components.ReservationCard
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.RefreshEffect
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val horizontalPadding = 16.dp

@NavDestination(route = Screen.Home::class)
@NavEdge(to = Screen.Settings::class, label = "設定へ")
@NavEdge(to = Screen.Reservation::class, label = "レポート待ちの予約へ")
@NavEdge(to = Screen.ReservationDetail::class, label = "予約の詳細へ")
@NavEdge(to = Screen.ReservationEdit::class, label = "予約の登録へ")
@NavEdge(to = Screen.ReportDetail::class, label = "レポートの詳細へ")
@NavEdge(to = Screen.ReportEdit::class, label = "レポートの登録へ")
@NavEdge(to = Screen.SweetsDetail::class, label = "スイーツの詳細へ")
@Composable
fun HomeScreen(
    goToSettings: () -> Unit,
    goToReservationList: () -> Unit,
    goToReservationDetail: (Long) -> Unit,
    goToReservationAdd: () -> Unit,
    goToReportDetail: (Long) -> Unit,
    goToReportAdd: () -> Unit,
    goToSweetsDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModelContract = koinViewModel<HomeViewModel>()
) {
    val status by viewModel.state.collectAsStateWithLifecycle()
    val bottomPadding = tabBarContentPadding()

    // 日時を過ぎた予約を「レポート待ち」に移す
    RefreshEffect(onRefresh = viewModel::refresh)

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.screen_home_title),
            actions = {
                IconButton(onClick = goToSettings) {
                    Icon(
                        painter = painterResource(Res.drawable.settings_24px),
                        contentDescription = stringResource(Res.string.screen_settings_title)
                    )
                }
            }
        )
        when (val current = status) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress(Modifier.padding(bottom = bottomPadding))
            is RunStatus.Error ->
                EmptyState(
                    icon = Res.drawable.home_24px,
                    message = current.message.orEmpty(),
                    modifier = Modifier.padding(bottom = bottomPadding)
                )
            is RunStatus.Success -> {
                val state = current.data ?: return@Column
                LazyColumn(
                    contentPadding = PaddingValues(bottom = bottomPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    reservationSection(
                        status = state.reservations,
                        goToList = goToReservationList,
                        goToDetail = goToReservationDetail,
                        goToAdd = goToReservationAdd
                    )
                    reportSections(
                        status = state.reports,
                        onPreviousYearClick = viewModel::showPreviousYear,
                        onNextYearClick = viewModel::showNextYear,
                        goToDetail = goToReportDetail,
                        goToAdd = goToReportAdd
                    )
                    favoriteSection(status = state.favorites, goToDetail = goToSweetsDetail)
                }
            }
        }
    }
}

private fun LazyListScope.reservationSection(
    status: RunStatus<HomeReservations>,
    goToList: () -> Unit,
    goToDetail: (Long) -> Unit,
    goToAdd: () -> Unit
) {
    sectionTitle(Res.string.reservation_upcoming)
    val reservations = status.data
    if (reservations == null) {
        errorItem(key = "reservation_error", message = status.message)
        return
    }
    if (reservations.upcoming.isEmpty()) {
        item(key = "reservation_empty") {
            SectionMessage(
                message = stringResource(Res.string.home_reservation_empty),
                actionLabel = stringResource(Res.string.reservation_add),
                onActionClick = goToAdd
            )
        }
    }
    items(items = reservations.upcoming, key = { "reservation_${it.id}" }) { reservation ->
        ReservationCard(
            reservation = reservation,
            onClick = { goToDetail(reservation.id) },
            modifier = Modifier.padding(horizontal = horizontalPadding)
        )
    }
    if (reservations.waitingCount > 0) {
        item(key = "reservation_waiting") {
            LinkRow(
                icon = Res.drawable.rate_review_24px,
                label = stringResource(Res.string.home_waiting, reservations.waitingCount),
                value = stringResource(Res.string.home_waiting_hint),
                onClick = goToList
            )
        }
    }
}

/** 統計と、新しいレポート。どちらもレポートから作るため、読み込めなければエラーを1つだけ出す */
private fun LazyListScope.reportSections(
    status: RunStatus<HomeReports>,
    onPreviousYearClick: () -> Unit,
    onNextYearClick: () -> Unit,
    goToDetail: (Long) -> Unit,
    goToAdd: () -> Unit
) {
    val reports = status.data
    if (reports == null) {
        sectionTitle(Res.string.home_report)
        errorItem(key = "report_error", message = status.message)
        return
    }
    sectionTitle(Res.string.home_statistics)
    item(key = "statistics") {
        ReportStatisticsCard(
            statistics = reports.statistics,
            onPreviousClick = onPreviousYearClick,
            onNextClick = onNextYearClick,
            modifier = Modifier.padding(horizontal = horizontalPadding)
        )
    }
    sectionTitle(Res.string.home_report)
    if (reports.recent.isEmpty()) {
        item(key = "report_empty") {
            SectionMessage(
                message = stringResource(Res.string.report_empty),
                actionLabel = stringResource(Res.string.report_add),
                onActionClick = goToAdd
            )
        }
    }
    items(items = reports.recent, key = { "report_${it.id}" }) { report ->
        ReportCard(
            report = report,
            onClick = { goToDetail(report.id) },
            modifier = Modifier.padding(horizontal = horizontalPadding)
        )
    }
}

private fun LazyListScope.favoriteSection(status: RunStatus<List<Sweets>>, goToDetail: (Long) -> Unit) {
    sectionTitle(Res.string.home_favorite)
    val favorites = status.data
    when {
        favorites == null -> errorItem(key = "favorite_error", message = status.message)
        favorites.isEmpty() ->
            item(key = "favorite_empty") {
                SectionMessage(message = stringResource(Res.string.home_favorite_empty))
            }
        else ->
            item(key = "favorite") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = favorites, key = { it.id }) { sweets ->
                        FavoriteCard(sweets = sweets, onClick = { goToDetail(sweets.id) })
                    }
                }
            }
    }
}

private fun LazyListScope.sectionTitle(title: StringResource) {
    item(key = title.key) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            modifier =
                Modifier
                    .padding(horizontal = horizontalPadding)
                    .padding(top = 12.dp)
                    .semantics { heading() }
        )
    }
}

private fun LazyListScope.errorItem(key: String, message: String?) {
    item(key = key) { SectionMessage(message = message.orEmpty()) }
}

/** 欄に出す記録がないときの案内。[actionLabel] が null ならボタンを出さない */
@Composable
private fun SectionMessage(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: () -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.padding(horizontal = horizontalPadding)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null) {
            OutlinedButton(onClick = onActionClick) { Text(actionLabel) }
        }
    }
}

@Composable
private fun FavoriteCard(sweets: Sweets, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.width(152.dp)
    ) {
        RecordImage(
            image = sweets.imagePath,
            emptyIcon = Res.drawable.cake_24px,
            modifier = Modifier.fillMaxWidth().height(112.dp)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = sweets.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sweets.shopName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            AverageRating(rating = sweets.rating)
        }
    }
}

@Composable
private fun HomeScreenSample(viewModel: HomeViewModelContract) {
    CopTheme {
        HomeScreen(
            goToSettings = {},
            goToReservationList = {},
            goToReservationDetail = {},
            goToReservationAdd = {},
            goToReportDetail = {},
            goToReportAdd = {},
            goToSweetsDetail = {},
            viewModel = viewModel
        )
    }
}

@NavPreview(route = Screen.Home::class, primary = true)
@Preview
@Composable
fun HomeScreenPreview() {
    HomeScreenSample(MockHomeViewModel())
}

@Preview
@Composable
private fun HomeScreenEmptyPreview() {
    HomeScreenSample(MockHomeViewModel(MockHomeViewModel.emptyState))
}
