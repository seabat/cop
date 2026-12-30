package dev.seabat.cop.ui.screens.reservation.edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.reservation_add_title
import cop.sharedui.generated.resources.reservation_date_time
import cop.sharedui.generated.resources.reservation_edit_title
import cop.sharedui.generated.resources.shop_phone
import cop.sharedui.generated.resources.sweets_url
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.DateTimeInput
import dev.seabat.cop.ui.components.EditFormLayout
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.components.ShopAndSweetsInput
import dev.seabat.cop.ui.components.rememberFormTextState
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.notification.rememberNotificationPermissionRequest
import dev.seabat.cop.ui.theme.CopTheme
import kotlinx.datetime.atDate
import kotlinx.datetime.atTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * 予約の登録・編集画面
 *
 * @param reservationId 編集する予約。新しく登録するときは [Screen.ReservationEdit.NEW_RESERVATION_ID]
 */
@NavDestination(route = Screen.ReservationEdit::class)
@Composable
fun ReservationEditScreen(
    reservationId: Long,
    onBackClick: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservationEditViewModelContract =
        koinViewModel<ReservationEditViewModel> { parametersOf(reservationId) }
) {
    val loadStatus by viewModel.loadStatus.collectAsStateWithLifecycle()
    val saveStatus by viewModel.saveStatus.collectAsStateWithLifecycle()
    val isNew = reservationId == Screen.ReservationEdit.NEW_RESERVATION_ID

    LaunchedEffect(saveStatus) {
        if (saveStatus is RunStatus.Success) onCompleted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        AppBar(
            title = stringResource(if (isNew) Res.string.reservation_add_title else Res.string.reservation_edit_title),
            onBackClick = onBackClick
        )
        when (val current = loadStatus) {
            is RunStatus.Idle, is RunStatus.Loading -> AppProgress()
            is RunStatus.Error -> EmptyState(icon = Res.drawable.event_24px, message = current.message.orEmpty())
            is RunStatus.Success -> ReservationEditForm(viewModel = viewModel, saveStatus = saveStatus)
        }
    }
}

@Composable
private fun ReservationEditForm(
    viewModel: ReservationEditViewModelContract,
    saveStatus: RunStatus<Long>,
    modifier: Modifier = Modifier
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val shops by viewModel.shops.collectAsStateWithLifecycle()
    val sweets by viewModel.sweets.collectAsStateWithLifecycle()
    val phoneNumberState = rememberFormTextState(form.phoneNumber)
    val urlState = rememberFormTextState(form.url)
    val isSaving = saveStatus is RunStatus.Loading || saveStatus is RunStatus.Success
    // 通知の許可を求めてから保存する。断られても保存はする
    val saveWithPermission = rememberNotificationPermissionRequest(onFinished = viewModel::save)

    EditFormLayout(
        canSave = form.canSave && !isSaving,
        saveError = (saveStatus as? RunStatus.Error)?.message,
        onSaveClick = saveWithPermission,
        modifier = modifier
    ) {
        DateTimeInput(
            label = stringResource(Res.string.reservation_date_time),
            dateTime = form.dateTime,
            onDateChange = { date -> viewModel.updateForm { it.copy(dateTime = it.dateTime.time.atDate(date)) } },
            onTimeChange = { time -> viewModel.updateForm { it.copy(dateTime = it.dateTime.date.atTime(time)) } }
        )
        ShopAndSweetsInput(
            value = form.names,
            shops = shops,
            sweets = sweets,
            onChange = { change ->
                // 電話番号と URL の入力欄は自分で文字を持つため、お店やスイーツに合わせて変わったときは入れ直す
                val changed = form.withNames(change(form.names), shops, sweets)
                if (changed.phoneNumber != form.phoneNumber) phoneNumberState.replace(changed.phoneNumber)
                if (changed.url != form.url) urlState.replace(changed.url)
                viewModel.updateForm { it.withNames(change(it.names), shops, sweets) }
            }
        )
        FormTextField(
            state = phoneNumberState,
            onValueChange = { text -> viewModel.updateForm { it.copy(phoneNumber = text) } },
            label = stringResource(Res.string.shop_phone),
            keyboardType = KeyboardType.Phone
        )
        FormTextField(
            state = urlState,
            onValueChange = { text -> viewModel.updateForm { it.copy(url = text) } },
            label = stringResource(Res.string.sweets_url),
            keyboardType = KeyboardType.Uri
        )
    }
}

@NavPreview(route = Screen.ReservationEdit::class, primary = true)
@Preview
@Composable
fun ReservationEditScreenPreview() {
    CopTheme {
        ReservationEditScreen(
            reservationId = Screen.ReservationEdit.NEW_RESERVATION_ID,
            onBackClick = {},
            onCompleted = {},
            viewModel = MockReservationEditViewModel()
        )
    }
}
