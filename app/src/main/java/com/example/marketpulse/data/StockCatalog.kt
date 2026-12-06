package com.example.marketpulse.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_catalog",
    indices = [
        Index(value = ["name"])
    ]
)
data class StockCatalog(
    @PrimaryKey
    val id: String,
    val symbol: String,
    val name: String,
    val exchange: String,
    val country: String,
    val currency: String
)
