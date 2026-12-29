package dev.seabat.cop.ui.screens.sweets.edit

import dev.seabat.cop.domain.model.Category
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MockSweetsEditViewModel : SweetsEditViewModelContract {
    override val form: StateFlow<SweetsForm> = MutableStateFlow(SweetsForm(name = "いちごのタルト", shopName = "パティスリー", price = "680"))
    override val image: StateFlow<ImageInputState> = MutableStateFlow(ImageInputState())
    override val shops: StateFlow<List<Shop>> = MutableStateFlow(listOf(Shop(id = 1, name = "パティスリー さくら")))
    override val categories: StateFlow<List<Category>> =
        MutableStateFlow(listOf(Category(2, "ケーキ"), Category(3, "タルト・パイ"), Category(1, "その他")))
    override val loadStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Success(Unit))
    override val importStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())
    override val saveStatus: StateFlow<RunStatus<Long>> = MutableStateFlow(RunStatus.Idle())

    override fun updateForm(update: (SweetsForm) -> SweetsForm) = Unit

    override fun importImage(imageBytes: ByteArray) = Unit

    override fun importImageFromUrl(url: String) = Unit

    override fun removeImage() = Unit

    override fun save() = Unit
}
