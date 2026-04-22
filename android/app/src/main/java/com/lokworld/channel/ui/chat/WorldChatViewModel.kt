package com.lokworld.channel.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.ChatMessage
import com.lokworld.channel.data.remote.TokenManager
import com.lokworld.channel.data.repository.ChatRepository
import kotlinx.coroutines.launch

class WorldChatViewModel : ViewModel() {
    private val repository = ChatRepository()

    private val _messages = MutableLiveData<List<ChatMessage>>()
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val allMessages = mutableListOf<ChatMessage>()

    fun loadMessages() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            repository.getWorldMessages()
                .onSuccess { messageList ->
                    allMessages.clear()
                    allMessages.addAll(messageList)
                    _messages.value = allMessages.toList()
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }

    fun sendMessage(content: String) {
        viewModelScope.launch {
            repository.sendWorldMessage(content)
                .onSuccess { message ->
                    allMessages.add(message)
                    _messages.value = allMessages.toList()
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
        }
    }

    fun getCurrentUserId(): Long = TokenManager.getUserId()
}
