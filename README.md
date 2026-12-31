# Activity Weather Forecast

An Android app that helps users find the best days for activities based on weather forecasts. Search for a city, pick an activity (skiing, surfing, outdoor sightseeing, indoor activities), and see which days score highest.

## Functional requirements

- Search cities worldwide by name
- Display 7-day weather forecast for selected city
- Calculate suitability scores (0-100) for four activity types
- Show color-coded ratings: Excellent, Good, Fair, Poor
- Switch between activities to compare scores across days
- Save favorite cities for quick access
- Pull-to-refresh with "last updated" timestamp
- Navigate to day detail for deeper weather breakdown

## Non-functional requirements

- Accessibility labels for TalkBack
- Minimum 48dp touch targets
- WCAG AA color contrast for rating labels
- Centralized dimensions and string resources
- Unit test coverage for ViewModels, UseCases, Mappers, Repositories

## Screenshots

In order of use — search for a city, pick a result, compare the 7-day ranking, open a day for the score breakdown, then save it as a favorite for next time:

| 1. Search | 2. Search results | 3. Forecast |
|-----------|-------------------|-------------|
| ![Search](screenshots/search.png) | ![Search results](screenshots/search-results.png) | ![Forecast](screenshots/forecast.png) |

| 4. Day detail | 5. Day detail (score factors) | 6. Favorites |
|---------------|-------------------------------|--------------|
| ![Day detail](screenshots/day-detail.png) | ![Day detail conditions](screenshots/day-detail-conditions.png) | ![Favorites](screenshots/favorites.png) |

Screenshots show Moscow in winter: the 7 day forecast ranked Best first for skiing (Saturday is the best day at 75/100), the day detail score ring with the factors behind the score, and cross activity comparison.

## Download

