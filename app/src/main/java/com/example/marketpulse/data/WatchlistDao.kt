package com.example.marketpulse.data
import androidx.room.OnConflictStrategy
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(stock: WatchlistStock)
    @Delete
    suspend fun delete(stock: WatchlistStock)
    @Query("SELECT * FROM watchlist ORDER BY symbol ASC")
    fun getAllStocks(): Flow<List<WatchlistStock>>
}