package com.example.nutriscan.data.repositories

import com.example.nutriscan.data.repositories.models.NutritionReportExportData

/**
 * Repository responsable de la génération de rapports nutritionnels PDF partageables.
 */
interface ReportExportRepository {
    suspend fun exportNutritionReportPdf(reportData: NutritionReportExportData): String
}
