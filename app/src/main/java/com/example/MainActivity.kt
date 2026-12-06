package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CalculatorViewModel
import com.example.ui.CurrencyConverterViewModel
import com.example.ui.FiringOrderViewModel
import com.example.ui.UnitConverterViewModel
import com.example.ui.YCalculatorApp
import com.example.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val calculatorViewModel: CalculatorViewModel = viewModel()
            val unitConverterViewModel: UnitConverterViewModel = viewModel()
            val currencyConverterViewModel: CurrencyConverterViewModel = viewModel()
            val firingOrderViewModel: FiringOrderViewModel = viewModel()
            val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = uiState.darkThemeOverride ?: systemDark

            CalculatorTheme(darkTheme = isDark) {
                YCalculatorApp(
                    calculatorViewModel = calculatorViewModel,
                    unitConverterViewModel = unitConverterViewModel,
                    currencyConverterViewModel = currencyConverterViewModel,
                    firingOrderViewModel = firingOrderViewModel,
                    isDarkTheme = isDark,
                )
            }
        }
    }
}
