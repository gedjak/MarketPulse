package com.example.marketpulse.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WatchlistStock::class, StockCatalog::class],
    version = 2,
    exportSchema = false
)
abstract class MarketPulseDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao
    abstract fun stockCatalogDao(): StockCatalogDao
}