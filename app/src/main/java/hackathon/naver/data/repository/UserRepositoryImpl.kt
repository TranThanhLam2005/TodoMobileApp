package hackathon.naver.data.repository

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import hackathon.naver.domain.model.Session
import hackathon.naver.domain.model.Task
import hackathon.naver.domain.model.User
import hackathon.naver.domain.model.UserMode
import hackathon.naver.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
): UserRepository {

    companion object {
        private const val USERS_COLLECTION = "users"
        private const val tag = "UserRepository"
    }

    override suspend fun getUserInformation(userId: String): User {
        return try {
            val userDocument = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .get()
                .await()

            val user = userDocument.toObject(User::class.java)
            user?.copy(id = userDocument.id) // add document id
                ?: throw Exception("User not found")
        } catch (e: Exception) {
            Log.e(tag, "Error getting user information", e)
            throw e
        }
    }

    override suspend fun updateMode(userId: String, mode: UserMode) {
        try {
            firestore.collection(USERS_COLLECTION)
                .document(userId)
                .update("mode", mode.name)
                .await()
        } catch (e: Exception) {
            Log.e(tag, "Error updating user mode", e)
            throw e
        }
    }

    override suspend fun cloneSessionsFromMode(userId: String, mode: UserMode) {
        try {
            // 1️⃣ Find mode document by field value
            val modeQuery = firestore.collection("modes")
                .whereEqualTo("mode", mode.name) // Example: "NIGHT_OWL"
                .get()
                .await()

            if (modeQuery.isEmpty) {
                Log.e("Firestore", "❌ No mode found for ${mode.name}")
                return
            }

            val modeDoc = modeQuery.documents.first()

            // 2️⃣ Reference sessions of that mode
            val modeSessionsRef = modeDoc.reference.collection("sessions")
            val userSessionsRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("sessions")

            // 3️⃣ Get all sessions
            val sessions = modeSessionsRef.get().await()

            for (session in sessions) {
                // Copy all session fields
                val sessionData = session.data

                // Create same session under user
                val newSessionRef = userSessionsRef.document(session.id)
                newSessionRef.set(sessionData).await()

                // 4️⃣ Copy tasks under this session
                val tasks = session.reference.collection("tasks").get().await()
                for (task in tasks) {
                    newSessionRef.collection("tasks")
                        .document(task.id)
                        .set(task.data)
                        .await()
                }
            }

            Log.d("Firestore", "✅ Sessions cloned successfully for ${mode.name}")
        } catch (e: Exception) {
            Log.e("Firestore", "❌ Error cloning sessions", e)
            throw e
        }
    }

    override suspend fun getSessions(userId: String, today: String): List<Session> {
        return try {
            val userSessionsRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("sessions")

            val sessionsSnapshot = userSessionsRef.get().await()

            sessionsSnapshot.documents.map { sessionDoc ->
                val sessionId = sessionDoc.id
                val sessionName = sessionDoc.getString("session") ?: ""
                val sessionDescription = sessionDoc.getString("description") ?: ""

                // fetch tasks inside this session
                val tasksSnapshot = sessionDoc.reference.collection("tasks").get().await()
                val tasks = tasksSnapshot.documents.map { taskDoc ->
                    val taskId = taskDoc.id
                    val taskName = taskDoc.getString("task") ?: ""

                    // check completion for this task on the given date
                    val completionDoc = taskDoc.reference
                        .collection("completions")
                        .document(today)
                        .get()
                        .await()

                    val isDone = completionDoc.exists() && completionDoc.getBoolean("isDone") == true

                    Task(
                        id = taskId,
                        task = taskName,
                        isDone = isDone
                    )
                }

                Session(
                    id = sessionId,
                    session = sessionName,
                    description = sessionDescription,
                    tasks = tasks
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList() // return empty if error
        }
    }

    override suspend fun getDailyTasks(userId: String, today: String): List<Task> {
        return try {
            val tasksRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("dailyTasks")
                .document(today)
                .collection("tasks")

            val snapshot = tasksRef.get().await()
            snapshot.documents.mapNotNull {
                it.toObject(Task::class.java)?.copy(id = it.id)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun addDailyTasks(userId: String, today: String, task: Task) {
        try {
            val tasksRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("dailyTasks")
                .document(today)
                .collection("tasks")

            val taskData = mapOf(
                "task" to task.task,
                "isDone" to task.isDone
            )
            tasksRef.add(taskData).await()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun addPermanentTask(userId: String, sessionId: String, task: Task) {
        try {
            val tasksRef = firestore.collection(USERS_COLLECTION)
                .document(userId)
                .collection("sessions")
                .document(sessionId)
                .collection("tasks")

            val taskData = mapOf(
                "task" to task.task
            )

            tasksRef.add(taskData).await()

        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
    override suspend fun markTaskCompleted(userId: String, sessionId: String, today: String, task: Task) {
        try {
            val completionRef = task.id?.let {
                firestore.collection(USERS_COLLECTION)
                    .document(userId)
                    .collection("sessions")
                    .document(sessionId)   // assuming Task has sessionId
                    .collection("tasks")
                    .document(it)          // task must have Firestore docId
                    .collection("completions")
                    .document(today)
            }            // use date as docId

            // Store completion status (you can expand with more fields later if needed)
            val completionData = mapOf(
                "isDone" to true,
            )
            Log.d("Firestore", "✅ Completion data: $completionData")

            if (completionRef != null) {
                completionRef.set(completionData).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    override suspend fun markDailyTaskCompleted(userId: String, today: String, task: Task) {
        try {
            val taskRef = task.id?.let {
                firestore.collection(USERS_COLLECTION)
                    .document(userId)
                    .collection("dailyTasks")
                    .document(today)
                    .collection("tasks")
                    .document(it)
            } // make sure Task has a unique id

            taskRef?.update("isDone", task.isDone)?.await()
        } catch (e: Exception) {
            // handle error (maybe rollback UI or show message)
            e.printStackTrace()
        }
    }

    override suspend fun deleteDailyTask(userId: String, today: String, task: Task) {
        try {
            task.id?.let { taskId ->
                firestore.collection(USERS_COLLECTION)
                    .document(userId)
                    .collection("dailyTasks")
                    .document(today)
                    .collection("tasks")
                    .document(taskId)
                    .delete()
                    .await()   // ✅ actually perform the delete
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun deletePermanentTask(userId: String, sessionId: String, task: Task) {
        try {
            task.id?.let { taskId ->
                firestore.collection(USERS_COLLECTION)
                    .document(userId)
                    .collection("sessions")
                    .document(sessionId)
                    .collection("tasks")
                    .document(taskId)
                    .delete()
                    .await()   // ✅ wait for Firestore delete to complete
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}