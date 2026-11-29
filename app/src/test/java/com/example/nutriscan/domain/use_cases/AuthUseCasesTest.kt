package com.example.nutriscan.domain.use_cases

import app.cash.turbine.test
import com.example.nutriscan.common.AuthErrorCode
import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.AuthRepository
import com.example.nutriscan.data.repositories.models.UserData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUseCasesTest {

    private val authRepository = mockk<AuthRepository>()

    @Test
    fun `RegisterUserUseCase emits PASSWORD_MISMATCH when confirmation differs`() = runTest {
        val useCase = RegisterUserUseCase(authRepository)

        useCase("Amine", "amine", "amine@mail.com", "pass1234", "other123").test {
            assertTrue(awaitItem() is Resource.Loading)
            val error = awaitItem()
            assertTrue(error is Resource.Error)
            assertEquals(AuthErrorCode.PASSWORD_MISMATCH.name, error.message)
            awaitComplete()
        }

        coVerify(exactly = 0) { authRepository.register(any(), any(), any(), any()) }
    }

    @Test
    fun `LoginUserUseCase emits Loading then Success on valid login`() = runTest {
        val userData = UserData("u-1", "Amine", "amine", "amine@mail.com", 1000L)
        coEvery { authRepository.login("amine", "pass1234") } returns userData
        val useCase = LoginUserUseCase(authRepository)

        useCase("amine", "pass1234").test {
            assertTrue(awaitItem() is Resource.Loading)
            val success = awaitItem()
            assertTrue(success is Resource.Success)
            assertEquals("u-1", success.data?.userId)
            assertEquals("Amine", success.data?.fullName)
            awaitComplete()
        }
    }

    @Test
    fun `GetCurrentUserUseCase maps observed session cleanly`() = runTest {
        val userData = UserData("u-2", "Nadia", "nadia", "", 2000L)
        every { authRepository.observeCurrentUser() } returns flowOf(userData, null)
        val useCase = GetCurrentUserUseCase(authRepository)

        useCase().test {
            assertTrue(awaitItem() is Resource.Loading)
            val first = awaitItem()
            assertTrue(first is Resource.Success)
            assertEquals("Nadia", first.data?.fullName)
            val second = awaitItem()
            assertTrue(second is Resource.Success)
            assertEquals(null, second.data)
            awaitComplete()
        }
    }
}
