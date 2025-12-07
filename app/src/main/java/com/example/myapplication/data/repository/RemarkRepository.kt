package com.example.myapplication.data.repository


import com.example.myapplication.data.dao.RemarkDao
import com.example.myapplication.data.entity.RemarkEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RemarkRepository @Inject constructor(
    private val remarkDao: RemarkDao
) {

    fun getRemark(userId: String): Flow<String?> {
        return remarkDao.getRemark(userId).map { entity ->
            entity?.remarkName
        }
    }

    suspend fun saveRemark(userId: String, remarkName: String) {
        val entity = RemarkEntity(
            userId = userId,
            remarkName = remarkName,
            updateTime = System.currentTimeMillis()
        )
        remarkDao.insertRemark(entity)
    }

    suspend fun deleteRemark(userId: String) {
        remarkDao.deleteRemark(userId)
    }
}