package dev.seabat.cop.ui.screens.sweets.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveCategoriesUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsUseCaseContract
import dev.seabat.cop.domain.usecase.SaveSweetsUseCaseContract
import dev.seabat.cop.ui.media.ImageImporter
import dev.seabat.cop.ui.media.ImageInputState
import dev.seabat.cop.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class SweetsEditViewModel(
    private val sweetsId: Long,
    private val savedStateHandle: SavedStateHandle,
    private val observeSweetsUseCase: ObserveSweetsUseCaseContract,
    private val saveSweetsUseCase: SaveSweetsUseCaseContract,
    observeShopsUseCase: ObserveShopsUseCaseContract,
    observeCategoriesUseCase: ObserveCategoriesUseCaseContract,
    convertImageUseCase: ConvertImageUseCaseContract,
    downloadImageUseCase: DownloadImageUseCaseContract
) : ViewModel(),
    SweetsEditViewModelContract {
    // カメラの起動中などにアプリが終了させられても、入力した内容を失わないように保存しておく
    private val restoredForm: SweetsForm? =
        savedStateHandle.get<String>(KEY_FORM)?.let { Json.decodeFromString<SweetsForm>(it) }

    private val _form = MutableStateFlow(restoredForm ?: SweetsForm())
    override val form: StateFlow<SweetsForm> = _form.asStateFlow()

    private val imageImporter =
        ImageImporter(viewModelScope, convertImageUseCase, downloadImageUseCase) { imageUrl ->
            updateForm { it.copy(imageUrl = imageUrl) }
        }
    override val image: StateFlow<ImageInputState> = imageImporter.image
    override val importStatus: StateFlow<RunStatus<Unit>> = imageImporter.status

    private val _shops = MutableStateFlow<List<Shop>>(emptyList())
    override val shops: StateFlow<List<Shop>> = _shops.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    override val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _loadStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Loading())
    override val loadStatus: StateFlow<RunStatus<Unit>> = _loadStatus.asStateFlow()

    private val _saveStatus = MutableStateFlow<RunStatus<Long>>(RunStatus.Idle())
    override val saveStatus: StateFlow<RunStatus<Long>> = _saveStatus.asStateFlow()

    init {
        if (sweetsId == Screen.SweetsEdit.NEW_SWEETS_ID) _loadStatus.value = RunStatus.Success(Unit) else load()
        viewModelScope.launch { observeShopsUseCase().collect { _shops.value = it.data.orEmpty() } }
        viewModelScope.launch { observeCategoriesUseCase().collect { _categories.value = it.data.orEmpty() } }
    }

    private fun load() {
        viewModelScope.launch {
            val status = observeSweetsUseCase(sweetsId).first()
            val sweets = status.data
            if (sweets == null) {
                _loadStatus.value = RunStatus.Error(status.message.orEmpty())
                return@launch
            }
            if (restoredForm == null) updateForm { SweetsForm.from(sweets) }
            imageImporter.setSavedPath(sweets.imagePath)
            _loadStatus.value = RunStatus.Success(Unit)
        }
    }

    override fun updateForm(update: (SweetsForm) -> SweetsForm) {
        val form = _form.updateAndGet(update)
        savedStateHandle[KEY_FORM] = Json.encodeToString(form)
    }

    override fun importImage(imageBytes: ByteArray) = imageImporter.import(imageBytes)

    override fun importImageFromUrl(url: String) = imageImporter.importFromUrl(url)

    override fun removeImage() = imageImporter.remove()

    override fun save() {
        val isSaving = _saveStatus.value is RunStatus.Loading || _saveStatus.value is RunStatus.Success
        if (isSaving || importStatus.value is RunStatus.Loading) return
        _saveStatus.value = RunStatus.Loading()
        viewModelScope.launch {
            _saveStatus.value = saveSweetsUseCase(_form.value.toSweets(sweetsId), image.value.change)
        }
    }

    private companion object {
        const val KEY_FORM = "form"
    }
}
