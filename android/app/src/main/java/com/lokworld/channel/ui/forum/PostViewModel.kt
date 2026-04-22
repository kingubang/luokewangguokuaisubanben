package com.lokworld.channel.ui.forum

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.Comment
import com.lokworld.channel.data.model.Post
import com.lokworld.channel.data.repository.ForumRepository
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {
    private val repository = ForumRepository()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _postCreated = MutableLiveData<Boolean>()
    val postCreated: LiveData<Boolean> = _postCreated

    private val _post = MutableLiveData<Post?>()
    val post: LiveData<Post?> = _post

    private val _comments = MutableLiveData<List<Comment>>()
    val comments: LiveData<List<Comment>> = _comments

    fun createPost(title: String, content: String, imageUrl: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            repository.createPost(title, content, imageUrl)
                .onSuccess {
                    _postCreated.value = true
                }
                .onFailure { exception ->
                    _error.value = exception.message
                    _postCreated.value = false
                }

            _isLoading.value = false
        }
    }

    fun loadPostDetail(postId: Long) {
        viewModelScope.launch {
            _isLoading.value = true

            repository.getPostDetail(postId)
                .onSuccess { post ->
                    _post.value = post
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }

    fun loadComments(postId: Long) {
        viewModelScope.launch {
            repository.getPostComments(postId)
                .onSuccess { comments ->
                    _comments.value = comments
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }
        }
    }

    fun addComment(postId: Long, content: String) {
        viewModelScope.launch {
            _isLoading.value = true

            repository.addComment(postId, content)
                .onSuccess { comment ->
                    val current = _comments.value?.toMutableList() ?: mutableListOf()
                    current.add(comment)
                    _comments.value = current
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }
}
