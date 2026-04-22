package com.lokworld.channel.ui.forum

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.User
import com.lokworld.channel.data.remote.TokenManager
import com.lokworld.channel.data.repository.UserRepository
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    private val repository = UserRepository()

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _isLoggedIn = MutableLiveData<Boolean>()
    val isLoggedIn: LiveData<Boolean> = _isLoggedIn

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        if (TokenManager.isLoggedIn()) {
            loadUser()
        } else {
            _isLoggedIn.value = false
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getCurrentUser()
                .onSuccess { user ->
                    _user.value = user
                    _isLoggedIn.value = true
                }
                .onFailure {
                    _isLoggedIn.value = false
                }

            _isLoading.value = false
        }
    }

    fun logout() {
        repository.logout()
        _isLoggedIn.value = false
    }
}
