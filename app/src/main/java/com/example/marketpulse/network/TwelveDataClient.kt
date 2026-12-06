package com.example.marketpulse.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TwelveDataClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.twelvedata.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    val api: TwelveDataApi =
        retrofit.create(TwelveDataApi::class.java)
}