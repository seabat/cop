package dev.seabat.cop.ui.screens.shop.edit

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockShopEditViewModel : ShopEditViewModelContract {
    override val form: StateFlow<ShopForm> = MutableStateFlow(ShopForm(name = "パティスリー さくら", rating = 4))
    override val image: StateFlow<ImageInputState> = MutableStateFlow(ImageInputState())
    override val loadStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Success(Unit))
    override val importStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())
    override val saveStatus: StateFlow<RunStatus<Long>> = MutableStateFlow(RunStatus.Idle())
    override val pageCapture: StateFlow<ShopPageCapture?> = MutableStateFlow(null)

    override fun updateForm(update: (ShopForm) -> ShopForm) = Unit

    override fun importImage(imageBytes: ByteArray) = Unit

    override fun importImageFromUrl(url: String) = Unit

    override fun removeImage() = Unit

    override fun save() = Unit

    override fun onPageCaptured(imageBytes: ByteArray) = Unit

    override fun onPageCaptureFailed(message: String) = Unit

    override fun finishWithoutImage() = Unit
}
