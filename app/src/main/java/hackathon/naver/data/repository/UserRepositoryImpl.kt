package hackathon.naver.data.repository

import android.util.Log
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

    override suspend fun getSessions(userId: String): List<Session> {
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
                    Task(
                        id = taskDoc.id,
                        task = taskDoc.getString("task") ?: ""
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
}