package com.lokworld.channel.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.Post
import com.lokworld.channel.data.repository.ForumRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = ForumRepository()

    private val _recentPosts = MutableLiveData<List<Post>>()
    val recentPosts: LiveData<List<Post>> = _recentPosts

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getPostList(page = 1, pageSize = 5)
                .onSuccess { posts ->
                    _recentPosts.value = posts
                }
                .onFailure {
                    // Handle error
                }
            _isLoading.value = false
        }
    }
}
