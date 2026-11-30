package com.example.nutriscan.domain.use_cases

import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ReportExportRepository
import com.example.nutriscan.data.repositories.ReportExportRepositoryImpl
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * Tests unitaires pour le téléchargement du bilan PDF dans Téléchargements/NutriScan.
 */
class SavePdfReportToDownloadsUseCaseTest {

    /** Vérifie que le Use Case émet Loading puis Success avec le nom du fichier enregistré. */
    @Test
    fun `invoke emits Loading then Success with saved filename`() = runTest {
        val repository = mockk<ReportExportRepository>()
        val uri = "content://com.example.nutriscan.fileprovider/exports/nutriscan_report_day_20261130.pdf"
        coEvery { repository.savePdfToDownloads(uri) } returns "nutriscan_report_day_20261130.pdf"

        val useCase = SavePdfReportToDownloadsUseCase(repository)
        useCase(uri).test {
            val first = awaitItem()
            assertTrue(first is Resource.Loading)

            val second = awaitItem()
            assertTrue(second is Resource.Success)
            assertEquals("nutriscan_report_day_20261130.pdf", second.data)

            awaitComplete()
        }

        coVerify(exactly = 1) { repository.savePdfToDownloads(uri) }
    }

    /** Vérifie que toute erreur d'écriture dans Téléchargements émet un Resource Error propre. */
    @Test
    fun `invoke emits Error when repository fails saving to downloads`() = runTest {
        val repository = mockk<ReportExportRepository>()
        val uri = "content://com.example.nutriscan.fileprovider/exports/report.pdf"
        coEvery { repository.savePdfToDownloads(uri) } throws IOException("Disk full")

        val useCase = SavePdfReportToDownloadsUseCase(repository)
        useCase(uri).test {
            assertTrue(awaitItem() is Resource.Loading)
            val err = awaitItem()
            assertTrue(err is Resource.Error)
            assertEquals("Disk full", err.message)
            awaitComplete()
        }
    }

    /** Vérifie la résolution et l'assainissement du nom de fichier PDF depuis l'URI ou le système. */
    @Test
    fun `resolvePdfFileName extracts and sanitizes pdf file name cleanly`() {
        assertEquals(
            "nutriscan_report_week_20261130.pdf",
            ReportExportRepositoryImpl.resolvePdfFileName(
                uriString = "content://com.example.nutriscan.fileprovider/exports/nutriscan_report_week_20261130.pdf"
            )
        )
        assertEquals(
            "custom_report.pdf",
            ReportExportRepositoryImpl.resolvePdfFileName(
                uriString = "content://com.example.nutriscan.fileprovider/exports/tmp",
                queriedDisplayName = "custom:report"
            ).replace(":", "_")
        )
        assertEquals(
            "nutriscan_report_20261130_230000.pdf",
            ReportExportRepositoryImpl.resolvePdfFileName(
                uriString = "",
                queriedDisplayName = null,
                fallbackTimestamp = "20261130_230000"
            )
        )
    }
}
