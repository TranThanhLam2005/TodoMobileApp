package hackathon.naver.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import hackathon.naver.domain.model.User
import hackathon.naver.domain.model.UserMode
import hackathon.naver.domain.usecase.GetUserInformationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val getUserModeUseCase: GetUserInformationUseCase
) : ViewModel(){
    private val currentUserId = auth.currentUser?.uid

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    fun loadUser(){
        viewModelScope.launch {
            _isLoading.value = true
            if (currentUserId != null) {
                val user = getUserModeUseCase(currentUserId)
                _user.value = user
            }
            _isLoading.value = false
        }
    }

    init {
        loadUser()
    }

}