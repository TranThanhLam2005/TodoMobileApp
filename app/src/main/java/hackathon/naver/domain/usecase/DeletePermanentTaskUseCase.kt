package hackathon.naver.domain.usecase

import hackathon.naver.domain.model.Task
import hackathon.naver.domain.repository.UserRepository
import javax.inject.Inject

class DeletePermanentTaskUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String, sessionId: String, task: Task) {
        userRepository.deletePermanentTask(userId, sessionId, task)
    }

}