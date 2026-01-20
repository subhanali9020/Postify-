package com.example.postifyapp.data

import kotlinx.coroutines.flow.Flow

class PostRepository(private val postDao: PostDao) {
    val allPosts: Flow<List<Post>> = postDao.getAllPosts()

    suspend fun insertPost(post: Post) {
        postDao.insertPost(post)
    }

    suspend fun deletePost(post: Post) {
        postDao.deletePost(post)
    }

    suspend fun updatePost(post: Post) {
        postDao.updatePost(post)
    }
}