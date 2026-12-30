package dev.seabat.cop.ui.screens.reservation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.reservation_add
import cop.sharedui.generated.resources.reservation_empty
import cop.sharedui.generated.resources.reservation_upcoming
import cop.sharedui.generated.resources.reservation_waiting
import cop.sharedui.generated.resources.screen_reservation_title
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AddButton
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.ReservationCard
import dev.seabat.cop.ui.components.tabBarContentPadding
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.RefreshEffect
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@NavDestination(route = Screen.Reservation::class)
@NavEdge(to = Screen.ReservationDetail::class, label = "予約の詳細へ")
@NavEdge(to = Screen.ReservationEdit::class, label = "予約の登録へ")
@Composable
fun ReservationScreen(
    goToDetail: (Long) -> Unit,
    goToAdd: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationListViewModelContract = koinViewModel<ReservationListViewModel>()
) {
    val status by viewModel.reservations.collectAsStateWithLifecycle()
    val bottomPadding = tabBarContentPadding()

    // 日時を過ぎた予約を「レポート待ち」に移す
    RefreshEffect(onRefresh = viewModel::refresh)

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(title = stringResource(Res.string.screen_reservation_title))
        when (val current = status) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress(Modifier.padding(bottom = bottomPadding))
            is RunStatus.Error ->
                EmptyState(
                    icon = Res.drawable.event_24px,
                    message = current.message.orEmpty(),
                    modifier = Modifier.padding(bottom = bottomPadding)
                )
            is RunStatus.Success -> {
                val groups = current.data
                if (groups == null || groups.isEmpty) {
                    EmptyState(
                        icon = Res.drawable.event_24px,
                        message = stringResource(Res.string.reservation_empty),
                        modifier = Modifier.padding(bottom = bottomPadding),
                        actionLabel = stringResource(Res.string.reservation_add),
                        onActionClick = goToAdd
                    )
                } else {
                    ReservationList(groups = groups, goToDetail = goToDetail, goToAdd = goToAdd)
                }
            }
        }
    }
}

@Composable
private fun ReservationList(
    groups: ReservationGroups,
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
            reservationSection(Res.string.reservation_upcoming, groups.upcoming, goToDetail)
            reservationSection(Res.string.reservation_waiting, groups.waiting, goToDetail)
        }
        AddButton(
            description = stringResource(Res.string.reservation_add),
            onClick = goToAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottomPadding)
        )
    }
}

/** 見出しと予約のカードを並べる。予約がなければ見出しも出さない */
private fun LazyListScope.reservationSection(
    title: StringResource,
    reservations: List<Reservation>,
    goToDetail: (Long) -> Unit
) {
    if (reservations.isEmpty()) return
    item(key = title.key) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() }
        )
    }
    items(items = reservations, key = { it.id }) { reservation ->
        ReservationCard(reservation = reservation, onClick = { goToDetail(reservation.id) })
    }
}

@NavPreview(route = Screen.Reservation::class, primary = true)
@Preview
@Composable
fun ReservationScreenPreview() {
    CopTheme {
        ReservationScreen(goToDetail = {}, goToAdd = {}, viewModel = MockReservationListViewModel())
    }
}
