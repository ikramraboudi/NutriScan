package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.NutritionReportExportData

/**
 * Repository responsable de la génération de rapports nutritionnels PDF partageables.
 */
interface ReportExportRepository {
    /** Génère le fichier PDF du bilan nutritionnel et retourne son URI FileProvider. */
    suspend fun exportNutritionReportPdf(reportData: NutritionReportExportData): String

    /** Copie le PDF généré dans Téléchargements/NutriScan et retourne le nom du fichier enregistré. */
    suspend fun savePdfToDownloads(sourceUri: String): String
}
