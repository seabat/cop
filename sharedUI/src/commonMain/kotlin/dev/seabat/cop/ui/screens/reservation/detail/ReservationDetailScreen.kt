package dev.seabat.cop.ui.screens.reservation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import cop.sharedui.generated.resources.call_24px
import cop.sharedui.generated.resources.delete
import cop.sharedui.generated.resources.delete_24px
import cop.sharedui.generated.resources.edit
import cop.sharedui.generated.resources.edit_24px
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.link_24px
import cop.sharedui.generated.resources.report_add
import cop.sharedui.generated.resources.report_sweets
import cop.sharedui.generated.resources.reservation_board_title
import cop.sharedui.generated.resources.reservation_capture_image
import cop.sharedui.generated.resources.reservation_date_time
import cop.sharedui.generated.resources.reservation_delete_message
import cop.sharedui.generated.resources.reservation_delete_title
import cop.sharedui.generated.resources.reservation_detail_title
import cop.sharedui.generated.resources.reservation_open_url
import cop.sharedui.generated.resources.shop_call
import cop.sharedui.generated.resources.store_24px
import cop.sharedui.generated.resources.sweets_shop
import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.CapturedPageImage
import dev.seabat.cop.ui.components.ConfirmDialog
import dev.seabat.cop.ui.components.DetailItem
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.ExternalLinkRow
import dev.seabat.cop.ui.components.LinkRow
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.WelcomeBoard
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.theme.CopTheme
import dev.seabat.cop.ui.util.dateTimeText
import dev.seabat.cop.ui.util.toOpenableUrl
import dev.seabat.cop.ui.util.toTelUri
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@NavDestination(route = Screen.ReservationDetail::class)
@NavEdge(to = Screen.ReservationEdit::class, label = "予約の編集へ")
@NavEdge(to = Screen.ReportEdit::class, label = "レポートの登録へ")
@NavEdge(to = Screen.SweetsDetail::class, label = "スイーツの詳細へ")
@NavEdge(to = Screen.ShopDetail::class, label = "お店の詳細へ")
@Composable
fun ReservationDetailScreen(
    reservationId: Long,
    onBackClick: () -> Unit,
    onDeleted: () -> Unit,
    goToEdit: () -> Unit,
    goToReportAdd: () -> Unit,
    goToSweetsDetail: (Long) -> Unit,
    goToShopDetail: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationDetailViewModelContract =
        koinViewModel<ReservationDetailViewModel> { parametersOf(reservationId) }
) {
    val reservationStatus by viewModel.reservation.collectAsStateWithLifecycle()
    val deleteStatus by viewModel.deleteStatus.collectAsStateWithLifecycle()
    var isConfirmingDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deleteStatus) {
        if (deleteStatus is RunStatus.Success) onDeleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(Res.string.reservation_detail_title),
            onBackClick = onBackClick,
            actions = {
                if (reservationStatus is RunStatus.Success) {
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
        when (val current = reservationStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.event_24px, message = current.message.orEmpty())
            is RunStatus.Success ->
                current.data?.let {
                    ReservationDetail(
                        reservation = it,
                        goToReportAdd = goToReportAdd,
                        goToSweetsDetail = goToSweetsDetail,
                        goToShopDetail = goToShopDetail
                    )
                }
        }
    }

    if (isConfirmingDelete) {
        ConfirmDialog(
            title = stringResource(Res.string.reservation_delete_title),
            message = stringResource(Res.string.reservation_delete_message),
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
private fun ReservationDetail(
    reservation: Reservation,
    goToReportAdd: () -> Unit,
    goToSweetsDetail: (Long) -> Unit,
    goToShopDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().navigationBarsPadding()) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = reservation.sweetsName,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
                DetailItem(
                    label = stringResource(Res.string.reservation_date_time),
                    value = dateTimeText(reservation.dateTime)
                )
                // 登録済みのお店につながっていなければ、移動先がないため店名だけを表示する
                if (reservation.shopId == null) {
                    DetailItem(label = stringResource(Res.string.sweets_shop), value = reservation.shopName)
                }
            }
            if (reservation.phoneNumber.isNotEmpty()) {
                ExternalLinkRow(
                    icon = Res.drawable.call_24px,
                    label = stringResource(Res.string.shop_call),
                    value = reservation.phoneNumber,
                    uri = toTelUri(reservation.phoneNumber)
                )
            }
            if (reservation.url.isNotEmpty()) {
                ExternalLinkRow(
                    icon = Res.drawable.link_24px,
                    label = stringResource(Res.string.reservation_open_url),
                    value = reservation.url,
                    uri = toOpenableUrl(reservation.url)
                )
            }
            reservation.shopId?.let { shopId ->
                LinkRow(
                    icon = Res.drawable.store_24px,
                    label = stringResource(Res.string.sweets_shop),
                    value = reservation.shopName,
                    onClick = { goToShopDetail(shopId) }
                )
            }
            reservation.sweetsId?.let { sweetsId ->
                LinkRow(
                    icon = Res.drawable.cake_24px,
                    label = stringResource(Res.string.report_sweets),
                    value = reservation.sweetsName,
                    onClick = { goToSweetsDetail(sweetsId) }
                )
            }
            reservation.imagePath?.let { imagePath ->
                WelcomeBoard(
                    title = stringResource(Res.string.reservation_board_title),
                    modifier = Modifier.padding(16.dp)
                ) {
                    CapturedPageImage(
                        image = imagePath,
                        contentDescription = stringResource(Res.string.reservation_capture_image)
                    )
                }
            }
        }
        Button(
            onClick = goToReportAdd,
            modifier =
                Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
        ) {
            Text(stringResource(Res.string.report_add))
        }
    }
}

@NavPreview(route = Screen.ReservationDetail::class, primary = true)
@Preview
@Composable
fun ReservationDetailScreenPreview() {
    CopTheme {
        ReservationDetailScreen(
            reservationId = 1,
            onBackClick = {},
            onDeleted = {},
            goToEdit = {},
            goToReportAdd = {},
            goToSweetsDetail = {},
            goToShopDetail = {},
            viewModel = MockReservationDetailViewModel()
        )
    }
}
