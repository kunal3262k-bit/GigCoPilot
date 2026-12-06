package com.yourname.gigcopilot.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "order_logs")
data class OrderLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val appName: String,
    val payout: Double,
    val distanceKm: Double,
    val netPerKm: Double,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val rawSnippet: String? = null,
    val accepted: Boolean = false,
    val notes: String? = null
)
