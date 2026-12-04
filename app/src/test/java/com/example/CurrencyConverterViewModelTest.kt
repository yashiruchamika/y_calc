package com.example

import com.example.data.CurrencyRepository
import com.example.data.ExchangeRateApiResponse
import com.example.data.ExchangeRateOpenApi
import com.example.data.FrankfurterApi
import com.example.data.FrankfurterApiResponse
import com.example.ui.CurrencyConverterViewModel
import com.example.ui.CurrencyRatesState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CurrencyConverterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads online rates and converts currency accurately`() = runTest {
        val fakePrimary = object : ExchangeRateOpenApi {
            override suspend fun getLatestRates(base: String): ExchangeRateApiResponse {
                return ExchangeRateApiResponse(
                    result = "success",
                    timeLastUpdateUtc = "Thu, 03 Dec 2026 00:02:31 +0000",
                    baseCode = base,
                    rates = mapOf("USD" to 1.0, "EUR" to 0.92, "LKR" to 295.5),
                )
            }
        }
        val fakeFallback = object : FrankfurterApi {
            override suspend fun getLatestRates(base: String): FrankfurterApiResponse {
                error("Should not be called")
            }
        }

        val vm = CurrencyConverterViewModel(CurrencyRepository(fakePrimary, fakeFallback, testDispatcher))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.ratesState is CurrencyRatesState.Success)
        assertEquals("0.92", vm.uiState.value.convertedPlain)
        assertEquals("1 USD = 0.92 EUR", vm.uiState.value.unitRateLabel)

        vm.onDigit("1")
        vm.onDigit("0")
        vm.onDigit("0")
        vm.onSelectToCurrency("LKR")
        assertEquals("29550", vm.uiState.value.convertedPlain)
        assertEquals("29,550", vm.uiState.value.convertedFormatted)
    }

    @Test
    fun `falls back to secondary online provider when primary fails`() = runTest {
        val failingPrimary = object : ExchangeRateOpenApi {
            override suspend fun getLatestRates(base: String): ExchangeRateApiResponse {
                throw RuntimeException("Timeout")
            }
        }
        val workingFallback = object : FrankfurterApi {
            override suspend fun getLatestRates(base: String): FrankfurterApiResponse {
                return FrankfurterApiResponse(
                    base = base,
                    date = "2026-12-03",
                    rates = mapOf("EUR" to 0.95),
                )
            }
        }

        val vm = CurrencyConverterViewModel(CurrencyRepository(failingPrimary, workingFallback, testDispatcher))
        advanceUntilIdle()

        val state = vm.uiState.value.ratesState
        assertTrue(state is CurrencyRatesState.Success)
        assertEquals("0.95", vm.uiState.value.convertedPlain)
    }

    @Test
    fun `surfaces error state when both online providers fail`() = runTest {
        val failingPrimary = object : ExchangeRateOpenApi {
            override suspend fun getLatestRates(base: String): ExchangeRateApiResponse {
                throw RuntimeException("Offline")
            }
        }
        val failingFallback = object : FrankfurterApi {
            override suspend fun getLatestRates(base: String): FrankfurterApiResponse {
                throw RuntimeException("Offline")
            }
        }

        val vm = CurrencyConverterViewModel(CurrencyRepository(failingPrimary, failingFallback, testDispatcher))
        advanceUntilIdle()

        assertTrue(vm.uiState.value.ratesState is CurrencyRatesState.Error)
    }
}
