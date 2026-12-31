package dev.seabat.cop.ui.screens.reservation.edit

import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.ui.components.ShopAndSweets
import dev.seabat.cop.ui.media.ImageInputState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDateTime

class MockReservationEditViewModel : ReservationEditViewModelContract {
    override val form: StateFlow<ReservationForm> =
        MutableStateFlow(
            ReservationForm(
                dateTime = LocalDateTime(2026, 12, 31, 14, 0),
                names = ShopAndSweets(shopId = 1, shopName = "パティスリー さくら", sweetsName = "いちご"),
                phoneNumber = "03-1234-5678"
            )
        )
    override val image: StateFlow<ImageInputState> = MutableStateFlow(ImageInputState())
    override val importStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Idle())
    override val shops: StateFlow<List<Shop>> =
        MutableStateFlow(listOf(Shop(id = 1, name = "パティスリー さくら", phoneNumber = "03-1234-5678")))
    override val sweets: StateFlow<List<Sweets>> =
        MutableStateFlow(listOf(Sweets(id = 1, name = "いちごのタルト", shopId = 1, shopName = "パティスリー さくら")))
    override val loadStatus: StateFlow<RunStatus<Unit>> = MutableStateFlow(RunStatus.Success(Unit))
    override val saveStatus: StateFlow<RunStatus<Long>> = MutableStateFlow(RunStatus.Idle())

    override fun updateForm(update: (ReservationForm) -> ReservationForm) = Unit

    override fun importImage(imageBytes: ByteArray) = Unit

    override fun removeImage() = Unit

    override fun save() = Unit
}
