package hackathon.naver.domain.usecase

import hackathon.naver.domain.model.Task
import hackathon.naver.domain.repository.UserRepository
import javax.inject.Inject

class DeleteDailyTaskUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String, today: String, task: Task) {
        userRepository.deleteDailyTask(userId, today, task)
    }

}