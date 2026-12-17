### Development policy
* **2.x** was developed without AI assistance.
* **3.0 and later** (this SNAPSHOT line) are developed with AI assistance.

### Implemented features
* Current weather data
* 5 day / 3-hour forecast
* One Call API 4 (`oneCall4()`) — recommended
* One Call API 3 (`oneCall3()`, legacy `oneCall()`) — deprecated upstream
* Air pollution
* Geocoding API
* Hourly Forecast 4 days
* Daily Forecast 16 days
* Climatic Forecast 30 days
* Solar Radiation API
* Road Risk API
* Weather History API (`weatherHistory()`, hourly, Professional+)
* Accumulated Parameters API (`accumulatedParameters().temperature()` / `.precipitation()`, Professional+)
* Statistical Weather Data API (`statisticalWeather().yearly()` / `.monthly()` / `.daily()`, Enterprise)
* Weather Maps 1.0 (all plans), Weather Maps 2.0 and radar (paid plans) as PNG tiles via `weatherMaps()`
  (`asURL()` / `asBytes()`)
* Request timeout settings via `ApiConfiguration`

### Not supported
* Weather Maps 3.0 - available only through the OpenWeather JavaScript SDK (no REST API).
* Climate Indices - Enterprise-only, no public REST API.

History, accumulated, statistical and maps requests use dedicated hosts
(`history.`, `maps.` and `tile.openweathermap.org`; see `ApiVariant.HISTORY` / `MAPS` / `TILE`).
Custom `ApiConfiguration.baseUrls(...)` maps must now contain these variants as well.

Accumulated and statistical monthly/daily use staged fluent types so required
parameters (`start`/`end`, `month`/`day`) must be set before `retrieve()` is available
at compile time. Weather History time filters remain optional (as in OWM).

### Requirements
* Java 17+
* OpenWeatherMap API key

### Maven coordinates

```xml
<dependency>
    <groupId>com.github.prominence</groupId>
    <artifactId>openweathermap-api</artifactId>
    <version>3.0.0-SNAPSHOT</version>
</dependency>
```

```xml
<repositories>
    <repository>
        <id>oss.sonatype.org-snapshot</id>
        <url>https://oss.sonatype.org/content/repositories/snapshots</url>
        <releases><enabled>false</enabled></releases>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>
```

### Gradle coordinates

```groovy
implementation 'com.github.prominence:openweathermap-api:3.0.0-SNAPSHOT'

repositories {
    maven {
        url 'https://oss.sonatype.org/content/repositories/snapshots'
        mavenContent { snapshotsOnly() }
    }
}
```

### How to use

Create a client with an API key:

```java
OpenWeatherMapClient client = new OpenWeatherMapClient(API_TOKEN);
```

Or with full configuration (timeouts, custom HTTP client, base URLs):

```java
ApiConfiguration configuration = ApiConfiguration.builder()
        .apiKey(API_TOKEN)
        .defaultTimeoutSettings(new TimeoutSettings(1000, 1000))
        .build();

OpenWeatherMapClient client = new OpenWeatherMapClient(configuration);
```

#### Regional endpoints (China)

