package dev.seabat.cop.domain.usecase

import dev.seabat.cop.data.repository.ImageRepositoryContract
import dev.seabat.cop.data.repository.ReportRepositoryContract
import dev.seabat.cop.data.repository.ShopRepositoryContract
import dev.seabat.cop.data.repository.SweetsRepositoryContract
import dev.seabat.cop.domain.model.ImageChange
import dev.seabat.cop.domain.model.Report
import dev.seabat.cop.domain.model.RunStatus
import dev.seabat.cop.domain.util.logd
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SaveReportUseCase(
    private val reportRepository: ReportRepositoryContract,
    private val shopRepository: ShopRepositoryContract,
    private val sweetsRepository: SweetsRepositoryContract,
    private val imageRepository: ImageRepositoryContract
) : SaveReportUseCaseContract {
    override suspend operator fun invoke(report: Report, imageChange: ImageChange): RunStatus<Long> {
        if (report.shopName.isBlank()) return RunStatus.Error("店名を入力してください")
        if (report.sweetsName.isBlank()) return RunStatus.Error("スイーツ名を入力してください")
        if (report.rating !in RATING_RANGE) return RunStatus.Error("評価を付けてください")
        // 途中で画面を閉じても、画像だけが残る・記録だけが変わる状態にしない
        return withContext(NonCancellable) { save(report, imageChange) }
    }

    private suspend fun save(report: Report, imageChange: ImageChange): RunStatus<Long> =
        try {
            val linkedReport = linkSweets(linkShop(report))
            val oldFileName = reportRepository.findImageFileName(report.id)
            val reportId =
                imageRepository.saveWithImage(oldFileName, imageChange) { fileName ->
                    reportRepository.save(linkedReport, fileName)
                }
            RunStatus.Success(reportId)
        } catch (e: Exception) {
            logd(message = "レポートを保存できませんでした: ${e.message}")
            RunStatus.Error("レポートを保存できませんでした")
        }

    private suspend fun linkShop(report: Report): Report {
        val shop =
            report.shopId?.let { shopRepository.observeShop(it).first() }
                ?: shopRepository.findByName(report.shopName)
        return report.copy(shopId = shop?.id, shopName = shop?.name ?: report.shopName)
    }

    private suspend fun linkSweets(report: Report): Report {
        val sweets =
            report.sweetsId?.let { sweetsRepository.observeSweets(it).first() }
                ?: sweetsRepository.findByName(report.sweetsName, report.shopId, report.shopName)
        return report.copy(sweetsId = sweets?.id, sweetsName = sweets?.name ?: report.sweetsName)
    }

    private companion object {
        val RATING_RANGE = 1..5
    }
}
