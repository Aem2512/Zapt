package com.zapt.notiflogger.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [NotificationEntity::class, NotificationFts::class],
    version = 1,
    exportSchema = false
)
abstract class ZaptDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: ZaptDatabase? = null

        fun getInstance(context: Context): ZaptDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ZaptDatabase::class.java,
                    "zapt_notifications.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
