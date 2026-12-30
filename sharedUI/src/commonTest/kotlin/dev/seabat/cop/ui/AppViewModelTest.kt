package dev.seabat.cop.ui

import dev.seabat.cop.domain.model.Reservation
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.usecase.ObserveReservationsUseCaseContract
import dev.seabat.cop.domain.usecase.SyncReservationNotificationsUseCaseContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun 予約が変わるたびと画面を表示したときに通知を合わせる() = runTest {
        val reservations = MutableStateFlow<RunStatus<List<Reservation>>>(RunStatus.Success(emptyList()))
        var count = 0
        val viewModel =
            AppViewModel(
                object : ObserveReservationsUseCaseContract {
                    override fun invoke() = reservations
                },
                object : SyncReservationNotificationsUseCaseContract {
                    override suspend fun invoke(): RunStatus<Unit> {
                        count++
                        return RunStatus.Success(Unit)
                    }
                }
            )
        advanceUntilIdle()
        assertEquals(1, count)

        reservations.value = RunStatus.Success(emptyList())
        advanceUntilIdle()
        assertEquals(2, count)

        viewModel.syncNotifications()
        advanceUntilIdle()
        assertEquals(3, count)
    }
}
