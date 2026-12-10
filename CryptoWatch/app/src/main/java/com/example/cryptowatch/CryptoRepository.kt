package com.example.cryptowatch

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CryptoPrice(
    val symbol: String,
    val priceUsd: String,
    val convertedPrice: String
)

class CryptoRepository {
    private val apiKey = ""

    suspend fun fetchCryptoPrice(symbol: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://rest.coincap.io/v3/price/bysymbol/$symbol")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val data = json.getJSONObject("data")
            Result.success(data.optString("priceUsd", "0"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchFiatRate(fiatSymbol: String): Result<Double> = withContext(Dispatchers.IO) {
        if (fiatSymbol == "USD") return@withContext Result.success(1.0)

        try {
            val url = URL("https://open.er-api.com/v6/latest/USD")
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val rates = json.getJSONObject("rates")
            val rate = rates.getDouble(fiatSymbol)
            Result.success(rate)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchConvertedPrice(cryptoSymbol: String, fiatSymbol: String): Result<CryptoPrice> {
        val cryptoResult = fetchCryptoPrice(cryptoSymbol)
        if (cryptoResult.isFailure) return Result.failure(cryptoResult.exceptionOrNull()!!)

        val priceUsd = cryptoResult.getOrNull()!!.toDoubleOrNull() ?: 0.0

        val fiatResult = fetchFiatRate(fiatSymbol)
        if (fiatResult.isFailure) return Result.failure(fiatResult.exceptionOrNull()!!)

        val rate = fiatResult.getOrNull()!!
        val converted = priceUsd * rate

        val formattedConverted = String.format("%.4f", converted)

        return Result.success(
            CryptoPrice(
                symbol = "$cryptoSymbol/$fiatSymbol",
                priceUsd = priceUsd.toString(),
                convertedPrice = formattedConverted
            )
        )
    }
}