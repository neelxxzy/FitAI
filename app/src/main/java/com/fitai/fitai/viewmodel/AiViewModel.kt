package com.fitai.fitai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fitai.fitai.data.repository.GeminiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GeminiRepository()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun sendMessage(userMessage: String, workoutContext: String = "") {
        addMessage(ChatMessage(text = userMessage, isFromUser = true))
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.askCoach(userMessage, workoutContext)
            _isLoading.value = false
            if (result.isSuccess) {
                addMessage(ChatMessage(text = result.getOrThrow(), isFromUser = false))
            } else {
                // Show the REAL error message so we can diagnose it
                val errorMsg = result.exceptionOrNull()?.message ?: "Unknown error"
                addMessage(ChatMessage(
                    text = "Error: $errorMsg",
                    isFromUser = false
                ))
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        _messages.value = _messages.value + message
    }

    fun clearChat() { _messages.value = emptyList() }
}

data class ChatMessage(
    val text: String,
    val isFromUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)