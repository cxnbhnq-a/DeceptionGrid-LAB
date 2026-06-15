package com.example.taskmate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmate.model.Priority
import com.example.taskmate.model.Task
import com.example.taskmate.model.TaskStatus
import com.example.taskmate.repository.TaskRepository
import com.example.taskmate.util.ErrorMessages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val statusFilter: String = TaskStatus.FILTER_ALL,
    val selectedTask: Task? = null,
    val isDetailLoading: Boolean = false,
    /** Becomes true after a successful add/update/delete so the UI can navigate back. */
    val operationSuccess: Boolean = false
) {
    /** Tasks after applying the search query and the status filter. */
    val filteredTasks: List<Task>
        get() = tasks.filter { task ->
            val matchesQuery = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.subject.contains(searchQuery, ignoreCase = true)
            val matchesStatus = statusFilter == TaskStatus.FILTER_ALL ||
                task.status == statusFilter
            matchesQuery && matchesStatus
        }
}

class TaskViewModel(
    private val taskRepository: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    private var currentUserId: String? = null

    fun loadTasks(userId: String) {
        currentUserId = userId
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            taskRepository.getTasks(userId).fold(
                onSuccess = { list ->
                    _uiState.update { it.copy(isLoading = false, tasks = list) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = ErrorMessages.forData(error))
                    }
                }
            )
        }
    }

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetailLoading = true, errorMessage = null, selectedTask = null) }
            taskRepository.getTask(taskId).fold(
                onSuccess = { task ->
                    _uiState.update { it.copy(isDetailLoading = false, selectedTask = task) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isDetailLoading = false, errorMessage = ErrorMessages.forData(error))
                    }
                }
            )
        }
    }

    fun addTask(
        userId: String,
        title: String,
        subject: String,
        description: String,
        deadline: String,
        priority: String,
        status: String
    ) {
        val validationError = validate(title, subject, deadline, priority, status)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val task = Task(
            userId = userId,
            title = title.trim(),
            subject = subject.trim(),
            description = description.trim(),
            deadline = deadline.trim(),
            priority = priority,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            taskRepository.addTask(task).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, operationSuccess = true) }
                    refreshTasks()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = ErrorMessages.forData(error))
                    }
                }
            )
        }
    }

    fun updateTask(
        taskId: String,
        userId: String,
        title: String,
        subject: String,
        description: String,
        deadline: String,
        priority: String,
        status: String
    ) {
        val validationError = validate(title, subject, deadline, priority, status)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val task = Task(
            taskId = taskId,
            userId = userId,
            title = title.trim(),
            subject = subject.trim(),
            description = description.trim(),
            deadline = deadline.trim(),
            priority = priority,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            taskRepository.updateTask(task).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, operationSuccess = true, selectedTask = task) }
                    refreshTasks()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = ErrorMessages.forData(error))
                    }
                }
            )
        }
    }

    fun changeStatus(taskId: String, newStatus: String) {
        if (!TaskStatus.isValid(newStatus)) {
            _uiState.update { it.copy(errorMessage = "Status tidak valid.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            taskRepository.updateStatus(taskId, newStatus).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            selectedTask = state.selectedTask?.copy(status = newStatus)
                        )
                    }
                    refreshTasks()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = ErrorMessages.forData(error))
                    }
                }
            )
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            taskRepository.deleteTask(taskId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, operationSuccess = true) }
                    refreshTasks()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = ErrorMessages.forData(error))
                    }
                }
            )
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setStatusFilter(status: String) {
        _uiState.update { it.copy(statusFilter = status) }
    }

    fun consumeOperationSuccess() {
        _uiState.update { it.copy(operationSuccess = false) }
    }

    fun clearSelectedTask() {
        _uiState.update { it.copy(selectedTask = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun refreshTasks() {
        currentUserId?.let { loadTasks(it) }
    }

    private fun validate(
        title: String,
        subject: String,
        deadline: String,
        priority: String,
        status: String
    ): String? = when {
        title.isBlank() -> "Judul tugas tidak boleh kosong."
        subject.isBlank() -> "Mata kuliah tidak boleh kosong."
        deadline.isBlank() -> "Deadline tidak boleh kosong."
        !Priority.isValid(priority) -> "Prioritas wajib dipilih."
        !TaskStatus.isValid(status) -> "Status wajib dipilih."
        else -> null
    }
}
