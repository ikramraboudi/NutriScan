package com.example.nutriscan.data.repositories

import android.app.Application
import app.cash.turbine.test
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import com.example.nutriscan.data.data_sources.local.dto.SessionEntity
import com.example.nutriscan.data.data_sources.local.dto.UserEntity
import com.example.nutriscan.domain.use_cases.ObserveProfilePhotoUseCase
import com.example.nutriscan.domain.use_cases.UpdateProfilePhotoUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProfilePhotoTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private class FakeUserDao : UserDao {
        private val users = linkedMapOf<String, UserEntity>()
        private val state = MutableStateFlow<Map<String, UserEntity>>(emptyMap())

        override suspend fun insertUser(user: UserEntity) {
            users[user.userId] = user
            state.value = users.toMap()
        }

        override suspend fun findByLoginIdentifier(identifier: String): UserEntity? = null
        override suspend fun findAllMatchingIdentifierOrName(identifier: String): List<UserEntity> = emptyList()
        override suspend fun getUserById(userId: String): UserEntity? = users[userId]
        override fun observeUserById(userId: String): Flow<UserEntity?> = state.map { it[userId] }

        override suspend fun updateAvatarUri(userId: String, avatarUri: String?) {
            users[userId]?.let {
                users[userId] = it.copy(avatarUri = avatarUri)
                state.value = users.toMap()
            }
        }
    }

    private class FakeSessionDao(userId: String?) : SessionDao {
        private val active = MutableStateFlow(userId)
        override fun observeActiveUserId(): Flow<String?> = active
        override suspend fun getActiveUserId(): String? = active.value
        override suspend fun saveSession(session: SessionEntity) {
            active.value = session.activeUserId
        }
        override suspend fun clearSession(timestamp: Long) {
            active.value = null
        }
    }

    private class FakeGoalDao : NutritionGoalDao {
        override fun observeGoal(userId: String): Flow<NutritionGoalEntity?> = MutableStateFlow(null)
        override suspend fun getGoal(userId: String): NutritionGoalEntity? = null
        override fun observeLanguageCode(userId: String): Flow<String?> = MutableStateFlow("fr")
        override suspend fun saveGoal(goal: NutritionGoalEntity) = Unit
    }

    @Test
    fun `updateProfilePhoto copies file to private avatars dir and persists uri per user`() = runTest {
        val filesDir = tempFolder.newFolder("files")
        val sourceImage = tempFolder.newFile("picked_avatar.jpg").apply {
            writeBytes(byteArrayOf(1, 2, 3, 4, 5))
        }
        val app = mockk<Application> {
            every { getFilesDir() } returns filesDir
        }

        val userDao = FakeUserDao()
        val userId = "user-42"
        userDao.insertUser(
            UserEntity(
                userId = userId,
                fullName = "Lina",
                username = "lina",
                passwordHash = "salt:hash"
            )
        )
        val repo = ProfileRepositoryImpl(FakeGoalDao(), userDao, FakeSessionDao(userId), app)
        val updateUseCase = UpdateProfilePhotoUseCase(repo)
        val observeUseCase = ObserveProfilePhotoUseCase(repo)

        updateUseCase(sourceImage.toURI().toString()).test {
            assertTrue(awaitItem() is Resource.Loading)
            val success = awaitItem()
            assertTrue(success is Resource.Success)
            val savedUri = success.data
            assertNotNull(savedUri)
            val expectedDest = File(filesDir, "avatars/user_$userId.jpg")
            assertTrue(expectedDest.exists())
            assertEquals(expectedDest.toURI().toString(), savedUri)
            awaitComplete()
        }

        val observed = observeUseCase().first()
        assertTrue(observed is Resource.Success)
        assertTrue(observed.data!!.contains("user_$userId.jpg"))

        // Suppression
        updateUseCase(null).test {
            assertTrue(awaitItem() is Resource.Loading)
            val cleared = awaitItem()
            assertTrue(cleared is Resource.Success)
            assertNull(cleared.data)
            awaitComplete()
        }
        assertFalse(File(filesDir, "avatars/user_$userId.jpg").exists())
        assertNull(userDao.getUserById(userId)?.avatarUri)
    }
}
