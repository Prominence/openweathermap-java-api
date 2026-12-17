# Migrating from 2.x to 3.0

`3.0` is a major rewrite. Expect compile breaks; behavior is close, but the public surface changed.

**Development policy:** 2.x was developed without AI assistance; 3.0 and later are developed with AI assistance.

## Requirements

| | 2.x | 3.0 |
|---|---|---|
| Java | 8+ | **17+** |
| Build of the library | Maven | Gradle (consumers unchanged) |
| Version | `2.4.x` | `3.0.0-SNAPSHOT` / `3.0.0` |

## Client construction

**2.x**
```java
OpenWeatherMapClient client = new OpenWeatherMapClient(apiKey);
client.setReadTimeout(1000);
client.setConnectionTimeout(1000);
```

**3.0 (simple)**
```java
OpenWeatherMapClient client = new OpenWeatherMapClient(apiKey);
```

**3.0 (full config)**
```java
OpenWeatherMapClient client = new OpenWeatherMapClient(
        ApiConfiguration.builder()
                .apiKey(apiKey)
                .defaultTimeoutSettings(new TimeoutSettings(1000, 1000))
                .build()
);
```

Per-request timeouts: `.withTimeoutSettings(new TimeoutSettings(...))` on a requester.

## Coordinates

`Coordinate.of(lat, lon)` → `new Coordinates(lat, lon)`  
(`com.github.prominence.openweathermap.api.model.generic.location.Coordinates`)

## Current weather and 5 day / 3-hour forecast

| 2.x | 3.0 |
|---|---|
| `.currentWeather().single().byCityName(...)` | `geocoding()` → `.currentWeather().byCoordinates(...)` |
| `.currentWeather().single().byCoordinate(...)` | `.currentWeather().byCoordinates(...)` |
| `.currentWeather().single().byZipCode(...)` / `byCityId(...)` | geocode first, then coordinates |
| `.currentWeather().multiple()...` | removed (geocoding + single requests) |
| `.forecast5Day3HourStep().byCityName(...)` / zip / id | `geocoding()` → `.byCoordinates(...)` |

Return type for current weather is now `CurrentWeather` (interface), not the old `Weather` class.

This matches OpenWeatherMap guidance: weather/forecast calls use `lat`/`lon`; built-in city/zip/id geocoding is deprecated. Use `client.geocoding()` for name/zip resolution.

## One Call

| 2.x | 3.0 line |
|---|---|
| `.oneCall()` → API 2.5 | deprecated; prefer `.oneCall4()` |
| `.oneCall3()` → API 3.0 | still available but **deprecated** (OWM deprecates 3.0); prefer `.oneCall4()` |
| — | 3.0 also: `.daySummary()`, `.overview()`, `.assistant()` |
| — | `.oneCall4()` → API 4.0 (current / timelines / alert + pagination) |
| `CurrentWeatherData` | 3.0: `OneCallCurrentForecast`; 4.0: `OneCall4CurrentResponse` etc. |
| `.byCoordinate(...)` | `.byCoordinates(...)` |
| daily `summary` | 3.0 only: `getDailyForecast().get(n).getSummary()` |

## Air pollution / forecasts

Fluent shape is similar, but:
* prefer `byCoordinates(...)` naming
* models moved under `model.*` with Jackson mapping
* XML/HTML terminators throw `UnsupportedOperationException` where OWM does not support that format

## Geocoding

New in 3.0 as a first-class API: `client.geocoding().direct()` / `.reverse()`.

## Response retrieval

`asJava()` / `asJSON()` still exist.

In 3.0 prefer passing units to the terminator:

```java
.retrieve().asJava(UnitSystem.METRIC);
.retrieve().asJSON(UnitSystem.METRIC);
```

Plain `asJava()` uses `UnitSystem.STANDARD`.

## Mapping

Manual JSON mappers were replaced with Jackson annotations + dedicated deserializers. Invalid humidity/percentage values are clamped to `[0, 100]` instead of always failing hard.

## Suggested migration steps

1. Bump dependency to `3.0.0-SNAPSHOT` (or `3.0.0` when released) and set language level to 17.
2. Replace client construction and timeout setup.
3. Replace `Coordinate` with `Coordinates`.
4. Fix current-weather call chains (`single()` removed).
5. Prefer `oneCall4()` for new One Call integrations; migrate existing `oneCall3()` callers when ready.
6. Re-run integration tests against a real API key where you rely on live responses.
