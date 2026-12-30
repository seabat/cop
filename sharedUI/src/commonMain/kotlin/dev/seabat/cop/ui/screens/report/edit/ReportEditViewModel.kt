package dev.seabat.cop.ui.screens.report.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReportUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReservationUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.usecase.SaveReportUseCaseContract
import dev.seabat.cop.domain.util.currentDateTime
import dev.seabat.cop.ui.media.ImageImporter
import dev.seabat.cop.ui.media.ImageInputState
import dev.seabat.cop.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json

/**
 * @param reservationId レポートの元になる予約。なければ null
 * @param now 新しく登録するときの、日時の初期値
 */
class ReportEditViewModel(
    private val reportId: Long,
    private val reservationId: Long?,
    private val savedStateHandle: SavedStateHandle,
    private val observeReportUseCase: ObserveReportUseCaseContract,
    private val observeReservationUseCase: ObserveReservationUseCaseContract,
    private val saveReportUseCase: SaveReportUseCaseContract,
    observeShopsUseCase: ObserveShopsUseCaseContract,
    observeSweetsListUseCase: ObserveSweetsListUseCaseContract,
    convertImageUseCase: ConvertImageUseCaseContract,
    downloadImageUseCase: DownloadImageUseCaseContract,
    now: LocalDateTime = currentDateTime()
) : ViewModel(),
    ReportEditViewModelContract {
    // カメラの起動中などにアプリが終了させられても、入力した内容を失わないように保存しておく
    private val restoredForm: ReportForm? =
        savedStateHandle.get<String>(KEY_FORM)?.let { Json.decodeFromString<ReportForm>(it) }

    private val _form = MutableStateFlow(restoredForm ?: ReportForm(dateTime = now))
    override val form: StateFlow<ReportForm> = _form.asStateFlow()

    // レポートには、画像の取り込み元の URL を残さない
    private val imageImporter =
        ImageImporter(viewModelScope, convertImageUseCase, downloadImageUseCase, onImageUrlChange = {})
    override val image: StateFlow<ImageInputState> = imageImporter.image
    override val importStatus: StateFlow<RunStatus<Unit>> = imageImporter.status

    private val _shops = MutableStateFlow<List<Shop>>(emptyList())
    override val shops: StateFlow<List<Shop>> = _shops.asStateFlow()

    private val _sweets = MutableStateFlow<List<Sweets>>(emptyList())
    override val sweets: StateFlow<List<Sweets>> = _sweets.asStateFlow()

    private val _loadStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Loading())
    override val loadStatus: StateFlow<RunStatus<Unit>> = _loadStatus.asStateFlow()

    private val _saveStatus = MutableStateFlow<RunStatus<Long>>(RunStatus.Idle())
    override val saveStatus: StateFlow<RunStatus<Long>> = _saveStatus.asStateFlow()

    init {
        when {
            reservationId != null -> loadReservation(reservationId)
            reportId == Screen.ReportEdit.NEW_REPORT_ID -> _loadStatus.value = RunStatus.Success(Unit)
            else -> load()
        }
        viewModelScope.launch { observeShopsUseCase().collect { _shops.value = it.data.orEmpty() } }
        viewModelScope.launch { observeSweetsListUseCase().collect { _sweets.value = it.data.orEmpty() } }
    }

    private fun load() {
        viewModelScope.launch {
            val status = observeReportUseCase(reportId).first()
            val report = status.data
            if (report == null) {
                _loadStatus.value = RunStatus.Error(status.message.orEmpty())
                return@launch
            }
            if (restoredForm == null) updateForm { ReportForm.from(report) }
            imageImporter.setSavedPath(report.imagePath)
            _loadStatus.value = RunStatus.Success(Unit)
        }
    }

    private fun loadReservation(reservationId: Long) {
        viewModelScope.launch {
            val status = observeReservationUseCase(reservationId).first()
            val reservation = status.data
            if (reservation == null) {
                _loadStatus.value = RunStatus.Error(status.message.orEmpty())
                return@launch
            }
            if (restoredForm == null) updateForm { ReportForm.from(reservation) }
            _loadStatus.value = RunStatus.Success(Unit)
        }
    }

    override fun updateForm(update: (ReportForm) -> ReportForm) {
        val form = _form.updateAndGet(update)
        savedStateHandle[KEY_FORM] = Json.encodeToString(form)
    }

    override fun importImage(imageBytes: ByteArray) = imageImporter.import(imageBytes)

    override fun importImageFromUrl(url: String) = imageImporter.importFromUrl(url)

    override fun removeImage() = imageImporter.remove()

    override fun save() {
        val isSaving = _saveStatus.value is RunStatus.Loading || _saveStatus.value is RunStatus.Success
        if (isSaving || importStatus.value is RunStatus.Loading || !_form.value.canSave) return
        _saveStatus.value = RunStatus.Loading()
        viewModelScope.launch {
            _saveStatus.value = saveReportUseCase(_form.value.toReport(reportId), image.value.change, reservationId)
        }
    }

    private companion object {
        const val KEY_FORM = "form"
    }
}
