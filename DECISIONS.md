# Decision Log

This document records architectural and design decisions made during development, with rationale for each choice.

---

## Project Planning

### Initial Architecture

**Decision**: Clean Architecture with MVVM + Unidirectional Data Flow from day 1.

**Rationale**: Starting with proven patterns avoids costly mid-development refactors.

**Key patterns adopted:**
- Route/Screen separation for testable, previewable UI
- Single UiState data class per screen
- Sealed Result type for error handling
- Repository interfaces in domain, implementations in data

---

## Typed Error Handling

**Decision**: Replace string-based error messages with a sealed `AppError` class.

**Rationale**: String errors lose type information and make error handling inconsistent. A sealed class enables exhaustive `when` expressions, testable error states, and localized error messages via string resources.

**Alternatives considered**:
- Keep string errors (rejected: not type-safe, hard to test)
- Use exceptions (rejected: breaks unidirectional data flow)

---

## Favorites with Room

**Decision**: Add a favorites feature allowing users to save cities locally.

**Rationale**: The brief did not explicitly request favorites, but it improves usability for a weather app. Users typically check the same cities repeatedly. Room provides offline persistence without network dependency.

**Why favorites when the brief didn't ask for it**: Weather apps are inherently repetitive use cases. Adding favorites demonstrates understanding of real user needs beyond the literal requirements, and shows proficiency with local persistence patterns (Room, Flow, repository abstraction).

**Alternatives considered**:
- DataStore (rejected: less suitable for relational data like cities)
- SharedPreferences (rejected: not suitable for lists of objects)
- Skip favorites entirely (rejected: missed opportunity to show persistence skills)

---

## Accessibility Support

**Decision**: Add TalkBack support with content descriptions, semantic grouping, and touch target sizing.

**Rationale**: Accessibility is a core quality attribute, not an optional feature. WCAG AA compliance demonstrates attention to inclusive design.

**Known gaps** (documented in `docs/TODO-accessibility-improvements.md`):
- Color contrast for some rating labels needs verification
- Keyboard navigation not fully tested
- Screen reader announcements for state changes could be improved

---

## Pull-to-Refresh with Timestamp

**Decision**: Add swipe-to-refresh and display relative "last updated" time.

**Rationale**: Weather data is time-sensitive. Users need confidence that data is fresh and a way to manually refresh without leaving the screen.

**Timestamp format**: Relative time ("5m ago") rather than absolute ("14:32") because:
- More immediately meaningful to users
- Avoids timezone confusion
- Common pattern in weather and feed apps

**Default activity**: Changed from `OUTDOOR_SIGHTSEEING` to `SKIING` (first in enum order) so the first chip appears selected on load.

---

## Scoring Correctness

### Surfing Score Disclaimer

**Decision**: Add disclaimer text rather than integrating Marine API.

**Problem**: Surfing scores show high values (e.g., 80) for landlocked cities like Albuquerque because the scoring uses wind/temperature/precipitation, not actual wave data.

**Options evaluated**:
1. **Integrate Open-Meteo Marine API** — Would provide wave height, period, and direction for coastal locations. Returns empty data for inland areas, enabling "unavailable" state. Rejected: Adds API complexity, error handling, and partial data scenarios. Overkill for a take-home exercise.
2. **Remove surfing entirely** — Simplest fix but reduces feature set. Rejected: Surfing is a valid use case for coastal users.
3. **Show disclaimer** — Keep current weather-based scoring but add visible disclaimer that scores are estimates based on weather conditions, not ocean data.

**Chosen approach**: Option 3 (disclaimer). The scoring still provides value for coastal users (good weather conditions correlate with better surfing days), and the disclaimer sets appropriate expectations. This balances honesty with pragmatism.

**Disclaimer text**: "Estimates based on weather conditions. For actual surf conditions, check local surf reports."

### Skiing Score Fix

**Decision**: Require snowfall for skiing scores above "Poor".

**Problem**: Current algorithm gives skiing score 45 ("Fair") for cold, calm days with zero snow. That's misleading.

**Fix**: If `snowfallSum < 1cm`, cap skiing score at maximum 20 (Poor rating). Cold weather without snow is not skiable.

**Rationale**: The Open-Meteo API does not provide snow depth (existing snow on ground), only snowfall (new snow). Without fresh snowfall data, we cannot assume there's skiable snow. Being conservative here is more honest than showing inflated scores.

---

## Architecture Decisions

### Route/Screen Pattern

**Decision**: Separate Route composables (ViewModel wiring) from Screen composables (stateless UI).

**Rationale**: 
- Screens are fully previewable with fake data
- Easier to test UI without ViewModel dependencies
- Clear separation of concerns

### UiState as Single Object

**Decision**: Each screen has one `UiState` data class containing all state.

