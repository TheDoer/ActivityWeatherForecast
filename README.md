# Activity Weather Forecast

A native Android app that helps users find the best days for outdoor and indoor activities based on weather forecasts.

## Features

- **City Search**: Search for any city worldwide using the Open-Meteo Geocoding API
- **7-Day Forecast**: View weather data for the next 7 days
- **Activity Suitability Scores**: See how suitable each day is for:
  - 🎿 **Skiing** — based on temperature, snow conditions, and wind
  - 🏄 **Surfing** — based on wind speed, rain, and temperature
  - 🚶 **Outdoor Sightseeing** — based on temperature, rain, UV index, and wind
  - 🏛️ **Indoor Sightseeing** — inverse of outdoor conditions (bad weather = good indoor day)
- **Activity Selector**: Toggle between activities to see which days are best
- **Color-Coded Ratings**: Excellent (green), Good (lime), Fair (amber), Poor (red)

## Screenshots

*Coming soon*

## How to Run

```bash
# Clone the repository
git clone https://github.com/TheDoer/ActivityWeatherForecast.git
cd ActivityWeatherForecast

# Build and run
./gradlew assembleDebug

# Or open in Android Studio and run on device/emulator
```

**Requirements:**
- Android Studio Hedgehog or later
- JDK 21
- Android device or emulator running API 26+

## Architecture

Clean Architecture with MVVM and Unidirectional Data Flow.

```
app/
├── data/
│   ├── api/            # Retrofit services, DTOs
│   ├── mapper/         # DTO to domain model mappers
│   └── repository/     # Repository implementations
├── domain/
│   ├── model/          # Business models (City, Forecast, etc.)
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business logic (SearchCities, GetForecast, etc.)
├── presentation/
│   ├── components/     # Reusable UI components
│   ├── forecast/       # Forecast screen (ViewModel, UiState, Screen)
│   ├── navigation/     # Type-safe navigation
│   ├── search/         # Search screen (ViewModel, UiState, Screen)
│   ├── ui/theme/       # Material 3 theming
│   └── util/           # Formatting extensions
└── di/                 # Hilt modules
```

### Key Patterns

- **Route Pattern**: Each screen has a Route composable (handles ViewModel) and a Screen composable (stateless, previewable)
- **UiState**: Single immutable state object per screen for UDF
- **Result Type**: Simple sealed class for Success/Error handling
- **Type-Safe Navigation**: Using Kotlin Serialization for route arguments

## Tech Stack

| Category | Library |
|----------|---------|
| Language | Kotlin 2.1 |
| UI | Jetpack Compose + Material 3 |
| Architecture | Clean Architecture + MVVM + UDF |
| DI | Hilt 2.53 |
| Network | Retrofit 2.11 + OkHttp 4.12 |
| Serialization | Kotlinx Serialization 1.7 |
| Async | Coroutines 1.9 + Flow |
| Navigation | Navigation Compose 2.8 (type-safe) |
| Date/Time | Kotlinx Datetime 0.6 |
| Testing | JUnit 5 + MockK 1.13 + Turbine 1.2 |

## APIs

Uses [Open-Meteo](https://open-meteo.com/) (free, no API key required):
- **Geocoding API**: City search with fuzzy matching
- **Forecast API**: 7-day weather forecasts with hourly/daily data

## Suitability Algorithm

Each activity has a scoring algorithm (0-100) based on weighted weather factors:

**Skiing:**
- Temperature below 5°C (30%)
- Snowfall present (30%)
- Low wind speed (20%)
- Low precipitation probability (20%)

**Surfing:**
- Moderate wind 15-25 km/h (30%)
- Warm temperature 18-28°C (25%)
- Low rain probability (25%)
- Good visibility (20%)

**Outdoor Sightseeing:**
- Pleasant temperature 15-25°C (30%)
- Low precipitation (30%)
- Low wind (20%)
- Moderate UV (10%)
- Low cloud cover (10%)

**Indoor Sightseeing:**
- Inverse of outdoor conditions
- High rain/cloud = better indoor day

## Assumptions

| Decision | Rationale |
|----------|-----------|
| Score ranges | Excellent (80-100), Good (60-79), Fair (40-59), Poor (0-39) |
| Debounced search | 300ms delay to reduce API calls |
| No offline mode | Weather data is time-sensitive |
| Light theme only | Dark mode out of scope for initial version |

## Why Favorites?

The brief did not request favorites, but I added this feature because weather apps have an inherently repetitive use case. Users typically check the same cities daily. Favorites reduce friction and demonstrate proficiency with local persistence (Room, Flow, repository pattern). See [DECISIONS.md](./DECISIONS.md) for full rationale.

## Running Tests

```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Run with test report
./gradlew testDebugUnitTest --info
```

**Test Coverage:**
- Domain layer: Use cases fully tested
- Data layer: Mappers and repositories tested
- Presentation layer: ViewModels tested with Turbine

## CI/CD

GitHub Actions workflow (`.github/workflows/android.yml`):
1. Runs unit tests on every push/PR
2. Builds debug APK
3. Uploads APK as artifact

## Project Structure

```
ActivityWeatherForecast/
├── app/
│   ├── src/
│   │   ├── main/kotlin/com/adonis/activityweatherforecast/
│   │   └── test/kotlin/com/adonis/activityweatherforecast/
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml    # Version catalog
├── .github/
│   └── workflows/android.yml # CI workflow
└── README.md
```

## License

MIT
