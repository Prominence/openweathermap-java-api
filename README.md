# OpenWeatherMap Java API [![CI][ci-shield]][ci-link] [![codecov][codecov-shield]][codecov-link] [![FOSSA Status][FOSSA-shield]][FOSSA-link]
Java API for OpenWeatherMap services.

**Requires Java 17+.** Current release: **`3.0.0`**. Development line: `3.0.1-SNAPSHOT` (`dev`).

### Development policy
* **2.x** (`master` / published `2.4.x`) was developed without AI assistance.
* **3.0 and later** are developed with AI assistance.

### Implemented features
Free:
* Current weather data
* 5 day / 3-hour forecast
* One Call API 4 (recommended); One Call API 3 deprecated
* Air pollution
* Geocoding API

Paid:
* Hourly Forecast 4 days
* Daily Forecast 16 days
* Climatic Forecast 30 days
* Solar Radiation API
* Road Risk API
* Weather History API (hourly, `weatherHistory()`) - Professional+
* Accumulated Parameters API (temperature / precipitation, `accumulatedParameters()`) - Professional+
* Statistical Weather Data API (yearly / monthly / daily, `statisticalWeather()`) - Enterprise
* Weather Maps 2.0 and radar (PNG tiles, `weatherMaps()`) - paid plans

Other:
* Weather Maps 1.0 (PNG tiles, `weatherMaps().classic(...)`) is available for all plans
* Configurable timeouts / HTTP client via `ApiConfiguration`
* China regional endpoints (`cn-api` / `cn-pro`) via `.chinaEndpoints()`

### Quick start

```java
OpenWeatherMapClient client = new OpenWeatherMapClient(API_TOKEN);

CurrentWeather weather = client
        .currentWeather()
        .byCoordinates(new Coordinates(53.9, 27.57))
        .language(Language.ENGLISH)
        .retrieve()
        .asJava(UnitSystem.METRIC);
```

History, statistics and maps:

```java
WeatherHistoryResponse history = client.weatherHistory()
        .byCoordinates(new Coordinates(53.9, 27.57))
        .start(1578384000L).end(1578470400L)   // or .start(...).count(24)
        .retrieve().asJava(UnitSystem.METRIC);

List<AccumulatedTemperature> temp = client.accumulatedParameters().temperature()
        .byCoordinates(coordinates).start(1578384000L).end(1578470400L).threshold(10).retrieve().asJava();

StatisticalWeatherPeriodResponse day = client.statisticalWeather().daily()
        .byCoordinates(coordinates).month(2).day(11).retrieve().asJava();

byte[] png = client.weatherMaps().classic(WeatherMapLayer.TEMPERATURE, 3, 4, 5).retrieve().asBytes();
```

Not supported: Weather Maps 3.0 (OpenWeather JavaScript SDK only, no REST API) and Climate Indices
(Enterprise, no public REST API).

City names and zip codes: resolve via `geocoding()`, then pass coordinates.
OWM deprecated built-in city/zip/id lookup for Current Weather and 5 day / 3-hour forecast.

### Maven coordinates

```xml
<dependency>
    <groupId>com.github.prominence</groupId>
    <artifactId>openweathermap-api</artifactId>
    <version>3.0.1-SNAPSHOT</version>
</dependency>
```

Snapshot repository: `https://central.sonatype.com/repository/maven-snapshots/`

### Gradle coordinates

```groovy
implementation 'com.github.prominence:openweathermap-api:3.0.1-SNAPSHOT'
```

### Documentation
* [3.0.0 usage](docs/Release_3.0.0.md)
* [3.0.1-SNAPSHOT notes](docs/SNAPSHOT.md)
* [Migration from 2.x to 3.0](docs/Migration_2.x_to_3.0.md)
* [2.4.3](docs/Release_2.4.3.md) (latest 2.x)
* Earlier releases: [2.4.2](docs/Release_2.4.2.md), [2.4.1](docs/Release_2.4.1.md), [2.4.0](docs/Release_2.4.0.md), …

### Will be implemented later
Weather Stations, Weather Triggers, and various historical/bulk paid products.

### License
MIT

[ci-shield]: https://github.com/Prominence/openweathermap-java-api/actions/workflows/ci.yml/badge.svg?branch=master
[ci-link]: https://github.com/Prominence/openweathermap-java-api/actions/workflows/ci.yml

[codecov-shield]: https://codecov.io/gh/Prominence/openweathermap-java-api/branch/master/graph/badge.svg
[codecov-link]: https://codecov.io/gh/Prominence/openweathermap-java-api

[FOSSA-shield]: https://app.fossa.com/api/projects/git%2Bgithub.com%2FProminence%2Fopenweathermap-java-api.svg?type=shield
[FOSSA-link]: https://app.fossa.com/projects/git%2Bgithub.com%2FProminence%2Fopenweathermap-java-api?ref=badge_shield
