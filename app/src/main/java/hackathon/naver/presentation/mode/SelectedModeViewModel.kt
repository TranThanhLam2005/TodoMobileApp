package hackathon.naver.presentation.mode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hackathon.naver.domain.model.UserMode
import hackathon.naver.domain.usecase.UpdateUserModeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectedModeViewModel @Inject constructor(
    private val updateUserModeUseCase: UpdateUserModeUseCase
) : ViewModel(){
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    fun updateUserMode(userId: String, mode: UserMode) {
        viewModelScope.launch {
            _isLoading.value = true
            // Call the use case to update the user's mode
            updateUserModeUseCase(userId, mode)
            _isLoading.value = false
        }
    }

}