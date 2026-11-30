package com.example.nutriscan.domain.use_cases

import com.example.nutriscan.common.Resource
import com.example.nutriscan.data.repositories.AuthRepository
import com.example.nutriscan.data.repositories.models.toUser
import com.example.nutriscan.domain.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

/**
 * Use case observant la session utilisateur active depuis Room.
 */
class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /** Observe en temps réel l'utilisateur connecté dans Room. */
    operator fun invoke(): Flow<Resource<User?>> =
        authRepository.observeCurrentUser()
            .map<_, Resource<User?>> { userData ->
                Resource.Success(userData?.toUser())
            }
            .onStart {
                emit(Resource.Loading())
            }
            .catch { e ->
                emit(Resource.Error(e.localizedMessage ?: "Session error"))
            }
}
