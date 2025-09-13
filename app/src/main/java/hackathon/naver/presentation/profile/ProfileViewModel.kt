package hackathon.naver.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import hackathon.naver.domain.model.User
import hackathon.naver.domain.repository.UserRepository
import hackathon.naver.domain.usecase.GetUserInformationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserInformationUseCase: GetUserInformationUseCase
) : ViewModel() {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val _user = MutableStateFlow<User?>(null)
    val user: MutableStateFlow<User?> = _user
    private val _isLoading = MutableStateFlow(false)
    val isLoading: MutableStateFlow<Boolean> = _isLoading
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    fun loadUser() {
        viewModelScope.launch {
            _isLoading.value = true
            _user.value = currentUserId?.let { getUserInformationUseCase(it) }
            _isLoading.value = false
        }
    }
    fun logout(){
        viewModelScope.launch {
            _isLoading.value = true
            firebaseAuth.signOut()
            _isLoading.value = false
        }
    }
    init {
        loadUser()
    }
}