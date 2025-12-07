package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val avatarRes: Int,
    val preview: String,
    val time: Long,
    val unreadCount: Int,
    val type: String,
    val content: String = "",
    val imageUrl: String? = null,
    val buttonText: String? = null,
    val remark: String? = null,
    val isPinned: Boolean = false
)