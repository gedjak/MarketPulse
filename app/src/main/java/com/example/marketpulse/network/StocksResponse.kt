package com.example.marketpulse.network

data class StocksResponse(
    val data: List<StockInfo> = emptyList()
)

data class StockInfo(
    val symbol: String,
    val name: String,
    val exchange: String,
    val country: String,
    val currency: String
)
