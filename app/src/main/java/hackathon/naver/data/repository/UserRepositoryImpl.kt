package hackathon.naver.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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
}