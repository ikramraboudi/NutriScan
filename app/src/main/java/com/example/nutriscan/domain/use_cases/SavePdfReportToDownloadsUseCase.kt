package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.ReportExportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case enregistrant un bilan PDF déjà généré dans le dossier public Téléchargements/NutriScan.
 */
class SavePdfReportToDownloadsUseCase @Inject constructor(
    private val reportExportRepository: ReportExportRepository
) {

    /** Sauvegarde le PDF identifié par [sourceUri] et émet le nom du fichier enregistré. */
    operator fun invoke(sourceUri: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            val savedFileName = reportExportRepository.savePdfToDownloads(sourceUri)
            emit(Resource.Success(savedFileName))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "PDF download error"))
        }
    }
}
