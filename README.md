# Y Calculator

A modern Android calculator application built with Kotlin, Jetpack Compose, and Material 3 (Material You). **Y Calculator** combines a standard and scientific calculator, a 10-category unit converter, and a live online currency converter in an adaptive interface for phones, foldables, and tablets.

- **App Name:** Y Calculator
- **Application ID:** `y.cal`
- **Min SDK:** 24 (`Android 7.0`)
- **Target / Compile SDK:** 36

---

## Preview

| Calculator | Unit Converter | Currency Converter |
| :---: | :---: | :---: |
| <img src="public/assets/aistudio/screenshot_1_37840344.png" width="240" alt="Calculator screen" /> | <img src="public/assets/aistudio/screenshot_2_004d59e2.png" width="240" alt="Unit Converter screen" /> | <img src="public/assets/aistudio/screenshot_3_5801d0a4.png" width="240" alt="Currency Converter screen" /> |

---

## Features

### 1. Standard & Scientific Calculator
- **Full Expression Evaluation:** Recursive-descent parser (`CalculatorEngine`) supporting chained expressions, operator precedence (PEMDAS), parentheses, implicit multiplication (e.g., `2π`, `2(3+4)`), and contextual percentages (`200 + 15% = 230`).
- **Live Result Preview:** Displays real-time evaluated output while typing before pressing `=`.
- **Expandable Scientific Keypad:**
  - `DEG` / `RAD` angle mode toggle
  - `INV` mode switching `sin`/`cos`/`tan` ↔ `sin⁻¹`/`cos⁻¹`/`tan⁻¹`, `ln` ↔ `eˣ`, `log` ↔ `10ˣ`, and `√` ↔ `x²`
  - Constants (`π`, `e`), powers (`xʸ`), factorials (`x!`), reciprocals (`1/x`), sign toggle (`±`), and explicit parentheses
- **Calculation History:** Session history drawer (bottom sheet on phones, docked supporting pane on tablets) with tap-to-reuse expressions or results.
- **Clipboard Copy & Haptics:** One-tap result copy with snackbar confirmation and subtle haptic key feedback.

### 2. Unit Converter
Offline precision conversions across **10 categories**:
- **Length** (`mm`, `cm`, `m`, `km`, `in`, `ft`, `yd`, `mi`, `nmi`)
- **Weight** (`mg`, `g`, `kg`, `t`, `oz`, `lb`, `st`)
- **Temperature** (`°C`, `°F`, `K` with negative sign support)
- **Area** (`mm²`, `cm²`, `m²`, `ha`, `km²`, `in²`, `ft²`, `ac`, `mi²`)
- **Volume** (`mL`, `L`, `m³`, `tsp`, `tbsp`, `fl oz`, `cup`, `pt`, `qt`, `gal`)
- **Speed** (`m/s`, `km/h`, `mph`, `kn`, `ft/s`)
- **Time** (`ms`, `s`, `min`, `h`, `d`, `wk`, `yr`)
- **Data** (`b`, `B`, `KB`, `MB`, `GB`, `TB`, `KiB`, `MiB`, `GiB`)
- **Energy** (`J`, `kJ`, `cal`, `kcal`, `Wh`, `kWh`)
- **Pressure** (`Pa`, `kPa`, `bar`, `psi`, `atm`)

### 3. Online Currency Converter
- **Live Exchange Rates:** Fetches real-time rates over HTTPS from [ExchangeRate-API Open Access](https://open.er-api.com/) with automatic fallback to [Frankfurter API](https://www.frankfurter.app/).
- **Session Caching & Manual Refresh:** Caches rates per base currency for instant switching and includes a manual refresh action with update timestamp.
- **Searchable Currency Picker:** Filter currencies by ISO code or currency name, swap currencies in one tap, and retry cleanly when offline.

### 4. Material 3 & Adaptive Design
- **Material You Dynamic Color:** Automatically adapts to wallpaper colors on Android 12+ with a tonal Material 3 baseline fallback for older versions and an in-app light/dark theme toggle.
- **Adaptive Navigation:** Uses an M3 `NavigationBar` on compact portrait screens and switches to an M3 `NavigationRail` on landscape and tablet layouts.
- **Typography:** Uses locally bundled **Space Grotesk** (with tabular numerals) and **JetBrains Mono**.

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3 (`androidx.compose.material3`), Edge-to-Edge (`enableEdgeToEdge`)
- **Architecture:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`)
- **Networking & JSON:** Retrofit 2, OkHttp 4, Moshi + KSP codegen
- **Testing:** JUnit 4, Kotlinx Coroutines Test

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # App entry point and theme host
├── data/
│   ├── CurrencyApi.kt               # Retrofit interfaces and Moshi DTOs
│   └── CurrencyRepository.kt        # Online rate fetching, fallback, and caching
├── domain/
│   ├── CalculatorEngine.kt          # Expression tokenizer & recursive-descent evaluator
│   └── UnitConverterEngine.kt       # Unit definitions and conversion logic
└── ui/
    ├── YCalculatorApp.kt            # Adaptive NavigationBar / NavigationRail shell
    ├── CalculatorScreen.kt          # Adaptive calculator layout
    ├── CalculatorComponents.kt      # Display, keypad, scientific pad, and history panel
    ├── CalculatorViewModel.kt       # Calculator state & smart input handling
    ├── UnitConverterScreen.kt       # Unit converter UI & unit picker sheet
    ├── UnitConverterViewModel.kt    # Unit converter state
    ├── CurrencyConverterScreen.kt   # Live currency converter UI & search sheet
    ├── CurrencyConverterViewModel.kt# Currency converter state & rate loading
    ├── ConverterComponents.kt       # Shared numeric converter keypad
    └── theme/
        ├── Color.kt                 # Material 3 tonal color tokens
        ├── Theme.kt                 # CalculatorTheme with dynamic color support
        └── Type.kt                  # Space Grotesk & JetBrains Mono typography
```

---

## Building & Testing

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```

### Run Unit Tests
```bash
./gradlew :app:testDebugUnitTest --tests "com.example.CalculatorEngineTest" --tests "com.example.CalculatorViewModelTest" --tests "com.example.UnitConverterEngineTest" --tests "com.example.CurrencyConverterViewModelTest"
```

---

## Permissions

- `android.permission.INTERNET` — Required to fetch live online currency exchange rates.
- `android.permission.ACCESS_NETWORK_STATE` — Used for network connectivity awareness.
