package hackathon.naver.domain.repository

import hackathon.naver.domain.model.User
import hackathon.naver.domain.model.UserMode

interface UserRepository {
    suspend fun getUserInformation(userId: String) : User
    suspend fun updateMode(userId: String, mode: UserMode)
}