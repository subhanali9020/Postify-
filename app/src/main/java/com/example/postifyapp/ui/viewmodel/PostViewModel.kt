package com.example.postifyapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.postifyapp.data.AppDatabase
import com.example.postifyapp.data.Post
import com.example.postifyapp.data.PostRepository
import kotlinx.coroutines.launch
import java.util.UUID

class PostViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PostRepository
    val allPosts: kotlinx.coroutines.flow.Flow<List<Post>>

    init {
        val postDao = AppDatabase.getDatabase(application).postDao()
        repository = PostRepository(postDao)
        allPosts = repository.allPosts
    }

    fun addPost(content: String, userId: String, userName: String, imageUri: String?) {
        viewModelScope.launch {
            val newPost = Post(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userName = userName,
                content = content,
                imageUri = imageUri,
                likedByUsers = ""
            )
            repository.insertPost(newPost)
        }
    }

    fun likePost(post: Post, currentUserId: String) {
        viewModelScope.launch {
            val likedUsersList = if (post.likedByUsers.isBlank()) mutableListOf() else post.likedByUsers.split(",").toMutableList()
            if (likedUsersList.contains(currentUserId)) likedUsersList.remove(currentUserId)
            else likedUsersList.add(currentUserId)
            repository.insertPost(post.copy(likedByUsers = likedUsersList.joinToString(",")))
        }
    }

    fun deletePost(post: Post) = viewModelScope.launch { repository.deletePost(post) }
    fun editPost(post: Post, newContent: String) {
        viewModelScope.launch {
            val updatedPost = post.copy(content = newContent)
            repository.updatePost(updatedPost)
        }
    }
    fun updatePost(post: Post) {
        viewModelScope.launch {
            repository.updatePost(post)
        }
    }
}