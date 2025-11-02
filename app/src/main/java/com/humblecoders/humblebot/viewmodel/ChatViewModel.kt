package com.humblecoders.humblebot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.humblecoders.humblebot.model.ChatMessage
import com.humblecoders.humblebot.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val repository = ChatRepository()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // Add user message
        val userMessage = ChatMessage(text = text, isFromUser = true)
        _messages.value = _messages.value + userMessage

        // Send to API
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.sendMessage(text)
            _isLoading.value = false

            result.onSuccess { response ->
                val botMessage = ChatMessage(text = response, isFromUser = false)
                _messages.value = _messages.value + botMessage
            }.onFailure { error ->
                val errorMessage = ChatMessage(
                    text = "Error: ${error.message ?: "Something went wrong"}",
                    isFromUser = false
                )
                _messages.value = _messages.value + errorMessage
            }
        }
    }
}

