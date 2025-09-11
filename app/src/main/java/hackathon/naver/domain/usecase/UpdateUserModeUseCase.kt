package hackathon.naver.domain.usecase

import hackathon.naver.domain.model.UserMode
import hackathon.naver.domain.repository.UserRepository
import javax.inject.Inject

class UpdateUserModeUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String, mode: UserMode) {
        userRepository.updateMode(userId, mode)
        userRepository.cloneSessionsFromMode(userId, mode)
    }
}