package com.example.nutriscan.data.repositories

import com.example.nutriscan.common.AuthErrorCode
import com.example.nutriscan.common.AuthException
import com.example.nutriscan.data.data_sources.local.ProductMemoryCache
import com.example.nutriscan.data.data_sources.local.dao.HydrationDao
import com.example.nutriscan.data.data_sources.local.dao.MealEntryDao
import com.example.nutriscan.data.data_sources.local.dao.NutritionGoalDao
import com.example.nutriscan.data.data_sources.local.dao.ProductDao
import com.example.nutriscan.data.data_sources.local.dao.SessionDao
import com.example.nutriscan.data.data_sources.local.dao.UserDao
import com.example.nutriscan.data.data_sources.local.dto.HydrationEntity
import com.example.nutriscan.data.data_sources.local.dto.MealEntryEntity
import com.example.nutriscan.data.data_sources.local.dto.NutritionGoalEntity
import com.example.nutriscan.data.data_sources.local.dto.ProductEntity
import com.example.nutriscan.data.data_sources.local.dto.SessionEntity
import com.example.nutriscan.data.data_sources.local.dto.UserEntity
import com.example.nutriscan.data.data_sources.remote.OpenFoodFactsApi
import com.example.nutriscan.data.repositories.models.MealEntryData
import com.example.nutriscan.data.repositories.models.NutritionGoalData
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthRepositoryImplTest {

    private class FakeUserDao : UserDao {
        private val users = linkedMapOf<String, UserEntity>()
        private val state = MutableStateFlow<Map<String, UserEntity>>(emptyMap())

        fun allUsers(): Collection<UserEntity> = users.values

        override suspend fun insertUser(user: UserEntity) {
            users[user.userId] = user
            state.value = users.toMap()
        }

        override suspend fun findByLoginIdentifier(identifier: String): UserEntity? {
            return users.values.firstOrNull {
                it.username.equals(identifier, ignoreCase = true) ||
                    (it.email.isNotBlank() && it.email.equals(identifier, ignoreCase = true))
            }
        }

        override suspend fun findAllMatchingIdentifierOrName(identifier: String): List<UserEntity> {
            return users.values.filter {
                it.username.equals(identifier, ignoreCase = true) ||
                    (it.email.isNotBlank() && it.email.equals(identifier, ignoreCase = true)) ||
                    it.fullName.equals(identifier, ignoreCase = true)
            }
        }

        override suspend fun getUserById(userId: String): UserEntity? = users[userId]

        override fun observeUserById(userId: String): Flow<UserEntity?> = state.map { it[userId] }

        override suspend fun updateAvatarUri(userId: String, avatarUri: String?) {
            users[userId]?.let { existing ->
                users[userId] = existing.copy(avatarUri = avatarUri)
                state.value = users.toMap()
            }
        }
    }

    private class FakeSessionDao : SessionDao {
        private val activeUser = MutableStateFlow<String?>(null)

        override fun observeActiveUserId(): Flow<String?> = activeUser

        override suspend fun getActiveUserId(): String? = activeUser.value

        override suspend fun saveSession(session: SessionEntity) {
            activeUser.value = session.activeUserId
        }

        override suspend fun clearSession(timestamp: Long) {
            activeUser.value = null
        }
    }

    private class FakeNutritionGoalDao : NutritionGoalDao {
        private val goals = linkedMapOf<String, NutritionGoalEntity>()
        private val state = MutableStateFlow<Map<String, NutritionGoalEntity>>(emptyMap())

        override fun observeGoal(userId: String): Flow<NutritionGoalEntity?> = state.map { it[userId] }

        override suspend fun getGoal(userId: String): NutritionGoalEntity? = goals[userId]

        override fun observeLanguageCode(userId: String): Flow<String?> = state.map { it[userId]?.languageCode }

        override suspend fun saveGoal(goal: NutritionGoalEntity) {
            goals[goal.userId] = goal
            state.value = goals.toMap()
        }
    }

    private class FakeMealEntryDao : MealEntryDao {
        private var nextId = 1L
        private val items = mutableListOf<MealEntryEntity>()
        private val state = MutableStateFlow<List<MealEntryEntity>>(emptyList())

        override fun observeEntriesByDate(userId: String, date: String): Flow<List<MealEntryEntity>> =
            state.map { list -> list.filter { it.userId == userId && it.date == date } }

        override fun observeEntriesBetween(userId: String, startDate: String, endDate: String): Flow<List<MealEntryEntity>> =
            state.map { list -> list.filter { it.userId == userId && it.date in startDate..endDate } }

        override fun observeAllEntries(userId: String): Flow<List<MealEntryEntity>> =
            state.map { list -> list.filter { it.userId == userId } }

        override suspend fun getMealEntryById(userId: String, id: Long): MealEntryEntity? =
            items.firstOrNull { it.userId == userId && it.id == id }

        override suspend fun insertMealEntry(entry: MealEntryEntity): Long {
            val assigned = if (entry.id == 0L) entry.copy(id = nextId++) else entry
            items.removeAll { it.id == assigned.id }
            items.add(assigned)
            state.value = items.toList()
            return assigned.id
        }

        override suspend fun deleteMealEntry(userId: String, id: Long) {
            items.removeAll { it.userId == userId && it.id == id }
            state.value = items.toList()
        }

        override suspend fun clearAllMealEntries(userId: String) {
            items.removeAll { it.userId == userId }
            state.value = items.toList()
        }
    }

    private class FakeHydrationDao : HydrationDao {
        private val records = linkedMapOf<Pair<String, String>, HydrationEntity>()
        private val state = MutableStateFlow<Map<Pair<String, String>, HydrationEntity>>(emptyMap())

        override fun observeWaterMl(userId: String, date: String): Flow<Int?> =
            state.map { it[userId to date]?.waterMl }

        override suspend fun getHydration(userId: String, date: String): HydrationEntity? =
            records[userId to date]

        override suspend fun upsertHydration(entity: HydrationEntity) {
            records[entity.userId to entity.date] = entity
            state.value = records.toMap()
        }
    }

    private class FakeProductDao : ProductDao {
        private val products = linkedMapOf<Pair<String, String>, ProductEntity>()
        private val state = MutableStateFlow<List<ProductEntity>>(emptyList())

        override suspend fun getProductByBarcode(userId: String, barcode: String): ProductEntity? =
            products[userId to barcode]

        override suspend fun insertProduct(product: ProductEntity) {
            products[product.userId to product.barcode] = product
            state.value = products.values.toList()
        }

        override suspend fun insertProductsIfAbsent(products: List<ProductEntity>) {
            products.forEach { product ->
                if (!this.products.containsKey(product.userId to product.barcode)) {
                    this.products[product.userId to product.barcode] = product
                }
            }
            state.value = this.products.values.toList()
        }

        override suspend fun markProductAsScanned(userId: String, barcode: String, scannedAt: Long) {
            val existing = products[userId to barcode] ?: return
            products[userId to barcode] = existing.copy(isScanned = true, scannedAt = scannedAt)
            state.value = products.values.toList()
        }

        override fun observeScanHistory(userId: String): Flow<List<ProductEntity>> =
            state.map { list -> list.filter { it.userId == userId && it.isScanned } }

        override suspend fun searchLocalProducts(userId: String, query: String): List<ProductEntity> =
            products.values.filter {
                it.userId == userId &&
                    (it.name.contains(query, ignoreCase = true) || it.brands.contains(query, ignoreCase = true))
            }

        override suspend fun deleteProduct(userId: String, barcode: String) {
            products.remove(userId to barcode)
            state.value = products.values.toList()
        }

        override suspend fun clearAllProducts(userId: String) {
            products.keys.removeAll { it.first == userId }
            state.value = products.values.toList()
        }
    }

    @Test
    fun `register stores salted sha256 password hash and creates initial profile`() = runTest {
        val userDao = FakeUserDao()
        val sessionDao = FakeSessionDao()
        val goalDao = FakeNutritionGoalDao()
        val authRepo = AuthRepositoryImpl(userDao, sessionDao, goalDao)

        val user = authRepo.register(
            fullName = "Sara Bennani",
            username = "sara_fit",
            email = "sara@nutriscan.app",
            password = "MyPassword123"
        )

        val savedEntity = userDao.getUserById(user.userId)
        assertNotNull(savedEntity)
        assertNotEquals("MyPassword123", savedEntity!!.passwordHash)
        assertFalse(savedEntity.passwordHash.contains("MyPassword123"))
        assertTrue(AuthRepositoryImpl.verifyPassword("MyPassword123", savedEntity.passwordHash))
        assertFalse(AuthRepositoryImpl.verifyPassword("WrongPass", savedEntity.passwordHash))
        assertEquals(user.userId, sessionDao.getActiveUserId())
        assertEquals("Sara Bennani", goalDao.getGoal(user.userId)?.userName)
    }

    @Test
    fun `register rejects duplicate username or email case insensitively`() = runTest {
        val authRepo = AuthRepositoryImpl(FakeUserDao(), FakeSessionDao(), FakeNutritionGoalDao())
        authRepo.register("Youssef", "youssef99", "youssef@mail.com", "secret12")

        val usernameError = runCatching {
            authRepo.register("Autre", "YOUSSEF99", "autre@mail.com", "secret12")
        }.exceptionOrNull() as? AuthException
        assertEquals(AuthErrorCode.ACCOUNT_ALREADY_EXISTS, usernameError?.errorCode)

        val emailError = runCatching {
            authRepo.register("Autre", "autre_user", "YOUSSEF@mail.com", "secret12")
        }.exceptionOrNull() as? AuthException
        assertEquals(AuthErrorCode.ACCOUNT_ALREADY_EXISTS, emailError?.errorCode)
    }

    @Test
    fun `logout and relogin preserve user profile and isolate data between two users`() = runTest {
        val userDao = FakeUserDao()
        val sessionDao = FakeSessionDao()
        val goalDao = FakeNutritionGoalDao()
        val mealDao = FakeMealEntryDao()
        val hydrationDao = FakeHydrationDao()
        val productDao = FakeProductDao()
        val memoryCache = ProductMemoryCache()

        val authRepo = AuthRepositoryImpl(userDao, sessionDao, goalDao)
        val goalRepo = GoalRepositoryImpl(goalDao, sessionDao)
        val mealRepo = MealRepositoryImpl(mealDao, sessionDao)
        val hydrationRepo = HydrationRepositoryImpl(hydrationDao, sessionDao)
        val productRepo = ProductRepositoryImpl(mockk<OpenFoodFactsApi>(relaxed = true), productDao, memoryCache, sessionDao)

        // Compte A : personnalise objectifs, repas, hydratation et cache produit
        val userA = authRepo.register("Alice", "alice", "alice@mail.com", "passA123")
        goalRepo.saveGoal(
            NutritionGoalData(
                userName = "Alice Fit",
                dailyCalories = 2450,
                weightKg = 62.0,
                languageCode = "en",
                darkModeEnabled = true
            )
        )
        mealRepo.addEntry(
            MealEntryData(
                foodName = "Porridge avoine",
                mealType = "BREAKFAST",
                grams = 150.0,
                calories = 320.0,
                proteins = 12.0,
                carbs = 50.0,
                fat = 6.0,
                date = "2026-11-29"
            )
        )
        hydrationRepo.addWaterMl("2026-11-29", 750)
        productDao.insertProduct(
            ProductEntity(
                userId = userA.userId,
                barcode = "123456",
                name = "Produit Alice",
                brands = "Bio",
                imageUrl = null,
                thumbnailSmallUrl = null,
                quantity = "200g",
                servingSize = "50g",
                nutriScoreGrade = "a",
                novaGroup = 1,
                ingredientsText = "",
                allergens = emptyList(),
                categories = emptyList(),
                calories = 120.0,
                proteins = 10.0,
                carbs = 15.0,
                sugars = 2.0,
                fat = 2.0,
                saturatedFat = 0.5,
                fiber = 5.0,
                salt = 0.1
            )
        )
        assertEquals("Produit Alice", productRepo.getCachedProduct("123456")?.name)

        // Déconnexion puis création du Compte B
        authRepo.logout()
        assertNull(authRepo.getCurrentUser())

        val userB = authRepo.register("Karim", "karim", "karim@mail.com", "passB123")
        assertNotEquals(userA.userId, userB.userId)
        assertEquals(2000, goalRepo.getGoal()?.dailyCalories)
        assertEquals(0, mealRepo.observeEntriesByDate("2026-11-29").first().size)
        assertEquals(0, hydrationRepo.observeWaterMl("2026-11-29").first())
        assertNull(productRepo.getCachedProduct("123456"))

        // Reconnexion sur Compte A : toutes ses données doivent être intactes !
        authRepo.logout()
        val loggedBackA = authRepo.login("alice@mail.com", "passA123")
        assertEquals(userA.userId, loggedBackA.userId)
        val restoredGoal = goalRepo.getGoal()
        assertEquals("Alice Fit", restoredGoal?.userName)
        assertEquals(2450, restoredGoal?.dailyCalories)
        assertEquals("en", restoredGoal?.languageCode)
        assertTrue(restoredGoal?.darkModeEnabled == true)
        assertEquals(1, mealRepo.observeEntriesByDate("2026-11-29").first().size)
        assertEquals(750, hydrationRepo.observeWaterMl("2026-11-29").first())
        assertEquals("Produit Alice", productRepo.getCachedProduct("123456")?.name)
    }
}
