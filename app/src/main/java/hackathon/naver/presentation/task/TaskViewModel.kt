package hackathon.naver.presentation.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import hackathon.naver.domain.model.Session
import hackathon.naver.domain.model.Task
import hackathon.naver.domain.usecase.AddDailyTaskUseCase
import hackathon.naver.domain.usecase.AddPermanentTaskUseCase
import hackathon.naver.domain.usecase.DeleteDailyTaskUseCase
import hackathon.naver.domain.usecase.DeletePermanentTaskUseCase
import hackathon.naver.domain.usecase.GetDailyTasksUseCase
import hackathon.naver.domain.usecase.GetSessionsUseCase
import hackathon.naver.domain.usecase.MarkDailyTaskCompletedUseCase
import hackathon.naver.domain.usecase.MarkTaskCompletedUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val getSessionsUseCase: GetSessionsUseCase,
    private val getDailyTasksUseCase: GetDailyTasksUseCase,
    private val addDailyTaskUseCase: AddDailyTaskUseCase,
    private val addPermanentTaskUseCase: AddPermanentTaskUseCase,
    private val markTaskCompletedUseCase: MarkTaskCompletedUseCase,
    private val markDailyTaskCompletedUseCase: MarkDailyTaskCompletedUseCase,
    private val deleteDailyTaskUseCase: DeleteDailyTaskUseCase,
    private val deletePermanentTaskUseCase: DeletePermanentTaskUseCase
) : ViewModel(){
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    private val _sessions = MutableStateFlow<List<Session>>(emptyList())
    val sessions: StateFlow<List<Session>> = _sessions
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _dailyTasks = MutableStateFlow<List<Task>>(emptyList())
    val dailyTasks: StateFlow<List<Task>> = _dailyTasks

    fun loadDataForDate(date: String) {
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                val sessionsDeferred = async { getSessionsUseCase(userId, date) }
                val dailyTasksDeferred = async { getDailyTasksUseCase(userId, date) }

                val sessions = sessionsDeferred.await()
                val tasks = dailyTasksDeferred.await()

                _sessions.value = sessions
                _dailyTasks.value = tasks
            }
            _isLoading.value = false
        }
    }
    fun addDailyTask(today: String, task: Task){
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                addDailyTaskUseCase(userId, today, task )
                loadDataForDate(today)
                _isLoading.value = false
            }
        }
    }
    fun addPermanentTask(today: String, sessionId: String, task: Task){
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                addPermanentTaskUseCase(userId, sessionId, task)
                loadDataForDate(today)
                _isLoading.value = false
            }
        }
    }
    fun markTaskCompleted(sessionId: String, today: String, task: Task) {
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                markTaskCompletedUseCase(userId, sessionId, today,task)
                loadDataForDate(today)
                _isLoading.value = false
            }
        }
    }
    fun updateTaskLocally(sessionId: String, updatedTask: Task) {
        _sessions.value = _sessions.value.map { session ->
            if (session.id == sessionId) {
                session.copy(
                    tasks = session.tasks.map {
                        if (it.task == updatedTask.task) updatedTask else it
                    }
                )
            } else session
        }
    }
    fun updateDailyTaskLocally(updatedTask: Task) {
        _dailyTasks.value = _dailyTasks.value.map {
            if (it.task == updatedTask.task) updatedTask else it
        }
    }

    fun markDailyTaskCompleted(today: String, task: Task ) {
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                markDailyTaskCompletedUseCase(userId, today, task)
                loadDataForDate(today)
                _isLoading.value = false
            }
        }
    }
    fun deleteDailyTaskLocally(task: Task) {
        _dailyTasks.value = _dailyTasks.value.filter { it != task }
    }
    fun deleteDailyTask(today: String, task: Task) {
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                deleteDailyTaskUseCase(userId, today, task)
                loadDataForDate(today)
                _isLoading.value = false
            }
        }
    }
    fun deletePermanentTaskLocally(task: Task) {
        _sessions.value = _sessions.value.map { session ->
            session.copy(
                tasks = session.tasks.filter { it != task }
            )
        }
    }

    fun deletePermanentTask(today: String, sessionId: String, task: Task) {
        viewModelScope.launch {
            _isLoading.value = true
            currentUserId?.let { userId ->
                deletePermanentTaskUseCase(userId, sessionId, task)
                loadDataForDate(today)
                _isLoading.value = false
            }
        }
    }

}