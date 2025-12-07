package com.example.myapplication.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "remarks")
data class RemarkEntity(
    @PrimaryKey val userId: String,
    val remarkName: String,
    val updateTime: Long
)