package com.fitai.fitai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitai.fitai.data.local.FitAIDatabase
import com.fitai.fitai.data.model.Workout
import com.fitai.fitai.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WorkoutRepository by lazy {
        val dao = FitAIDatabase.getDatabase(application).workoutDao()
        WorkoutRepository(dao)
    }

    private val _uiState = MutableStateFlow<WorkoutUiState>(WorkoutUiState.Loading)
    val uiState: StateFlow<WorkoutUiState> = _uiState

    fun loadWorkouts(userId: String) {
        viewModelScope.launch {
            repository.getWorkouts(userId)
                .catch { _uiState.value = WorkoutUiState.Error(it.message ?: "Error") }
                .collect { workouts -> _uiState.value = WorkoutUiState.Success(workouts) }
        }
    }

    fun addWorkout(userId: String, title: String, type: String,
                   durationMinutes: Int, calories: Int, notes: String) {
        viewModelScope.launch {
            val workout = Workout(
                id = UUID.randomUUID().toString(),
                userId = userId, title = title, type = type,
                durationMinutes = durationMinutes, calories = calories, notes = notes
            )
            repository.addWorkout(workout)
        }
    }

    fun updateWorkout(workout: Workout) {
        viewModelScope.launch { repository.updateWorkout(workout) }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch { repository.deleteWorkout(workout) }
    }
}

sealed class WorkoutUiState {
    object Loading : WorkoutUiState()
    data class Success(val workouts: List<Workout>) : WorkoutUiState()
    data class Error(val message: String) : WorkoutUiState()
}
