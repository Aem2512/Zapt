package com.zapt.notiflogger.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class AppFilterItem(
    val packageName: String,
    val appName: String,
    val count: Int
)

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NotificationEntity): Long

    @Query("SELECT * FROM notifications ORDER BY postTime DESC LIMIT :limit")
    fun observeRecent(limit: Int = 500): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE packageName = :pkg ORDER BY postTime DESC LIMIT :limit")
    fun observeByPackage(pkg: String, limit: Int = 500): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT notifications.* FROM notifications
        JOIN notifications_fts ON notifications.id = notifications_fts.rowid
        WHERE notifications_fts MATCH :ftsQuery
        ORDER BY notifications.postTime DESC
        LIMIT :limit
        """
    )
    fun searchFts(ftsQuery: String, limit: Int = 500): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT notifications.* FROM notifications
        JOIN notifications_fts ON notifications.id = notifications_fts.rowid
        WHERE notifications_fts MATCH :ftsQuery AND notifications.packageName = :pkg
        ORDER BY notifications.postTime DESC
        LIMIT :limit
        """
    )
    fun searchFtsByPackage(ftsQuery: String, pkg: String, limit: Int = 500): Flow<List<NotificationEntity>>

    @Query(
        """
        SELECT packageName, appName, COUNT(*) as count
        FROM notifications
        GROUP BY packageName
        ORDER BY count DESC
        """
    )
    fun observeAppFilters(): Flow<List<AppFilterItem>>

    @Query("SELECT * FROM notifications ORDER BY postTime DESC")
    suspend fun getAllForExport(): List<NotificationEntity>

    @Query(
        """
        SELECT COUNT(*) FROM notifications
        WHERE packageName = :pkg
          AND title = :title
          AND text = :text
          AND postTime >= :sinceTime
        """
    )
    suspend fun countRecentDuplicates(
        pkg: String,
        title: String,
        text: String,
        sinceTime: Long
    ): Int

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notifications WHERE postTime < :cutoffMillis")
    suspend fun deleteOlderThan(cutoffMillis: Long)

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}