Same API key, paths and responses; only hostnames change
([OWM China endpoints](https://openweathermap.org/api/china-endpoints)):

```java
OpenWeatherMapClient client = new OpenWeatherMapClient(
        ApiConfiguration.builder()
                .apiKey(API_TOKEN)
                .chinaEndpoints() // cn-api / cn-pro
                .build()
);
```

Or explicitly: `.endpointSet(ApiEndpointSet.CHINA)` / `.endpointSet(ApiEndpointSet.GLOBAL)`.

Available entry points:
* `currentWeather()`
* `forecast5Day3HourStep()`
* `oneCall4()` / deprecated `oneCall3()` / deprecated `oneCall()`
* `airPollution()`
* `geocoding()`
* `forecastHourly4Days()`
* `forecastDaily16Days()`
* `climaticForecast30Days()`
* `solarRadiation()`
* `roadRisk()`

Common customizers:
* `.language(Language.RUSSIAN)`
* `.unitSystem(UnitSystem.METRIC)` / `IMPERIAL` / `STANDARD`
* `.withTimeoutSettings(new TimeoutSettings(...))` on requesters

Output forms (sync and async where available):
* `asJava()`
* `asJSON()`
* `asXML()` / `asHTML()` for APIs that support them

See also: [Migration from 2.x to 3.0](Migration_2.x_to_3.0.md).

#### Current weather

OWM expects coordinates (`lat`/`lon`). City names and zip codes should go through Geocoding API first
(built-in `q` / `zip` / `id` lookup is deprecated upstream).

```java
CurrentWeather weather = client
        .currentWeather()
        .byCoordinates(new Coordinates(53.9, 27.57))
        .language(Language.RUSSIAN)
        .retrieve()
        .asJava(UnitSystem.METRIC);
```

#### 5 day / 3-hour forecast

Same as current weather: only coordinates (built-in city/zip/id lookup is deprecated upstream).

```java
FiveDaysThreeHoursForecast forecast = client
        .forecast5Day3HourStep()
        .byCoordinates(new Coordinates(53.9, 27.57))
        .language(Language.ENGLISH)
        .retrieve()
        .asJava(UnitSystem.METRIC);
```

#### One Call API 4

```java
OneCall4CurrentResponse current = client
        .oneCall4()
        .current()
        .byCoordinates(new Coordinates(51.5, -0.1))
        .language(Language.ENGLISH)
        .retrieve()
        .asJava(UnitSystem.METRIC);

OneCall4DailyResponse daily = client
        .oneCall4()
        .daily()
        .byCoordinates(new Coordinates(51.5, -0.1))
        .retrieve()
        .asJava();

if (daily.hasNext()) {
    daily = client.oneCall4()
            .daily()
            .byPaginationUrl(daily.getNextUrl())
            .retrieve()
            .asJava();
}

// or collect several next pages:
List<OneCall4DailyResponse> pages = OneCall4Pages.collectNext(
        daily,
        url -> client.oneCall4().daily().byPaginationUrl(url).retrieve().asJava(),
        5);

OneCall4Alert alert = client
        .oneCall4()
        .alert("8B46C632-DCA7-44D7-8BDF-02445621BAFF")
        .retrieve()
        .asJava();
```

Also: `.minutely()`, `.fifteenMinutes()`, `.hourly()`, timeline `.start(...)` / `.count(...)`.

#### One Call API 3 (deprecated)

```java
OneCallCurrentForecast forecast = client
        .oneCall3()
        .current()
        .byCoordinates(new Coordinates(53.54, 27.34))
        .language(Language.ENGLISH)
        .retrieve()
        .asJava();

String daySummary = forecast.getDailyForecast().get(0).getSummary();
```

Historical / day summary / overview / AI assistant:

```java
client.oneCall3()
        .historical()
        .byCoordinateAndTimestamp(new Coordinates(53.54, 27.34), 1609459200L)
        .retrieve()
        .asJava();

OneCallDaySummary aggregated = client.oneCall3()
        .daySummary()
        .byCoordinatesAndDate(new Coordinates(39.1, -94.58), LocalDate.of(2020, 3, 4))
        .timezone("+02:00")
        .retrieve()
        .asJava();

OneCallWeatherOverview overview = client.oneCall3()
        .overview()
        .byCoordinates(new Coordinates(51.5, -0.1))
        .date(LocalDate.now())
        .retrieve()
        .asJava(UnitSystem.METRIC);

OneCallAssistantResponse chat = client.oneCall3()
        .assistant()
        .prompt("What's the weather in London?")
        .asJava();

chat = client.oneCall3()
        .assistant()
        .session(chat.getSessionId())
        .prompt("Do I need a hat?")
        .asJava();
```

#### Air pollution

```java
client.airPollution()
        .current()
        .byCoordinates(new Coordinates(53.54, 27.34))
        .retrieve()
        .asJava();
```

Also: `.forecast()`, `.historical().byCoordinateAndPeriod(...)`.

#### Geocoding

```java
client.geocoding()
        .direct()
        .byLocationName("Minsk", "BY")
        .retrieve()
        .asJava();
```

```java
client.geocoding()
        .reverse()
        .byCoordinates(new Coordinates(53.9, 27.57))
        .retrieve()
        .asJava();
```

#### Paid forecasts / specialty APIs

```java
client.forecastHourly4Days().byCoordinates(coords).retrieve().asJava();
client.forecastDaily16Days().byCoordinates(coords).retrieve().asJava();
client.climaticForecast30Days().byCoordinates(coords).retrieve().asJava();
client.solarRadiation().current().byCoordinates(coords).retrieve().asJava();
client.roadRisk().byTrackPoints(trackPoints).retrieve().asJava();
```
