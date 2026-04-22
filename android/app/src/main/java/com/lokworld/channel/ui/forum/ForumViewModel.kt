package com.lokworld.channel.ui.forum

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.Post
import com.lokworld.channel.data.repository.ForumRepository
import kotlinx.coroutines.launch

class ForumViewModel : ViewModel() {
    private val repository = ForumRepository()

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadPosts(page: Int = 1) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            repository.getPostList(page)
                .onSuccess { postList ->
                    _posts.value = postList
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }

    fun refresh() {
        loadPosts(1)
    }
}
