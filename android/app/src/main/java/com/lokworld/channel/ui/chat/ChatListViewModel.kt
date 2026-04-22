package com.lokworld.channel.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.ChatSession
import com.lokworld.channel.data.repository.ChatRepository
import kotlinx.coroutines.launch

class ChatListViewModel : ViewModel() {
    private val repository = ChatRepository()

    private val _sessions = MutableLiveData<List<ChatSession>>()
    val sessions: LiveData<List<ChatSession>> = _sessions

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadSessions() {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getChatSessions()
                .onSuccess { sessionList ->
                    _sessions.value = sessionList
                }
                .onFailure {
                    // Handle error
                }

            _isLoading.value = false
        }
    }
}
