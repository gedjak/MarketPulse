
package com.example.marketpulse.network

import com.google.gson.annotations.SerializedName

data class QuoteResponse(
    val symbol: String? = null,
    val name: String? = null,
    val close: String? = null,

    @SerializedName("previous_close")
    val previousClose: String? = null,

    val change: String? = null,

    @SerializedName("percent_change")
    val percentChange: String? = null
)
