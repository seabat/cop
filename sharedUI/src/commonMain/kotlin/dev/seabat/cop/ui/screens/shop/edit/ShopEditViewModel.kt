package dev.seabat.cop.ui.screens.shop.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopUseCaseContract
import dev.seabat.cop.domain.usecase.SaveShopUseCaseContract
import dev.seabat.cop.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class ShopEditViewModel(
    private val shopId: Long,
    private val savedStateHandle: SavedStateHandle,
    private val observeShopUseCase: ObserveShopUseCaseContract,
    private val saveShopUseCase: SaveShopUseCaseContract,
    private val convertImageUseCase: ConvertImageUseCaseContract,
    private val downloadImageUseCase: DownloadImageUseCaseContract
) : ViewModel(),
    ShopEditViewModelContract {
    // カメラの起動中などにアプリが終了させられても、入力した内容を失わないように保存しておく
    private val restoredForm: ShopForm? =
        savedStateHandle.get<String>(KEY_FORM)?.let { Json.decodeFromString<ShopForm>(it) }

    private val _form = MutableStateFlow(restoredForm ?: ShopForm())
    override val form: StateFlow<ShopForm> = _form.asStateFlow()

    private val _image = MutableStateFlow(ShopImageState())
    override val image: StateFlow<ShopImageState> = _image.asStateFlow()

    private val _loadStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Loading())
    override val loadStatus: StateFlow<RunStatus<Unit>> = _loadStatus.asStateFlow()

    private val _importStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Idle())
    override val importStatus: StateFlow<RunStatus<Unit>> = _importStatus.asStateFlow()

    private val _saveStatus = MutableStateFlow<RunStatus<Long>>(RunStatus.Idle())
    override val saveStatus: StateFlow<RunStatus<Long>> = _saveStatus.asStateFlow()

    init {
        if (shopId == Screen.ShopEdit.NEW_SHOP_ID) _loadStatus.value = RunStatus.Success(Unit) else load()
    }

    private fun load() {
        viewModelScope.launch {
            val status = observeShopUseCase(shopId).first()
            val shop = status.data
            if (shop == null) {
                _loadStatus.value = RunStatus.Error(status.message.orEmpty())
                return@launch
            }
            if (restoredForm == null) updateForm { ShopForm.from(shop) }
            _image.update { it.copy(savedPath = shop.imagePath) }
            _loadStatus.value = RunStatus.Success(Unit)
        }
    }

    override fun updateForm(update: (ShopForm) -> ShopForm) {
        val form = _form.updateAndGet(update)
        savedStateHandle[KEY_FORM] = Json.encodeToString(form)
    }

    // 写真を選び直したら、前の画像の取り込み元の URL は残さない
    override fun importImage(imageBytes: ByteArray) = startImport(imageUrl = "") { convertImageUseCase(imageBytes) }

    override fun importImageFromUrl(url: String) {
        val imageUrl = url.trim()
        startImport(imageUrl) { downloadImageUseCase(imageUrl) }
    }

    private fun startImport(imageUrl: String, readImage: suspend () -> RunStatus<ByteArray>) {
        if (_importStatus.value is RunStatus.Loading) return
        _importStatus.value = RunStatus.Loading()
        viewModelScope.launch {
            val result = readImage()
            val imageBytes = result.data
            if (imageBytes == null) {
                _importStatus.value = RunStatus.Error(result.message.orEmpty())
                return@launch
            }
            _image.update { it.copy(change = ImageChange.Replace(imageBytes)) }
            updateForm { it.copy(imageUrl = imageUrl) }
            _importStatus.value = RunStatus.Success(Unit)
        }
    }

    override fun removeImage() {
        _image.update { it.copy(change = ImageChange.Remove) }
        updateForm { it.copy(imageUrl = "") }
        // 前の取り込みの失敗を表示したままにしない
        _importStatus.value = RunStatus.Idle()
    }

    override fun save() {
        val isSaving = _saveStatus.value is RunStatus.Loading || _saveStatus.value is RunStatus.Success
        if (isSaving || _importStatus.value is RunStatus.Loading) return
        _saveStatus.value = RunStatus.Loading()
        viewModelScope.launch {
            _saveStatus.value = saveShopUseCase(_form.value.toShop(shopId), _image.value.change)
        }
    }

    private companion object {
        const val KEY_FORM = "form"
    }
}
