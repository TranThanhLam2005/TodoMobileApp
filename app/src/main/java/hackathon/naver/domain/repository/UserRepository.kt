package hackathon.naver.domain.repository

import hackathon.naver.domain.model.Session
import hackathon.naver.domain.model.Task
import hackathon.naver.domain.model.User
import hackathon.naver.domain.model.UserMode

interface UserRepository {
    suspend fun getUserInformation(userId: String) : User
    suspend fun updateMode(userId: String, mode: UserMode)
    suspend fun cloneSessionsFromMode(userId: String, mode: UserMode)
    suspend fun getSessions(userId: String, today: String) : List<Session>
    suspend fun getDailyTasks(userId: String, today: String) : List<Task>
    suspend fun addDailyTasks(userId: String, today: String, task: Task)
    suspend fun addPermanentTask(userId:String, sessionId: String, task: Task)
    suspend fun markTaskCompleted(userId: String, sessionId: String, today: String, task: Task)
    suspend fun markDailyTaskCompleted(userId: String, today: String, task: Task)
    suspend fun deleteDailyTask(userId: String, today: String, task: Task)
    suspend fun deletePermanentTask(userId: String, sessionId: String, task: Task)
}