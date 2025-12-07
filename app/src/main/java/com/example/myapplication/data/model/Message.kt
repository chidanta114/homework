package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: String,
    val nickname: String,
    val avatarRes: Int,
    val preview: String,
    val time: Long,
    val unreadCount: Int,
    val type: MessageType,
    val content: String = "",
    val imageUrl: String? = null,
    val buttonText: String? = null,
    val remark: String? = null,
    val isPinned: Boolean = false
)

enum class MessageType {
    TEXT, IMAGE, BUTTON, SYSTEM, LIVE
}

data class User(
    val id: String,
    val nickname: String,
    val avatarRes: Int,
    val lastActive: Long
)