**Rationale**: Unidirectional data flow with single source of truth. Avoids scattered `mutableStateOf` calls and makes state changes predictable.

### Repository Abstraction

**Decision**: Domain layer defines repository interfaces; data layer implements them.

**Rationale**: Clean Architecture dependency rule. Domain logic doesn't know about Retrofit or Room, enabling easier testing and future data source changes.

---

## UI Decisions

### Activity Chips with Fade Edge

**Decision**: Add a fade gradient on the right edge when chips are scrollable.

**Rationale**: The horizontal chip row can overflow on smaller screens. The fade provides a visual affordance that more content exists without adding clutter like dots or arrows.

### Color-Coded Ratings

**Decision**: Use semantic colors (green/lime/amber/red) for Excellent/Good/Fair/Poor.

**Rationale**: Immediate visual feedback without reading labels. Combined with text labels for accessibility (never rely on color alone).

### Ubuntu Font Family

**Decision**: Use Ubuntu font for branded typography.

**Rationale**: Distinctive, readable, and freely available. Differentiates the app from default Material typography.

---

## Testing Decisions

### JUnit 5 over JUnit 4

**Decision**: Use JUnit 5 with Jupiter engine.

**Rationale**: Better test lifecycle, nested tests, parameterized tests, and cleaner assertions. Industry standard for modern Kotlin projects.

### Turbine for Flow Testing

**Decision**: Use Turbine library for testing StateFlow emissions.

**Rationale**: Clean DSL for asserting flow emissions in sequence. Avoids manual collection and timeout handling.

### MockK over Mockito

**Decision**: Use MockK for mocking.

**Rationale**: First-class Kotlin support, better coroutine handling, cleaner syntax for suspending functions.


---

## Bug Fixes and Code Cleanup

### City Deduplication

**Decision**: Add `distinctBy { Triple(name, country, admin1) }` in CityMapper.

**Problem**: Open-Meteo API returns duplicate cities (same name/country/region but different IDs). Users see confusing duplicate entries like two "Zermatt, Switzerland".

**Fix**: Deduplicate at the mapper layer before domain models are created.

**Why at mapper, not repository or use case**: 
- Mapper is responsible for DTO → Domain transformation
- Keeps repository focused on API calls
- Use case shouldn't know about data layer quirks

### Chronological Day Sorting

**Decision**: Sort forecast days by date (chronological) instead of by activity score.

**Problem**: Original implementation sorted days by suitability score descending. When user switched activities, the entire list reordered, causing disorienting scroll behavior. Users reported "dates jumping to bottom".

**Fix**: 
- Changed `sortedByActivity` to `sortedBy { it.date }` 
- `bestDay` now uses `maxByOrNull` instead of `firstOrNull()` on sorted list
- Removed scroll-to-top LaunchedEffect (no longer needed)

**Rationale**: Dates should follow natural chronological order. Users expect Monday, Tuesday, Wednesday — not reordering based on scores. The "Best Day" badge highlights the optimal day without disrupting the list order.

### Unused Parameter Removal

**Decision**: Remove `onClearError` parameter from SearchScreen.

**Problem**: Parameter was passed from SearchRoute but never used in SearchScreen body. Error clearing happens automatically via `onQueryChanged` and `onRetry`.

**Fix**: Remove from SearchScreen signature, SearchRoute call site, and preview.

---

## App Icon and Splash Screen

### App Icon Redesign

**Decision**: Replace sun icon with gradient circle + location pin design.

**Rationale**: The app is about finding activities by location, not just weather. The location pin better represents the core use case. Gradient matches the premium SearchScreen hero illustration style.

**Design elements**:
- Blue gradient circle (#0062E1 → #00A1E0)
- White location pin icon centered
- Subtle glow and floating accent dots for depth
- Background color #0062E1

### AndroidX SplashScreen

**Decision**: Implement splash screen using `androidx.core:core-splashscreen:1.0.1`.

**Rationale**: 
- Provides consistent splash experience across Android versions
- Uses the app icon as animated icon, creating visual continuity
- Replaces the brief white flash on cold start

**Implementation**:
- Added splash theme extending `Theme.SplashScreen`
- Activity theme set to splash, transitions to main theme
- `installSplashScreen()` called before `super.onCreate()`

---

## Summary of Key Architectural Principles

| Principle | Implementation |
|-----------|----------------|
| **Separation of concerns** | Route (wiring) / Screen (stateless UI) / ViewModel (state) / UseCase (logic) / Repository (data) |
| **Single source of truth** | One UiState per screen, immutable data classes |
| **Error as data** | Sealed AppError class, not exceptions in UI layer |
| **Accessibility first** | Content descriptions on all interactive elements |
| **Testability** | Interfaces for dependencies, pure functions for logic |
| **Consistency** | Centralized dimensions, strings, colors |
