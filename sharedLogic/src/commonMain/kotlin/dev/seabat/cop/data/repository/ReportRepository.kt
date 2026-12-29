package dev.seabat.cop.data.repository

import dev.seabat.cop.data.database.dao.ReportDao
import dev.seabat.cop.data.database.entity.ReportEntity
import dev.seabat.cop.data.database.entity.ReportWithNames
import dev.seabat.cop.data.datasource.ImageStorageDataSourceContract
import dev.seabat.cop.domain.model.Report
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime

class ReportRepository(
    private val reportDao: ReportDao,
    private val imageStorageDataSource: ImageStorageDataSourceContract
) : ReportRepositoryContract {
    override fun observeReports(): Flow<List<Report>> =
        reportDao.observeAll().map { list -> list.map { it.toDomainModel() } }

    override fun observeReport(id: Long): Flow<Report?> = reportDao.observeById(id).map { it?.toDomainModel() }

    override suspend fun findImageFileName(id: Long): String? = reportDao.findById(id)?.imageFileName

    override suspend fun save(report: Report, imageFileName: String?): Long = reportDao.save(report.toEntity(imageFileName))

    override suspend fun delete(id: Long) {
        reportDao.deleteById(id)
    }

    private fun ReportWithNames.toDomainModel() =
        Report(
            id = report.id,
            dateTime = LocalDateTime.parse(report.dateTime),
            shopId = report.shopId,
            shopName = currentShopName ?: report.shopName,
            sweetsId = report.sweetsId,
            sweetsName = currentSweetsName ?: report.sweetsName,
            rating = report.rating,
            comment = report.comment,
            imagePath = report.imageFileName?.let { imageStorageDataSource.pathOf(it) },
            sweetsImagePath = sweetsImageFileName?.let { imageStorageDataSource.pathOf(it) }
        )

    private fun Report.toEntity(imageFileName: String?) =
        ReportEntity(
            id = id,
            dateTime = dateTime.toMinuteText(),
            shopId = shopId,
            shopName = shopName,
            sweetsId = sweetsId,
            sweetsName = sweetsName,
            rating = rating,
            comment = comment,
            imageFileName = imageFileName
        )

    /** 文字の順で並べられるよう、秒以下を落として長さをそろえる */
    private fun LocalDateTime.toMinuteText(): String = date.atTime(LocalTime(hour, minute)).toString()
}
