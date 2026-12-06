package com.example.marketpulse.network

import retrofit2.http.GET
import retrofit2.http.Query

interface TwelveDataApi {

    @GET("price")
    suspend fun getPrice(
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String
    ): PriceResponse
    @GET("quote")
    suspend fun getQuote(
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String
    ): QuoteResponse


    @GET("stocks")
    suspend fun getStocks(
        @Query("country") country: String = "United States",
        //@Query("page") page: Int = 1,
        //@Query("outputsize") outputSize: Int = 1000,
        @Query("apikey") apiKey: String
    ): StocksResponse



}