package com.zapt.notiflogger.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notifications",
    indices = [
        Index(value = ["packageName"]),
        Index(value = ["postTime"])
    ]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val subText: String = "",
    val conversationTitle: String = "",
    val postTime: Long,
    val isRemoved: Boolean = false
)

@Fts4(contentEntity = NotificationEntity::class)
@Entity(tableName = "notifications_fts")
data class NotificationFts(
    @ColumnInfo(name = "appName")
    val appName: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "conversationTitle")
    val conversationTitle: String
)
