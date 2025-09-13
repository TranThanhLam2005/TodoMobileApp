package hackathon.naver.domain.usecase

import hackathon.naver.domain.repository.UserRepository
import javax.inject.Inject

class GetSessionsUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String, today: String) = userRepository.getSessions(userId, today)
}