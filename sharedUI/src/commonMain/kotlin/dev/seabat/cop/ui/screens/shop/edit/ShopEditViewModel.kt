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
import dev.seabat.cop.ui.media.ImageImporter
import dev.seabat.cop.ui.media.ImageInputState
import dev.seabat.cop.ui.navigation.Screen
import dev.seabat.cop.ui.util.toOpenableUrl
import kotlinx.coroutines.Job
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
    downloadImageUseCase: DownloadImageUseCaseContract
) : ViewModel(),
    ShopEditViewModelContract {
    // カメラの起動中などにアプリが終了させられても、入力した内容を失わないように保存しておく
    private val restoredForm: ShopForm? =
        savedStateHandle.get<String>(KEY_FORM)?.let { Json.decodeFromString<ShopForm>(it) }

    private val _form = MutableStateFlow(restoredForm ?: ShopForm())
    override val form: StateFlow<ShopForm> = _form.asStateFlow()

    private val imageImporter =
        ImageImporter(viewModelScope, convertImageUseCase, downloadImageUseCase) { imageUrl ->
            updateForm { it.copy(imageUrl = imageUrl) }
        }
    override val image: StateFlow<ImageInputState> = imageImporter.image
    override val importStatus: StateFlow<RunStatus<Unit>> = imageImporter.status

    private val _loadStatus = MutableStateFlow<RunStatus<Unit>>(RunStatus.Loading())
    override val loadStatus: StateFlow<RunStatus<Unit>> = _loadStatus.asStateFlow()

    // 画像を作っている間にアプリが終了させられたら、お店は保存済み。もう一度保存して二重に登録しないように、画面を閉じる
    private val _saveStatus =
        MutableStateFlow<RunStatus<Long>>(
            savedStateHandle.get<Long>(KEY_SAVED_ID)?.let { RunStatus.Success(it) } ?: RunStatus.Idle()
        )
    override val saveStatus: StateFlow<RunStatus<Long>> = _saveStatus.asStateFlow()

    private val _pageCapture = MutableStateFlow<ShopPageCapture?>(null)
    override val pageCapture: StateFlow<ShopPageCapture?> = _pageCapture.asStateFlow()

    // 画像を付ける、保存済みのお店
    private var savedShopId: Long? = null
    private var attachImageJob: Job? = null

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
            imageImporter.setSavedPath(shop.imagePath)
            _loadStatus.value = RunStatus.Success(Unit)
        }
    }

    override fun updateForm(update: (ShopForm) -> ShopForm) {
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
        val shop = _form.value.toShop(shopId)
        val image = image.value
        viewModelScope.launch {
            // 待っている間にアプリを閉じても入力した内容を失わないように、画像を作る前にお店を保存する
            val status = saveShopUseCase(shop, image.change)
            val savedId = status.data
            if (savedId == null) {
                _saveStatus.value = status
                return@launch
            }
            savedStateHandle[KEY_SAVED_ID] = savedId
            // 編集で画像を外したときは savedPath が残っている。わざと外したので、作り直さない
            val hasNoImage = image.savedPath == null && image.preview == null
            if (hasNoImage && shop.url.isNotEmpty()) {
                savedShopId = savedId
                startPageCapture(shop.url)
            } else {
                _saveStatus.value = status
            }
        }
    }

    private fun startPageCapture(shopUrl: String) {
        val url = toOpenableUrl(shopUrl)
        _pageCapture.value =
            when {
                url == null -> ShopPageCapture.Failed("お店の URL を開けないため、画像を作れませんでした")
                // Android も iOS も、暗号化されない http の通信を既定で禁止している
                !url.startsWith("https://", ignoreCase = true) ->
                    ShopPageCapture.Failed("https:// で始まる URL ではないため、画像を作れませんでした")
                else -> ShopPageCapture.Capturing(url)
            }
    }

    override fun onPageCaptured(imageBytes: ByteArray) {
        val shopId = savedShopId ?: return
        val pageUrl = (_pageCapture.value as? ShopPageCapture.Capturing)?.url
        if (!isCapturing() || attachImageJob != null) return
        attachImageJob =
            viewModelScope.launch {
                val converted = convertImageUseCase(imageBytes)
                val jpegBytes = converted.data
                if (jpegBytes == null) {
                    onPageCaptureFailed("お店のページから画像を作れませんでした")
                    return@launch
                }
                // 待っている間に、予約の通知から開いた別の編集画面で直されていることがあるため、今の内容を読み直す。
                // 画像が付いていれば置き換えず、お店が消されていれば作り直さない。
                // お店の URL が変わっていれば、撮ったのは前の URL のページなので付けない
                val shop = observeShopUseCase(shopId).first().data
                if (shop == null || shop.imagePath != null || toOpenableUrl(shop.url) != pageUrl) {
                    finishWithoutImage()
                    return@launch
                }
                // お店のページは画像の URL ではないため、取り込み元には残さない
                val status = saveShopUseCase(shop.copy(imageUrl = ""), ImageChange.Replace(jpegBytes))
                if (!isCapturing()) return@launch
                if (status.data == null) onPageCaptureFailed("画像を保存できませんでした") else _saveStatus.value = status
            }
    }

    override fun onPageCaptureFailed(message: String) {
        if (isCapturing()) _pageCapture.value = ShopPageCapture.Failed(message)
    }

    override fun finishWithoutImage() {
        val shopId = savedShopId ?: return
        if (_saveStatus.value !is RunStatus.Loading) return
        attachImageJob?.cancel()
        if (_pageCapture.value is ShopPageCapture.Failed) _pageCapture.value = null
        // 作っている途中なら pageCapture を残す。消すと、画面が閉じるまでの間に入力欄が表示される
        _saveStatus.value = RunStatus.Success(shopId)
    }

    private fun isCapturing() = _saveStatus.value is RunStatus.Loading && _pageCapture.value is ShopPageCapture.Capturing

    private companion object {
        const val KEY_FORM = "form"
        const val KEY_SAVED_ID = "savedId"
    }
}
