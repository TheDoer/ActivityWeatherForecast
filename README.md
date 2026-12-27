# Activity Weather Forecast

A native Android app that helps users find the best days for outdoor and indoor activities based on weather forecasts.

## What it does

Search for any city and see how suitable the next 7 days are for:
- **Skiing** — based on temperature, snow conditions, and wind
- **Surfing** — based on wind speed, rain, and temperature
- **Outdoor Sightseeing** — based on temperature, rain, UV index, and wind
- **Indoor Sightseeing** — inverse of outdoor conditions (bad weather = good indoor day)

## Screenshots

*Coming soon*

## How to run

```bash
# Clone the repository
git clone https://github.com/AdonisRumbwere/ActivityWeatherForecast.git
cd ActivityWeatherForecast

# Build and run
./gradlew assembleDebug

# Or open in Android Studio and run on device/emulator
```

**Requirements:**
- Android Studio Hedgehog or later
- JDK 17 or later (21 recommended)
- Android device or emulator running API 26+

## Architecture

Clean Architecture with MVVM and Unidirectional Data Flow.

```
app/
├── data/           # API clients, DTOs, repositories
├── domain/         # Models, repository interfaces, use cases
├── presentation/   # UI (Compose), ViewModels
└── di/             # Hilt dependency injection
```

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** Clean Architecture + MVVM + UDF
- **DI:** Hilt
- **Network:** Retrofit + Kotlinx Serialization
- **Async:** Coroutines + Flow
- **Testing:** JUnit 5 + MockK + Turbine

## APIs

Uses [Open-Meteo](https://open-meteo.com/) (free, no API key required):
- Geocoding API for city search
- Forecast API for weather data

## Assumptions

Key decisions made where requirements were open-ended:

| Decision | Rationale |
|----------|-----------|
| **Suitability scoring** | Algorithm uses temperature (30%), precipitation (30%), wind (20%), UV (10%), cloud cover (10%) |
| **Score labels** | Excellent (80-100), Good (60-79), Fair (40-59), Poor (0-39) |
| **Fuzzy search** | Handled server-side by Open-Meteo API |
| **Debounced search** | 300ms delay to reduce API calls |
| **No offline mode** | Weather data is time-sensitive |
| **Light theme only** | Dark mode out of scope |

See full assumptions in the code comments and PR descriptions.

## Running Tests

```bash
# Unit tests
./gradlew test

# Generate test report
./gradlew test --info
```

## CI/CD

GitHub Actions runs on every push and PR:
1. Runs unit tests
2. Builds debug APK
3. Uploads artifacts

## License

MIT
