package com.yourname.gigcopilot.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OrderLogDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(log: OrderLog): Long

    @Query("SELECT * FROM order_logs ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 50): List<OrderLog>

    @Query("SELECT * FROM order_logs WHERE timestamp BETWEEN :from AND :to ORDER BY timestamp DESC")
    suspend fun getBetween(from: Long, to: Long): List<OrderLog>

    @Query("SELECT COUNT(*) FROM order_logs")
    suspend fun count(): Int
}
