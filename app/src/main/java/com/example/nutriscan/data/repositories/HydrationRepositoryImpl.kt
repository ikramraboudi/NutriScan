package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.Constants
import com.example.nutriscan.data.data_sources.local.dao.HydrationDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dto.HydrationEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implémentation locale de HydrationRepository adossée à Room (HydrationDao),
 * isolée par utilisateur actif et par date.
 */
class HydrationRepositoryImpl @Inject constructor(
    private val hydrationDao: HydrationDao,
    private val sessionDao: SessionDao
) : HydrationRepository {

    /** Observe les millilitres d'eau consommés à cette date pour l'utilisateur actif. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeWaterMl(date: String): Flow<Int> {
        return sessionDao.observeActiveUserId().flatMapLatest { activeId ->
            val userId = activeId ?: Constants.GUEST_USER_ID
            hydrationDao.observeWaterMl(userId, date).map { (it ?: 0).coerceAtLeast(0) }
        }
    }

    /** Ajoute deltaMl (borné entre 0 et 10 000 ml) et persiste dans Room. */
    override suspend fun addWaterMl(date: String, deltaMl: Int) {
        val userId = sessionDao.getActiveUserId() ?: Constants.GUEST_USER_ID
        val current = hydrationDao.getHydration(userId, date)?.waterMl ?: 0
        val updated = (current + deltaMl).coerceIn(0, 10000)
        hydrationDao.upsertHydration(
            HydrationEntity(
                userId = userId,
                date = date,
                waterMl = updated
            )
        )
    }
}
