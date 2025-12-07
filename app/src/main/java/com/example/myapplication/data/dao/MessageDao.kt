package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Query("SELECT * FROM messages ORDER BY time DESC")
    fun getMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Query("UPDATE messages SET unreadCount = 0 WHERE id = :messageId")
    suspend fun markAsRead(messageId: String)

    @Query("SELECT COUNT(*) FROM messages WHERE unreadCount > 0")
    suspend fun getTotalUnreadCount(): Int

    @Query("SELECT * FROM messages WHERE nickname LIKE '%' || :query || '%' OR preview LIKE '%' || :query || '%'")
    fun searchMessages(query: String): Flow<List<MessageEntity>>

    @Query("DELETE FROM messages")
    suspend fun clearAll()
}