Download the APK from the [releases](https://github.com/TheDoer/ActivityWeatherForecast/releases) page, or build from source (see Running it below).

## Architecture

Clean Architecture with MVVM and unidirectional data flow.

```
app/src/main/kotlin/com/adonis/activityweatherforecast/
├── data/           # API services, DTOs, mappers, repository implementations
├── domain/         # Models, repository interfaces, use cases
├── presentation/   # Screens, ViewModels, UI state, components, navigation
└── di/             # Hilt modules
```

**Layers:**
- **Domain** (innermost): Models, repository interfaces, use cases. No Android dependencies.
- **Data**: Retrofit services, DTOs, mappers, repository implementations.
- **Presentation**: Compose screens, ViewModels, UI state.

## Why I built it this way

**Route/Screen separation.** Each screen has a Route composable (ViewModel wiring, navigation args) and a Screen composable (stateless, previewable). This keeps UI testable and previews working without mocking ViewModels.

**Single UiState per screen.** One immutable data class holds all screen state. The ViewModel exposes `StateFlow<UiState>`, the UI collects with `collectAsStateWithLifecycle()`. No scattered `mutableStateOf` calls, no inconsistent state.

**Sealed Result type.** Repositories return `Result<T>` (Success or Error with typed `AppError`). The ViewModel handles both cases explicitly. No exceptions in the UI layer, no string error messages.

**Typed errors.** `AppError` is a sealed class with Network, Server, Client, and Unknown subtypes. Each carries a message and optional details. The UI can show appropriate actions (retry for network, different message for server errors).

**Favorites without being asked.** Weather apps are inherently repetitive — users check the same cities daily. Adding favorites demonstrates persistence patterns (Room, Flow, repository abstraction) and shows understanding of real user needs beyond literal requirements.

**Surfing disclaimer over Marine API.** Surfing scores use wind/temperature/precipitation, not actual wave data. Rather than integrate Open-Meteo's Marine API (adds complexity, partial coverage), I added a disclaimer. Honest about limitations, pragmatic for a take-home scope.

## Running it

```bash
# Clone
git clone https://github.com/TheDoer/ActivityWeatherForecast.git
cd ActivityWeatherForecast

# Build debug APK
./gradlew assembleDebug

# Or open in Android Studio and run
```

APK lands at `app/build/outputs/apk/debug/app-debug.apk`.

**Requirements:**
- Android Studio Ladybug or later
- JDK 17
- Android device or emulator running API 26+

## Tests

```bash
# Run all unit tests
./gradlew testDebugUnitTest
```

**Coverage:**
- **Domain**: Use cases, model logic, suitability calculations
- **Data**: Mappers (DTO → domain), repository implementations
- **Presentation**: ViewModels with Turbine for StateFlow assertions

**Stack:** JUnit 5, MockK, Turbine, kotlinx-coroutines-test

### Test coverage (JaCoCo, debug unit tests)

```bash
./gradlew jacocoTestReport
# Report: app/build/reports/jacoco/jacocoTestReport/html/index.html
```

Compose UI (screens, components, theme, navigation) is excluded from the coverage scope — it is verified manually on device, and instrumented Compose tests are a known gap. All logic stays in scope, and CI enforces a **75% line-coverage minimum** over it with `jacocoTestCoverageVerification` (also run by `./gradlew check`):

| Area | Line coverage |
|------|---------------|
| Domain model (scoring, models) | 89% |
| Data mappers & use cases | 100% |
| ViewModels & UI state | 76–100% |
| Repositories & logging | ~55% |
| **Overall (Compose UI excluded)** | **76%** |

## CI

GitHub Actions (`.github/workflows/android.yml`) runs on every push and PR:

1. Runs unit tests, generates the JaCoCo coverage report, and verifies the 75% coverage minimum
2. Runs Android lint
3. Builds debug and release APKs
4. Uploads test, coverage, and lint reports plus the debug APK as artifacts

### Releases

Versions are driven by tags. Pushing a semver tag (`v1.0.0`, `v1.1.0`, …) runs the release workflow (`.github/workflows/release.yml`): the tag (without the `v`) becomes the app's `versionName`, `versionCode` is taken from the CI run number so it always increases, the unit tests run, and a GitHub Release is published with the debug APK attached. Local and branch builds default to `versionName 1.0.0` / `versionCode 1` (override with `-PappVersionName` / `-PappVersionCode`). Release APKs are signed locally rather than in CI: copy `keystore.properties.example` to `keystore.properties` (gitignored), point it at a local keystore, and `./gradlew assembleRelease -PappVersionName=<version> -PappVersionCode=<code>` produces a signed, installable APK whose version matches the release. To cut a new version: push the next semver tag.

## API

Uses [Open-Meteo](https://open-meteo.com/) — free, no API key required.

| Endpoint | Purpose |
|----------|---------|
| `GET /v1/search` | Geocoding: search cities by name |
| `GET /v1/forecast` | Weather: 7-day forecast with daily aggregates |

Search debounces on every keystroke (300ms delay) to reduce API calls while providing responsive feedback. This balances user experience with API efficiency.

## Suitability algorithm

Each activity scores 0-100 based on weighted weather factors. The algorithm runs in `ForecastMapper.kt` during the DTO-to-domain transformation.

### Scoring breakdown by activity

**Skiing** (100 points max)
| Factor | Ideal Range | Points |
|--------|-------------|--------|
| Temperature | -10 to 0°C | 30 |
| Snowfall | > 20cm | 40 |
| Wind speed | < 10 km/h | 30 |

The algorithm enforces a hard constraint: if snowfall < 1cm, the maximum score is 20 (Poor). Cold weather without fresh snow is not skiable. The API provides snowfall (new snow falling that day) but not snow depth (existing snow on the ground), so fresh snowfall is required for good scores.

**Surfing** (100 points max)
| Factor | Ideal Range | Points |
|--------|-------------|--------|
| Wind speed | 15-25 km/h | 40 |
| Temperature | 20-30°C | 30 |
| Precipitation | < 10% | 30 |

Wind is weighted highest because moderate wind creates waves. This is a weather proxy, not actual surf data — the API does not provide wave height, swell period, or tide information. Users should check local surf reports for real conditions.

**Outdoor Sightseeing** (100 points max)
| Factor | Ideal Range | Points |
|--------|-------------|--------|
| Temperature | 18-26°C average | 25 |
| Precipitation | < 10% | 25 |
| Wind speed | < 15 km/h | 20 |
| UV index | 3-6 | 15 |
| Cloud cover | 10-40% | 15 |

Uses average of min/max temperature. Partial clouds score higher than clear skies (more comfortable, better photos).

**Indoor Sightseeing** (100 points max)
| Factor | Scoring Logic | Points |
|--------|---------------|--------|
| Base score | Always starts at 50 | 50 |
| Precipitation | > 70% adds 30 | 0-30 |
| Cloud cover | > 80% adds 20 | 0-20 |

Indoor sightseeing inverts the outdoor logic — bad weather makes indoor activities relatively more attractive. The 50-point base ensures indoor options are always at least "Fair" since museums and galleries are weather-independent.

### Rating thresholds

| Score | Rating | Color |
|-------|--------|-------|
| 80-100 | Excellent | Green |
| 60-79 | Good | Blue |
| 40-59 | Fair | Orange |
| 0-39 | Poor | Red |

### Design decisions

**Why weighted factors instead of machine learning?** A simple weighted algorithm is interpretable and testable. Users can understand why a day scored high or low by looking at the weather breakdown. ML would be a black box, and there is no training data for "activity suitability" anyway.

**Why are the weights what they are?** The weights reflect common sense about each activity. Skiing needs snow (highest weight). Surfing needs wind for waves (highest weight). Outdoor activities care most about not getting rained on. The specific numbers are tunable — the architecture supports adjusting them without changing the structure.

**Why calculate scores in the mapper?** Scores are derived data that depends entirely on weather inputs. `ForecastMapper` calls `SuitabilityCalculator.calculateScores()` during the DTO-to-domain transformation, ensuring the domain model always has scores attached — no separate calculation step, no risk of stale scores.

## Known limitations

| Limitation | Reason |
|------------|--------|
| No offline mode | Weather data is time-sensitive; caching stale forecasts could mislead users |
| Light theme only | Dark mode was out of scope for initial version |
| Surfing scores are estimates | No wave data from API; uses weather proxies |

## Potential Roadmap

- **Evaluate the Open-Meteo Marine API for surfing.** Compare wave height, swell period, and direction against the current wind-based proxy on a set of coastal cities, and show "Not applicable" for inland locations instead of an estimated score. Only adopt it if coverage and data quality hold up; the current disclaimer stays until then.
- **Add forecast caching.** Cache the last successful forecast per city (Room, with a short expiry and the existing "last updated" timestamp), so the app opens instantly and degrades gracefully offline instead of showing an error. Fresh data still wins on pull-to-refresh.
- **Add dark mode.** Introduce a dark colour scheme alongside the current light theme, follow the system setting by default, and re-verify rating colours and screenshot coverage in both themes.

## Logging

The app uses a centralized logging abstraction (`util/logging/`) with auto-generated tags and Crashlytics-ready architecture:

```kotlin
// Usage - errors with exceptions at repository/service boundaries
// Messages are static text: never log user input (search queries, city names)
Log.error("Failed to fetch forecast", exception)

// Tags are auto-generated from the calling class name
// Verbose/debug/info/warn are suppressed in release builds; errors always go out
```

**Architecture:**
- `ILogger` interface for testability and swappable implementations
- `TimberLogger` implementation using Timber under the hood
- `Log` facade with auto-generated tags from stack trace
- `ReleaseTree` in release builds, which keeps errors only

**Why this pattern?**
- **Single modification point**: Adding Crashlytics requires changing only `ReleaseTree` to forward errors
- **Errors-only approach**: Logs what failed, not what worked — keeps crash reports focused
- **Auto-generated tags**: Class names appear in logs without manual tag maintenance
- **No user input in logs**: Repository boundaries log static messages; HTTP traffic is logged only in debug builds, at BASIC level

**Adding Crashlytics later:** forward errors inside `ReleaseTree.log()` to `FirebaseCrashlytics.recordException()`. No changes needed to repositories, ViewModels, or services — they already call `Log.error()` at failure points.

## Tech stack

| Category | Library |
|----------|---------|
| Language | Kotlin 2.1 |
| UI | Jetpack Compose, Material 3 |
| Architecture | Clean Architecture, MVVM, UDF |
| DI | Hilt |
| Network | Retrofit, OkHttp, kotlinx-serialization |
| Local Storage | Room |
| Async | Coroutines, Flow |
| Navigation | Navigation Compose (type-safe) |
| Date/Time | kotlinx-datetime |
| Testing | JUnit 5, MockK, Turbine |
| Logging | Timber (via abstraction layer) |

## Assumptions

| Decision | Rationale |
|----------|-----------|
| 7-day forecast | Standard weather app scope; API supports up to 16 days but 7 is sufficient |
| Four activities | Covers common use cases without overwhelming the UI |
| No user accounts | Local-only favorites; no backend needed |
| English only | Internationalization out of scope |

## License

MIT
