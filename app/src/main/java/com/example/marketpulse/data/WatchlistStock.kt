package com.example.marketpulse.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist")
data class WatchlistStock(
    @PrimaryKey
    val symbol: String
)