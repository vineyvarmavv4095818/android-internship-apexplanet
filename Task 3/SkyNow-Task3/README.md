# SkyNow - Weather App (Task 3: Backend Integration and API)

SkyNow is an Android weather app built with **Kotlin** and **XML layouts** during the **ApexPlanet Software Pvt. Ltd. App Development Internship**.

- **Task 2** built the UI/UX (Figma design, Material Design 3, dark mode, responsive layouts).
- **Task 3** (this version) connects the app to a real weather API and shows live data.

Weather data comes from the free [Open-Meteo](https://open-meteo.com/) API (no API key required).

---

## What is new in Task 3

- **Live weather** for 5 cities on the Home screen, loaded in parallel with Retrofit and Kotlin coroutines
- **City search** using the Open-Meteo Geocoding API, with a 0.5 s debounce while typing
- **Detail screen** with feels-like temperature, humidity, wind speed and a **5-day forecast**
- **Working °C / °F switch** in Settings (the choice is remembered)
- **Loading indicators** while data is being fetched
- **Error handling** for no internet, timeouts, server errors, bad data and "city not found", each with a clear message and a **Retry** button
- **Partial failure handling**: if only some cities fail to load, the others are still shown
- **ViewModel + StateFlow** so data survives screen rotation and tab switches
- Weather icon and background gradient change with the real weather condition (sunny, cloudy, foggy, rainy, clear night)

From Task 2: login screen, bottom navigation, dark mode, Poppins font, responsive layout (2 columns on tablets).

---

## APIs used

| Purpose | Endpoint |
|---|---|
| City name to coordinates | `GET https://geocoding-api.open-meteo.com/v1/search?name=Jaipur` |
| Current weather | `GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=...` |
| 5-day forecast | `GET https://api.open-meteo.com/v1/forecast?...&daily=...&forecast_days=5` |

---

## Architecture

```
UI (Fragment / Activity)  ->  ViewModel  ->  WeatherRepository  ->  Retrofit (Open-Meteo)
        draws UiState          holds state      one place for           network calls
                               (StateFlow)      all API calls
```

Every screen is always in one of four states (`UiState`): **Idle, Loading, Success, Error**, and simply draws the current state.

```
app/src/main/java/com/vinay/skynow/
├── data/
│   ├── Dtos.kt               (JSON models)
│   ├── WeatherApi.kt         (Retrofit interfaces + client)
│   └── WeatherRepository.kt  (fetching, parsing, parallel loading)
├── City.kt                   (weather of one city)
├── WeatherCodes.kt           (API weather code -> label / look)
├── UiState.kt                (Idle / Loading / Success / Error)
├── ErrorMessages.kt          (exception -> friendly message)
├── HomeViewModel.kt, SearchViewModel.kt, DetailViewModel.kt
├── HomeFragment.kt, SearchFragment.kt, SettingsFragment.kt
├── DetailActivity.kt, LoginActivity.kt, MainActivity.kt
├── CityAdapter.kt, Units.kt, ThemePrefs.kt, UiUtils.kt, WeatherStyle.kt
```

---

## Tech stack

- Kotlin, XML layouts, Material Design 3
- **Retrofit 2** + **Gson** (REST calls and JSON parsing)
- **OkHttp** logging interceptor (requests visible in Logcat)
- **Kotlin Coroutines** and **StateFlow**
- **ViewModel** and Lifecycle components
- Min SDK 24

---

## How to run

1. Clone the repository and open this folder in Android Studio.
2. Wait for the Gradle sync to finish.
3. Make sure the emulator or phone **has internet access**.
4. Click **Run**.

Log in with any email and password (login is a UI demo only).

---

## Challenges faced and how I solved them

- **Handling failures:** one failing city should not break the whole list, so each city is loaded separately and the successful ones are shown.
- **Search firing on every key press:** added a 500 ms debounce and cancel the older request when a new one starts.
- **Showing the right thing at the right time:** modelled each screen with a `UiState` (Idle / Loading / Success / Error) instead of toggling views by hand.
- **Rotation and tab switching reloading data:** moved the state into ViewModels.
- **Missing values in the API response:** all DTO fields are nullable and checked before use, so the app never crashes on incomplete data.

---

## Screenshots

| Home | Search | Detail |
|---|---|---|
| ![Home](screenshots/home.png) | ![Search](screenshots/search.png) | ![Detail](screenshots/detail.png) |

| Error state | Dark mode | Fahrenheit |
|---|---|---|
| ![Error](screenshots/error.png) | ![Dark](screenshots/dark.png) | ![Fahrenheit](screenshots/fahrenheit.png) |

---

## Roadmap

- [x] Task 1: Onboarding and environment setup
- [x] Task 2: UI/UX design and implementation
- [x] Task 3: Backend integration and weather API
- [ ] Task 4: Advanced features and testing
- [ ] Task 5: Finalization, deployment, and presentation

---

## Credits

Weather data by [Open-Meteo.com](https://open-meteo.com/).

## Author

**Vinay Verma**, App Development Intern, ApexPlanet Software Pvt. Ltd.
GitHub: [vineyvarmavv4095818](https://github.com/vineyvarmavv4095818)
