package com.example.myapplication.data.repository


import com.example.myapplication.data.dao.MessageDao
import com.example.myapplication.data.entity.MessageEntity
import com.example.myapplication.data.fake.FakeData
import com.example.myapplication.data.model.Message
import com.example.myapplication.data.model.MessageType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MessageRepository @Inject constructor(
    private val messageDao: MessageDao
) {



    fun getMessages(): Flow<List<Message>> {
        return messageDao.getMessages().map { entities ->
            entities.map { it.toMessage() }
        }
    }

    fun searchMessages(query: String): Flow<List<Message>> {
        return messageDao.searchMessages(query).map { entities ->
            entities.map { it.toMessage() }
        }
    }

    suspend fun insertMessage(message: Message) {
        messageDao.insertMessage(message.toEntity())
    }

    suspend fun insertAll(messages: List<Message>) {
        messageDao.insertAll(messages.map { it.toEntity() })
    }

    suspend fun markAsRead(messageId: String) {
        messageDao.markAsRead(messageId)
    }

    suspend fun updateMessage(message: Message) {
        messageDao.updateMessage(message.toEntity())
    }

    suspend fun getTotalUnreadCount(): Int {
        return messageDao.getTotalUnreadCount()
    }

    suspend fun clearAll() {
        messageDao.clearAll()
    }
    suspend fun addSimulatedMessage() {
        val newMessage = FakeData.generateFakeMessage()
        insertMessage(newMessage)
    }

    private fun MessageEntity.toMessage(): Message {
        return Message(
            id = id,
            nickname = nickname,
            avatarRes = avatarRes,
            preview = preview,
            time = time,
            unreadCount = unreadCount,
            type = enumValueOf<MessageType>(type),
            content = content,
            imageUrl = imageUrl,
            buttonText = buttonText,
            remark = remark,
            isPinned = isPinned
        )
    }

    private fun Message.toEntity(): MessageEntity {
        return MessageEntity(
            id = id,
            nickname = nickname,
            avatarRes = avatarRes,
            preview = preview,
            time = time,
            unreadCount = unreadCount,
            type = type.name,
            content = content,
            imageUrl = imageUrl,
            buttonText = buttonText,
            remark = remark,
            isPinned = isPinned
        )
    }
}