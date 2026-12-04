package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class ExchangeRateApiResponse(
    @param:Json(name = "result") val result: String? = null,
    @param:Json(name = "time_last_update_utc") val timeLastUpdateUtc: String? = null,
    @param:Json(name = "base_code") val baseCode: String? = null,
    @param:Json(name = "rates") val rates: Map<String, Double>? = null,
)

@JsonClass(generateAdapter = true)
data class FrankfurterApiResponse(
    @param:Json(name = "base") val base: String? = null,
    @param:Json(name = "date") val date: String? = null,
    @param:Json(name = "rates") val rates: Map<String, Double>? = null,
)

interface ExchangeRateOpenApi {
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(@Path("base") base: String): ExchangeRateApiResponse
}

interface FrankfurterApi {
    @GET("latest")
    suspend fun getLatestRates(@Query("base") base: String): FrankfurterApiResponse
}
