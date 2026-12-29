package dev.seabat.cop.ui.screens.report

import androidx.lifecycle.SavedStateHandle
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.model.Shop
import dev.seabat.cop.domain.model.Sweets
import dev.seabat.cop.domain.usecase.ConvertImageUseCaseContract
import dev.seabat.cop.domain.usecase.DeleteReportUseCaseContract
import dev.seabat.cop.domain.usecase.DownloadImageUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveReportUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveShopsUseCaseContract
import dev.seabat.cop.domain.usecase.ObserveSweetsListUseCaseContract
import dev.seabat.cop.domain.usecase.SaveReportUseCaseContract
import dev.seabat.cop.ui.screens.report.detail.ReportDetailViewModel
import dev.seabat.cop.ui.screens.report.edit.ReportEditViewModel
import dev.seabat.cop.ui.screens.report.edit.ReportForm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModelTest {
    private val now = LocalDateTime(2026, 12, 29, 14, 5)
    private val report =
        Report(
            id = 3,
            dateTime = LocalDateTime(2026, 1, 2, 9, 30),
            shopId = 7,
            shopName = "店",
            sweetsId = 5,
            sweetsName = "タルト",
            rating = 4,
            comment = "おいしい"
        )
    private val tart = Sweets(id = 5, name = "タルト", shopId = 7, shopName = "店")
    private val otherTart = Sweets(id = 6, name = "タルト", shopId = 8, shopName = "別の店")
    private val source = MutableStateFlow<RunStatus<Report>>(RunStatus.Success(report.copy(imagePath = "/old.jpg")))
    private val saved = mutableListOf<Pair<Report, ImageChange>>()

    private val observeReport =
        object : ObserveReportUseCaseContract {
            override fun invoke(reportId: Long) = source
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun editViewModel(reportId: Long, handle: SavedStateHandle = SavedStateHandle()) =
        ReportEditViewModel(
            reportId,
            handle,
            observeReport,
            object : SaveReportUseCaseContract {
                override suspend fun invoke(report: Report, imageChange: ImageChange): RunStatus<Long> {
                    saved += report to imageChange
                    return RunStatus.Success(3)
                }
            },
            object : ObserveShopsUseCaseContract {
                override fun invoke() =
                    MutableStateFlow<RunStatus<List<Shop>>>(RunStatus.Success(listOf(Shop(id = 7, name = "店"))))
            },
            object : ObserveSweetsListUseCaseContract {
                override fun invoke() = MutableStateFlow<RunStatus<List<Sweets>>>(RunStatus.Success(listOf(tart, otherTart)))
            },
            object : ConvertImageUseCaseContract {
                override suspend fun invoke(imageBytes: ByteArray) = RunStatus.Success(byteArrayOf(9))
            },
            object : DownloadImageUseCaseContract {
                override suspend fun invoke(url: String) = RunStatus.Success(byteArrayOf(9))
            },
            now
        )

    @Test
    fun 新規登録は今の日時を入れ評価を付けるまで保存しない() = runTest {
        val viewModel = editViewModel(0)
        viewModel.updateForm { it.copy(shopName = " 店 ", sweetsName = " プリン ") }
        viewModel.save()
        advanceUntilIdle()
        assertTrue(saved.isEmpty())

        viewModel.updateForm { it.copy(rating = 5) }
        viewModel.save()
        viewModel.save()
        advanceUntilIdle()
        assertEquals(Report(dateTime = now, shopName = "店", sweetsName = "プリン", rating = 5), saved.single().first)
    }

    @Test
    fun 編集では今の内容を読み込みそのまま保存できる() = runTest {
        val viewModel = editViewModel(3)
        advanceUntilIdle()
        assertEquals("/old.jpg", viewModel.image.value.preview)
        viewModel.save()
        advanceUntilIdle()
        assertEquals(report to ImageChange.Keep, saved.single())
    }

    @Test
    fun アプリが終了させられても入力内容を復元する() = runTest {
        val handle = SavedStateHandle()
        editViewModel(3, handle).also { advanceUntilIdle() }.updateForm { it.copy(comment = "入力の途中") }
        val restored = editViewModel(3, handle)
        advanceUntilIdle()
        assertEquals("入力の途中", restored.form.value.comment)
        assertEquals(report.dateTime, restored.form.value.dateTime)
    }

    @Test
    fun スイーツを選ぶとお店も入りお店を変えるとスイーツの選択を外す() {
        val selected = ReportForm(dateTime = now).withSweets(tart)
        assertEquals(7, selected.shopId)
        assertEquals("店", selected.shopName)
        assertNull(selected.withShopName("別の店").sweetsId)
        assertNull(selected.withShop(Shop(id = 8, name = "別の店")).sweetsId)
        assertNull(selected.withSweetsName("プリン").sweetsId)
        assertEquals(7, selected.withSweetsName("プリン").shopId)
    }

    @Test
    fun スイーツの候補を入力したお店と名前で絞る() {
        val all = listOf(tart, otherTart)
        val form = ReportForm(dateTime = now)
        assertEquals(all, form.sweetsCandidates(all))
        assertEquals(listOf(otherTart), form.withShopName("別").sweetsCandidates(all))
        assertEquals(listOf(tart), form.withShop(Shop(id = 7, name = "店")).sweetsCandidates(all))
        assertTrue(form.withSweetsName("プリン").sweetsCandidates(all).isEmpty())
        assertTrue(form.withSweets(tart).sweetsCandidates(all).isEmpty())
    }

    @Test
    fun 登録済みのスイーツにつながらないときだけ知らせる() {
        val all = listOf(tart)
        val form = ReportForm(dateTime = now, sweetsName = "タルト")
        assertFalse(form.isUnregisteredSweets(all))
        assertFalse(form.withShopName(" 店 ").isUnregisteredSweets(all))
        assertTrue(form.withShopName("別の店").isUnregisteredSweets(all))
        assertTrue(form.copy(shopName = "店", sweetsName = "プリン").isUnregisteredSweets(all))
    }

    @Test
    fun 削除後は見つからない表示にしない() = runTest {
        val viewModel =
            ReportDetailViewModel(
                3,
                observeReport,
                object : DeleteReportUseCaseContract {
                    override suspend fun invoke(reportId: Long): RunStatus<Unit> {
                        source.value = RunStatus.Error("レポートが見つかりません")
                        return RunStatus.Success(Unit)
                    }
                }
            )
        advanceUntilIdle()
        viewModel.delete()
        advanceUntilIdle()
        assertIs<RunStatus.Success<Unit>>(viewModel.deleteStatus.value)
        assertEquals("タルト", viewModel.report.value.data?.sweetsName)
    }
}
