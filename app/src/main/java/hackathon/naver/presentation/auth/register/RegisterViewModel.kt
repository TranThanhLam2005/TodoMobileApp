package hackathon.naver.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import hackathon.naver.domain.model.User
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel(){
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _errorEvents = MutableSharedFlow<String>()
    val errorEvents = _errorEvents.asSharedFlow()

    private val _successEvents = MutableSharedFlow<Unit>()
    val successEvents = _successEvents.asSharedFlow()

    fun register(email: String, password: String, fullName: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                // 1️⃣ Create Firebase Auth user
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("User ID is null")

                // 2️⃣ Create User object with default mode as null
                val newUser = User(
                    id = uid,
                    fullName = fullName,
                    email = email,
                    mode = null // No mode selected yet
                )

                // 3️⃣ Store in Firestore
                firestore.collection("users")
                    .document(uid)
                    .set(newUser)
                    .await()

                _isLoading.value = false
                _successEvents.emit(Unit) // ✅ emit success
            } catch (e: Exception) {
                _errorEvents.emit(e.message ?: "Unknown error")
                _isLoading.value = false
            }
        }
    }
}

