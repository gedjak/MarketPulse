package com.example.marketpulse

data class Stock(
    val symbol: String,
    val companyName: String,
    val price: Double,
    val changePercent: Double
)