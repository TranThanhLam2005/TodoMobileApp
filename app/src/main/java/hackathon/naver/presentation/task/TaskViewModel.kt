package hackathon.naver.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import hackathon.naver.domain.model.Session
import hackathon.naver.domain.model.Task
import hackathon.naver.domain.usecase.GetSessionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val getSessionsUseCase: GetSessionsUseCase
) : ViewModel(){
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    private val _sessions = MutableStateFlow<List<Session>>(emptyList())
    val sessions: StateFlow<List<Session>> = _sessions
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadSessions() {
        viewModelScope.launch {
            _isLoading.value = true
            val sessions = currentUserId?.let { getSessionsUseCase(it) }
            if (sessions != null) {
                _sessions.value = sessions
            }
            _isLoading.value = false
        }
    }
    init{
        loadSessions()
    }
}