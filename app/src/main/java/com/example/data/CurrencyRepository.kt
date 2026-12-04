package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String,
)

data class CurrencyRatesSnapshot(
    val baseCode: String,
    val rates: Map<String, Double>,
    val updatedLabel: String,
)

object CurrencyCatalog {
    val knownCurrencies: Map<String, CurrencyInfo> = listOf(
        CurrencyInfo("USD", "US Dollar", "$", "🇺🇸"),
        CurrencyInfo("EUR", "Euro", "€", "🇪🇺"),
        CurrencyInfo("GBP", "British Pound", "£", "🇬🇧"),
        CurrencyInfo("LKR", "Sri Lankan Rupee", "Rs", "🇱🇰"),
        CurrencyInfo("INR", "Indian Rupee", "₹", "🇮🇳"),
        CurrencyInfo("JPY", "Japanese Yen", "¥", "🇯🇵"),
        CurrencyInfo("AUD", "Australian Dollar", "A$", "🇦🇺"),
        CurrencyInfo("CAD", "Canadian Dollar", "C$", "🇨🇦"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF", "🇨🇭"),
        CurrencyInfo("CNY", "Chinese Yuan", "¥", "🇨🇳"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", "🇸🇬"),
        CurrencyInfo("AED", "UAE Dirham", "د.إ", "🇦🇪"),
        CurrencyInfo("SAR", "Saudi Riyal", "﷼", "🇸🇦"),
        CurrencyInfo("QAR", "Qatari Riyal", "﷼", "🇶🇦"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "د.ك", "🇰🇼"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$", "🇭🇰"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$", "🇳🇿"),
        CurrencyInfo("KRW", "South Korean Won", "₩", "🇰🇷"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM", "🇲🇾"),
        CurrencyInfo("THB", "Thai Baht", "฿", "🇹🇭"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp", "🇮🇩"),
        CurrencyInfo("PHP", "Philippine Peso", "₱", "🇵🇭"),
        CurrencyInfo("VND", "Vietnamese Dong", "₫", "🇻🇳"),
        CurrencyInfo("PKR", "Pakistani Rupee", "₨", "🇵🇰"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "🇧🇩"),
        CurrencyInfo("NPR", "Nepalese Rupee", "₨", "🇳🇵"),
        CurrencyInfo("SEK", "Swedish Krona", "kr", "🇸🇪"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr", "🇳🇴"),
        CurrencyInfo("DKK", "Danish Krone", "kr", "🇩🇰"),
        CurrencyInfo("PLN", "Polish Zloty", "zł", "🇵🇱"),
        CurrencyInfo("CZK", "Czech Koruna", "Kč", "🇨🇿"),
        CurrencyInfo("HUF", "Hungarian Forint", "Ft", "🇭🇺"),
        CurrencyInfo("RON", "Romanian Leu", "lei", "🇷🇴"),
        CurrencyInfo("TRY", "Turkish Lira", "₺", "🇹🇷"),
        CurrencyInfo("ZAR", "South African Rand", "R", "🇿🇦"),
        CurrencyInfo("BRL", "Brazilian Real", "R$", "🇧🇷"),
        CurrencyInfo("MXN", "Mexican Peso", "$", "🇲🇽"),
        CurrencyInfo("ARS", "Argentine Peso", "$", "🇦🇷"),
        CurrencyInfo("CLP", "Chilean Peso", "$", "🇨🇱"),
        CurrencyInfo("COP", "Colombian Peso", "$", "🇨🇴"),
        CurrencyInfo("EGP", "Egyptian Pound", "£", "🇪🇬"),
        CurrencyInfo("NGN", "Nigerian Naira", "₦", "🇳🇬"),
        CurrencyInfo("KES", "Kenyan Shilling", "KSh", "🇰🇪"),
        CurrencyInfo("ILS", "Israeli Shekel", "₪", "🇮🇱"),
        CurrencyInfo("TWD", "New Taiwan Dollar", "NT$", "🇹🇼"),
        CurrencyInfo("ISK", "Icelandic Krona", "kr", "🇮🇸"),
    ).associateBy { it.code }

    val popularOrder: List<String> = listOf(
        "USD", "EUR", "GBP", "LKR", "INR", "JPY", "AUD", "CAD", "SGD", "AED", "CHF", "CNY",
    )

    fun infoFor(code: String): CurrencyInfo {
        val upper = code.uppercase()
        return knownCurrencies[upper] ?: CurrencyInfo(
            code = upper,
            name = upper,
            symbol = upper,
            flag = "🌐",
        )
    }
}

class CurrencyRepository(
    private val primaryApi: ExchangeRateOpenApi = defaultPrimaryApi(),
    private val fallbackApi: FrankfurterApi = defaultFallbackApi(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val cache = mutableMapOf<String, CurrencyRatesSnapshot>()

    suspend fun getRates(baseCode: String, forceRefresh: Boolean = false): Result<CurrencyRatesSnapshot> {
        val normalizedBase = baseCode.uppercase()
        if (!forceRefresh) {
            cache[normalizedBase]?.let { return Result.success(it) }
        }

        return withContext(ioDispatcher) {
            try {
                val response = primaryApi.getLatestRates(normalizedBase)
                val rates = response.rates
                if (response.result == "success" && !rates.isNullOrEmpty()) {
                    val mergedRates = rates.toMutableMap().apply { put(normalizedBase, 1.0) }
                    val updated = formatUtcTimestamp(response.timeLastUpdateUtc)
                    val snapshot = CurrencyRatesSnapshot(
                        baseCode = normalizedBase,
                        rates = mergedRates,
                        updatedLabel = updated,
                    )
                    cache[normalizedBase] = snapshot
                    return@withContext Result.success(snapshot)
                }
            } catch (_: Exception) {
                // Fall through to secondary online provider
            }

            try {
                val fallback = fallbackApi.getLatestRates(normalizedBase)
                val rates = fallback.rates
                if (!rates.isNullOrEmpty()) {
                    val mergedRates = rates.toMutableMap().apply { put(normalizedBase, 1.0) }
                    val snapshot = CurrencyRatesSnapshot(
                        baseCode = normalizedBase,
                        rates = mergedRates,
                        updatedLabel = fallback.date ?: "Today",
                    )
                    cache[normalizedBase] = snapshot
                    return@withContext Result.success(snapshot)
                }
            } catch (e: Exception) {
                return@withContext Result.failure(e)
            }

            Result.failure(IllegalStateException("Unable to fetch exchange rates"))
        }
    }

    private fun formatUtcTimestamp(raw: String?): String {
        if (raw.isNullOrBlank()) return "Live"
        // Input example: "Thu, 03 Dec 2026 00:02:31 +0000" -> "03 Dec 2026"
        val parts = raw.split(" ")
        return if (parts.size >= 4) {
            "${parts[1]} ${parts[2]} ${parts[3]}"
        } else {
            raw
        }
    }

    companion object {
        private val sharedMoshi: Moshi by lazy {
            Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
        }

        private val sharedClient: OkHttpClient by lazy {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            OkHttpClient.Builder()
                .addInterceptor(logger)
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .build()
        }

        private fun defaultPrimaryApi(): ExchangeRateOpenApi = Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .client(sharedClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(ExchangeRateOpenApi::class.java)

        private fun defaultFallbackApi(): FrankfurterApi = Retrofit.Builder()
            .baseUrl("https://api.frankfurter.app/")
            .client(sharedClient)
            .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
            .build()
            .create(FrankfurterApi::class.java)
    }
}
