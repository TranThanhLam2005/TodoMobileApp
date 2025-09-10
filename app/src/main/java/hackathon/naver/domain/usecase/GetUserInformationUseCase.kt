package hackathon.naver.domain.usecase

import hackathon.naver.domain.model.User
import hackathon.naver.domain.repository.UserRepository
import javax.inject.Inject

class GetUserInformationUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String): User {
        return userRepository.getUserInformation(userId)
    }
}