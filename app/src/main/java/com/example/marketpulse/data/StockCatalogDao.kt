package com.example.marketpulse.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface StockCatalogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStocks(stocks: List<StockCatalog>)
    @Query("""
    SELECT * FROM stock_catalog
    WHERE symbol LIKE '%' || :query || '%'
       OR name LIKE '%' || :query || '%'
    ORDER BY
        CASE
            WHEN symbol = :query THEN 0
            WHEN symbol LIKE :query || '%' THEN 1
            ELSE 2
        END,
        symbol ASC
    LIMIT 30
    """)
    suspend fun searchStocks(query: String): List<StockCatalog>
    @Query("SELECT COUNT(*) FROM stock_catalog")
    suspend fun getStockCount(): Int
    @Query("""
        SELECT * FROM stock_catalog
        WHERE symbol = :symbol
        LIMIT 1
    """)
    suspend fun getStockBySymbol(symbol: String): StockCatalog?
}