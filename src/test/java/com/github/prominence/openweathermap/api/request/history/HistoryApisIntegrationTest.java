/*
 * Copyright (c) 2021-present Alexey Zinchenko
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.github.prominence.openweathermap.api.request.history;

import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.enums.UnitSystem;
import com.github.prominence.openweathermap.api.enums.WeatherCondition;
import com.github.prominence.openweathermap.api.model.accumulated.AccumulatedPrecipitation;
import com.github.prominence.openweathermap.api.model.accumulated.AccumulatedTemperature;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import com.github.prominence.openweathermap.api.model.history.WeatherHistoryRecord;
import com.github.prominence.openweathermap.api.model.history.WeatherHistoryResponse;
import com.github.prominence.openweathermap.api.model.statistical.StatisticalWeatherPeriodResponse;
import com.github.prominence.openweathermap.api.model.statistical.StatisticalWeatherYearResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HistoryApisIntegrationTest {

    private static final Coordinates COORDINATES = new Coordinates(53.54, 27.34);

    private final HttpClient httpClient = mock(HttpClient.class);
    private final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    private final OpenWeatherMapClient client = new OpenWeatherMapClient(
            ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build());

    private void respondWith(String resource) throws IOException {
        try (var in = getClass().getResourceAsStream("/responses/valid/" + resource)) {
            when(httpClient.executeGetRequest(urlCaptor.capture()))
                    .thenReturn(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private void assertUrl(String prefix, String... params) {
        final String url = urlCaptor.getValue();
        assertTrue(url.startsWith(prefix), url);
        for (String param : params) {
            assertTrue(url.contains(param), param + " missing in " + url);
        }
    }

    @Test
    void weatherHistory_ShouldUseHistoryHostAndMapResponse() throws IOException {
        respondWith("weather-history.json");

        final WeatherHistoryResponse actual = client.weatherHistory().byCoordinates(COORDINATES)
                .start(1578384000L).end(1578470400L).retrieve().asJava();

        assertUrl("https://history.openweathermap.org/data/2.5/history/city?",
                "type=hour", "start=1578384000", "end=1578470400", "lat=53.54", "lon=27.34", "appid=apiKeyValue");
        assertEquals(4298960L, actual.getCityId());
        assertEquals(2, actual.getRecords().size());
        final WeatherHistoryRecord first = actual.getRecords().get(0);
        assertEquals(1578384000L, first.getTime().toEpochSecond());
        assertEquals(74, first.getMain().getHumidityPercentage());
        assertEquals(WeatherCondition.RAIN_LIGHT, first.getWeatherStates().get(0));
        assertEquals(90, first.getClouds().getCoveragePercentage());
        assertEquals(new BigDecimal("0.5"), first.getRain().getOneHourLevel());
        assertEquals(new BigDecimal("1.2"), actual.getRecords().get(1).getRain().getThreeHourLevel());
    }

    @Test
    void weatherHistory_ShouldSendCountAndUnits() throws IOException {
        respondWith("weather-history.json");

        client.weatherHistory().byCoordinates(COORDINATES).start(1578384000L).count(2).retrieve().asJava(UnitSystem.METRIC);

        assertUrl("https://history.openweathermap.org/data/2.5/history/city?", "cnt=2", "units=metric", "type=hour");
        assertTrue(!urlCaptor.getValue().contains("end="));
    }

    @Test
    void weatherHistory_ShouldAllowOptionalTimeParams() throws IOException {
        respondWith("weather-history.json");

        client.weatherHistory().byCoordinates(COORDINATES).retrieve().asJava();

        assertUrl("https://history.openweathermap.org/data/2.5/history/city?",
                "type=hour", "lat=53.54", "lon=27.34", "appid=apiKeyValue");
        assertTrue(!urlCaptor.getValue().contains("start="));
        assertTrue(!urlCaptor.getValue().contains("end="));
        assertTrue(!urlCaptor.getValue().contains("cnt="));
    }

    @Test
    void weatherHistory_ShouldWorkAsync() throws IOException, ExecutionException, InterruptedException {
        respondWith("weather-history.json");

        final WeatherHistoryResponse actual = client.weatherHistory().byCoordinates(COORDINATES)
                .start(1578384000L).end(1578470400L).retrieveAsync().asJava().get();

        assertEquals(2, actual.getCount());
    }

    @Test
    void accumulatedTemperature_ShouldMapArrayResponse() throws IOException {
        respondWith("accumulated-temperature.json");

        final List<AccumulatedTemperature> actual = client.accumulatedParameters().temperature()
                .byCoordinates(COORDINATES).start(1L).end(2L).threshold(10).retrieve().asJava();

        assertUrl("https://history.openweathermap.org/data/2.5/history/accumulated_temperature?",
                "start=1", "end=2", "threshold=10.0", "lat=53.54");
        assertEquals(2, actual.size());
        assertEquals("2019-01-01", actual.get(0).getDate());
        assertEquals(new BigDecimal("12.5"), actual.get(0).getTemperature());
        assertEquals(24, actual.get(0).getCount());
    }

    @Test
    void accumulatedPrecipitation_ShouldMapArrayResponse() throws IOException, ExecutionException, InterruptedException {
        respondWith("accumulated-precipitation.json");

        final List<AccumulatedPrecipitation> actual = client.accumulatedParameters().precipitation()
                .byCoordinates(COORDINATES).start(1L).end(2L).retrieveAsync().asJava().get();

        assertUrl("https://history.openweathermap.org/data/2.5/history/accumulated_precipitation?", "start=1", "end=2");
        assertEquals(new BigDecimal("1.5"), actual.get(0).getPrecipitation());
    }

    @Test
    void accumulated_ShouldRequireStartAndEnd() {
        assertThrows(IllegalStateException.class,
                () -> client.accumulatedParameters().precipitation().byCoordinates(COORDINATES).start(1L).retrieve());
    }

    @Test
    void statisticalYearly_ShouldMapResultArray() throws IOException {
        respondWith("statistical-year.json");

        final StatisticalWeatherYearResponse actual = client.statisticalWeather().yearly()
                .byCoordinates(COORDINATES).retrieve().asJava();

        assertUrl("https://history.openweathermap.org/data/2.5/aggregated/year?", "lat=53.54");
        assertEquals(2, actual.getResult().size());
        assertEquals(2, actual.getResult().get(1).getDay());
        assertEquals(new BigDecimal("5.1"), actual.getResult().get(0).getTemperature().getMean());
        assertEquals(30, actual.getResult().get(0).getWind().getNumberOfObservations());
    }

    @Test
    void statisticalMonthly_ShouldMapResultObject() throws IOException {
        respondWith("statistical-month.json");

        final StatisticalWeatherPeriodResponse actual = client.statisticalWeather().monthly()
                .byCoordinates(COORDINATES).month(2).retrieve().asJava();

        assertUrl("https://history.openweathermap.org/data/2.5/aggregated/month?", "month=2");
        assertEquals(2, actual.getResult().getMonth());
        assertEquals(new BigDecimal("9.9"), actual.getResult().getPressure().getRecordMax());
    }

    @Test
    void statisticalDaily_ShouldMapResultObject() throws IOException {
        respondWith("statistical-day.json");

        final StatisticalWeatherPeriodResponse actual = client.statisticalWeather().daily()
                .byCoordinates(COORDINATES).month(2).day(11).retrieve().asJava();

        assertUrl("https://history.openweathermap.org/data/2.5/aggregated/day?", "month=2", "day=11");
        assertEquals(11, actual.getResult().getDay());
    }

    @Test
    void statistical_ShouldValidateArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> client.statisticalWeather().monthly().byCoordinates(COORDINATES).month(13));
        assertThrows(IllegalStateException.class,
                () -> client.statisticalWeather().monthly().byCoordinates(COORDINATES).retrieve());
        assertThrows(IllegalStateException.class,
                () -> client.statisticalWeather().daily().byCoordinates(COORDINATES).month(2).retrieve());
    }
}
