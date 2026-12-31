# Documented Assumptions

This document captures the assumptions made during development of ActivityWeatherForecast. These demonstrate engineering judgment where requirements were open-ended.

## Product Assumptions

| Assumption | Rationale |
|------------|-----------|
| **Single location per search** | User searches for one city at a time. Comparing multiple cities is out of scope. |
| **7-day forecast only** | Open-Meteo provides 7-day forecasts. Historical data or longer ranges not needed. |
| **No user accounts** | Take-home scope. Favorites stored locally (Room database). |
| **Portrait only** | Simplifies UI. Landscape is out of scope. |
| **English only** | No localization for take-home. |
| **Favorite cities** | Users can save cities locally for quick access. Limited to recent/favorites list. |

## Activity Suitability Assumptions

| Activity | Key Factors | Assumption |
|----------|-------------|------------|
| **Skiing** | Snow, temperature, wind | Assumes user is near a ski resort. Snow precipitation + temp < 2°C = snow. No actual snow depth data from Open-Meteo free tier. |
| **Surfing** | Wind speed, rain, temperature | No wave data available. Wind 15-30 km/h used as proxy for rideable conditions. Assumes coastal location. |
| **Outdoor Sightseeing** | Rain, temperature, UV, wind | Comfortable range: 10-28°C, no rain, UV < 8, wind < 30 km/h. |
| **Indoor Sightseeing** | Inverse of outdoor | Bad outdoor weather = good indoor day. Always at least "Fair" since indoor is always possible. |

### Why These Activities?

The brief specified these four activities. In a real product, I would clarify:
- Should activities be configurable by the user?
- Are there regional activity preferences (e.g., hiking, cycling)?
- Should "Not Applicable" be shown for impossible activities (skiing in tropical cities)?

For this exercise, all four activities are shown for all locations, with scores reflecting actual suitability.

## Technical Assumptions

| Assumption | Rationale |
|------------|-----------|
| **Debounced search (300ms)** | Geocoding API called after 300ms pause on each keystroke. Reduces API calls while providing responsive feedback. |
| **Minimum query length (2 chars)** | Single character searches are too broad; API returns no results for 1 char anyway. |
| **Fuzzy/prefix search is server-side** | Open-Meteo Geocoding API handles prefix matching and some fuzzy matching (e.g., "joburg" → "Johannesburg"). No local fuzzy search implementation needed. Verified via API testing. |
| **Stale result prevention** | New queries cancel in-flight searches via `flatMapLatest`; results are also only applied if the query hasn't changed, as a safety net against race conditions. |
| **No offline mode** | Weather data is time-sensitive; caching stale forecasts adds complexity without value. |
| **Timezone handling** | Forecasts displayed for the searched location's local time. |
| **API errors show retry option** | Network failures are transient; user can retry. |
| **No API key required** | Open-Meteo free tier doesn't require authentication. |
| **Missing weather values default to 0** | Open-Meteo can return null or omit values (e.g. precipitation probability) for some locations. The mapper defaults missing values to 0 instead of crashing, so partial responses still produce a forecast. |

### Search Behavior (Verified from Open-Meteo Documentation)

From the [Geocoding API docs](https://open-meteo.com/en/docs/geocoding-api):

- Two characters match an exact name
- Three or more characters use normalized prefix matching
- Matching is case-insensitive and diacritic-insensitive
- Characters must match the beginning of an indexed name
- Empty and single-character searches return no results

**Tested examples:**
- `cape` → Cape Town, Cape Coast, Cape Coral (prefix match)
- `joburg` → Johannesburg (fuzzy match via indexed alias)

## Scoring Algorithm

### Factor Weights

| Factor | Weight | Notes |
|--------|--------|-------|
| Temperature | 30% | Distance from ideal range for activity |
| Precipitation | 30% | Rain probability and amount |
| Wind | 20% | Speed relative to activity tolerance |
| UV Index | 10% | For outdoor activities only |
| Cloud cover | 10% | Secondary comfort factor |

### Score to Label Mapping

| Score Range | Label | Color | Meaning |
|-------------|-------|-------|---------|
| 80-100 | Excellent | Green | Perfect conditions, go ahead |
| 60-79 | Good | Blue | Good conditions, recommended |
| 40-59 | Fair | Yellow/Amber | Possible, but not ideal |
| 0-39 | Poor | Red | Not recommended |

### Display Strategy

- **Overview screen**: Animated score ring with numeric score, plus "Best day" badge
- **Detail screen**: Full breakdown with score factors and activity comparison cards
- **Rationale**: Numeric scores provide precision; visual badges (Best Day) add quick scannability

## UI/UX Assumptions

| Assumption | Rationale |
|------------|-----------|
| **Progress bars show relative suitability** | Visual comparison is faster than reading numbers |
| **"Best day" shown per activity** | Actionable insight - tells user when to plan |
| **Color coding matches labels** | Reinforces meaning for quick scanning |
| **Detail screen shows "why"** | Transparency builds trust in the algorithm |

## Out of Scope (Explicitly Excluded)

- Multi-city comparison
- Push notifications for weather changes
- User accounts and cloud sync
- Historical weather data
- Activity-specific location suggestions (e.g., nearby ski resorts)
- Accessibility beyond standard Android guidelines (screen reader support included)
- Tablet/landscape layouts
- Dark mode (nice-to-have if time permits)

## Open Questions (Would Ask Product Manager)

1. Should we hide activities that are geographically impossible (skiing in Sahara)?
2. What happens when the API is unavailable for extended periods?
3. Should favorites sync across devices (requires backend)?
4. Are there compliance requirements for weather data attribution?
