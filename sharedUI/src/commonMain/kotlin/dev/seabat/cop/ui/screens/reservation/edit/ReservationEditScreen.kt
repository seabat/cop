package dev.seabat.cop.ui.screens.reservation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.skydoves.navgraph.annotations.NavDestination
import com.github.skydoves.navgraph.annotations.NavEdge
import com.github.skydoves.navgraph.annotations.NavPreview
import cop.sharedui.generated.resources.Res
import cop.sharedui.generated.resources.event_24px
import cop.sharedui.generated.resources.image_remove
import cop.sharedui.generated.resources.photo_camera_24px
import cop.sharedui.generated.resources.reservation_add_title
import cop.sharedui.generated.resources.reservation_board_title
import cop.sharedui.generated.resources.reservation_capture
import cop.sharedui.generated.resources.reservation_capture_image
import cop.sharedui.generated.resources.reservation_capture_no_url
import cop.sharedui.generated.resources.reservation_capture_not_https
import cop.sharedui.generated.resources.reservation_date_time
import cop.sharedui.generated.resources.reservation_edit_title
import cop.sharedui.generated.resources.reservation_shop_new_hint
import cop.sharedui.generated.resources.reservation_sweets_new_hint
import cop.sharedui.generated.resources.reservation_url
import cop.sharedui.generated.resources.shop_phone
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.components.AppBar
import dev.seabat.cop.ui.components.AppProgress
import dev.seabat.cop.ui.components.CapturedPageImage
import dev.seabat.cop.ui.components.DateTimeInput
import dev.seabat.cop.ui.components.EditFormLayout
import dev.seabat.cop.ui.components.EmptyState
import dev.seabat.cop.ui.components.FormTextField
import dev.seabat.cop.ui.components.MessageDialog
import dev.seabat.cop.ui.components.ShopAndSweetsInput
import dev.seabat.cop.ui.components.WelcomeBoard
import dev.seabat.cop.ui.components.rememberFormTextState
import dev.seabat.cop.ui.media.PageCaptureResult
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.notification.rememberNotificationPermissionRequest
import dev.seabat.cop.ui.theme.CopTheme
import kotlinx.datetime.atDate
import kotlinx.datetime.atTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * 予約の登録・編集画面
 *
 * @param reservationId 編集する予約。新しく登録するときは [Screen.ReservationEdit.NEW_RESERVATION_ID]
 * @param goToPageCapture 渡した URL のページを撮る画面を開く。撮った画像とページの URL は [PageCaptureResult] で受け取る
 */
@NavDestination(route = Screen.ReservationEdit::class)
@NavEdge(to = Screen.PageCapture::class, label = "予約画面の撮影へ")
@Composable
fun ReservationEditScreen(
    reservationId: Long,
    onBackClick: () -> Unit,
    onCompleted: () -> Unit,
    goToPageCapture: (String) -> Unit,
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
            is RunStatus.Success -> ReservationEditForm(viewModel, saveStatus, goToPageCapture)
        }
    }
}

@Composable
private fun ReservationEditForm(
    viewModel: ReservationEditViewModelContract,
    saveStatus: RunStatus<Long>,
    goToPageCapture: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val image by viewModel.image.collectAsStateWithLifecycle()
    val importStatus by viewModel.importStatus.collectAsStateWithLifecycle()
    val shops by viewModel.shops.collectAsStateWithLifecycle()
    val sweets by viewModel.sweets.collectAsStateWithLifecycle()
    val phoneNumberState = rememberFormTextState(form.phoneNumber)
    val urlState = rememberFormTextState(form.url)
    val isImporting = importStatus is RunStatus.Loading
    val isSaving = saveStatus is RunStatus.Loading || saveStatus is RunStatus.Success
    // 通知の許可を求めてから保存する。断られても保存はする
    val saveWithPermission = rememberNotificationPermissionRequest(onFinished = viewModel::save)

    val capturedPage by PageCaptureResult.page.collectAsStateWithLifecycle()
    LaunchedEffect(capturedPage) {
        capturedPage?.let { page ->
            viewModel.importImage(page.imageBytes)
            viewModel.updateForm { it.withCapturedUrl(page.url) }
            // 入力欄は自分で文字を持つため、入れ直す
            page.url?.takeIf { it.isNotBlank() }?.let(urlState::replace)
            PageCaptureResult.clear()
        }
    }

    EditFormLayout(
        canSave = form.canSave && !isImporting && !isSaving,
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
            },
            newShopHint = stringResource(Res.string.reservation_shop_new_hint),
            newSweetsHint = stringResource(Res.string.reservation_sweets_new_hint)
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
            label = stringResource(Res.string.reservation_url),
            keyboardType = KeyboardType.Uri
        )
        ReservationPageInput(
            page = form.capturePage(sweets),
            image = image.preview,
            isImporting = isImporting,
            isSaving = isSaving,
            importError = importStatus.message,
            onCaptureClick = goToPageCapture,
            onRemoveClick = viewModel::removeImage
        )
    }
}

/**
 * 予約画面を撮った画像の入力。縦に長い画像が入力欄を押し下げないよう、画像は最後に置く
 *
 * @param isSaving 保存を始めたか。始めた後の変更は保存されないため、画像を変えられないようにする
 * @param importError 撮った画像を取り込めなかった理由
 */
@Composable
private fun ReservationPageInput(
    page: ReservationCapturePage,
    image: Any?,
    isImporting: Boolean,
    isSaving: Boolean,
    importError: String?,
    onCaptureClick: (String) -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isUnavailableReasonShown by remember { mutableStateOf(false) }
    val unavailableReason =
        when (page) {
            is ReservationCapturePage.Available -> null
            ReservationCapturePage.NoUrl -> Res.string.reservation_capture_no_url
            ReservationCapturePage.NotHttps -> Res.string.reservation_capture_not_https
        }
    if (isUnavailableReasonShown && unavailableReason != null) {
        MessageDialog(
            message = stringResource(unavailableReason),
            onDismiss = { isUnavailableReasonShown = false }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
        // 使える URL がない間は、見た目だけを無効にする。押すと、使えない理由を知らせる
        val buttonColors = ButtonDefaults.outlinedButtonColors()
        OutlinedButton(
            onClick = {
                if (page is ReservationCapturePage.Available) {
                    onCaptureClick(page.url)
                } else {
                    isUnavailableReasonShown = true
                }
            },
            enabled = !isImporting && !isSaving,
            colors =
                if (unavailableReason == null) {
                    buttonColors
                } else {
                    buttonColors.copy(contentColor = buttonColors.disabledContentColor)
                },
            border =
                ButtonDefaults.outlinedButtonBorder(
                    enabled = unavailableReason == null && !isImporting && !isSaving
                ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.photo_camera_24px),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(Res.string.reservation_capture))
        }
        if (importError != null) {
            Text(
                text = importError,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        if (isImporting) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        if (image != null) {
            WelcomeBoard(title = stringResource(Res.string.reservation_board_title)) {
                CapturedPageImage(
                    image = image,
                    contentDescription = stringResource(Res.string.reservation_capture_image)
                )
            }
            TextButton(onClick = onRemoveClick, enabled = !isImporting && !isSaving) {
                Text(stringResource(Res.string.image_remove))
            }
        }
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
            goToPageCapture = {},
            viewModel = MockReservationEditViewModel()
        )
    }
}
