package com.example.myapplication.data.dao

import androidx.room.*
import com.example.myapplication.data.entity.RemarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RemarkDao {

    @Query("SELECT * FROM remarks WHERE userId = :userId")
    fun getRemark(userId: String): Flow<RemarkEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemark(remark: RemarkEntity)

    @Query("DELETE FROM remarks WHERE userId = :userId")
    suspend fun deleteRemark(userId: String)

    @Query("SELECT * FROM remarks")
    fun getAllRemarks(): Flow<List<RemarkEntity>>
}