package com.example.postifyapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val content: String = "",
    val imageUri: String? = null, // Naya field photo ke liye
    val timestamp: Long = System.currentTimeMillis(),
    val likedByUsers: String = ""
) {
    val likesCount: Int
        get() = if (likedByUsers.isBlank()) 0 else likedByUsers.split(",").size
}