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

package com.github.prominence.openweathermap.api.request.forecast.free;

import com.github.prominence.openweathermap.api.ApiTest;
import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.enums.Language;
import com.github.prominence.openweathermap.api.enums.UnitSystem;
import com.github.prominence.openweathermap.api.exception.NoDataFoundException;
import com.github.prominence.openweathermap.api.model.forecast.free.FiveDaysThreeHoursForecast;
import com.github.prominence.openweathermap.api.model.forecast.free.ThreeHourWeather;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class FiveDayThreeHourStepForecastIntegrationTest extends ApiTest {

    @Test
    public void testBuilder_ShouldGenerateExpectedUrl_whenCalledWithValidData() {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();
        when(httpClient.executeGetRequest(urlCaptor.capture())).thenReturn("{}");

        final FiveDaysThreeHoursForecast actual = new OpenWeatherMapClient(configuration)
                .forecast5Day3HourStep()
                .byCoordinates(new Coordinates(53.54, 27.34))
                .language(Language.ENGLISH)
                .retrieve()
                .asJava();

        assertNotNull(actual);
        assertEquals(
                "https://api.openweathermap.org/data/2.5/forecast?mode=json&lon=27.34&units=standard&lang=en&lat=53.54&appid=apiKeyValue",
                urlCaptor.getValue()
        );
    }

    @Test
    public void whenGetForecastByCoordinatesRequestAsJava_thenReturnNotNull() {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        final FiveDaysThreeHoursForecast forecast = getClient()
                .forecast5Day3HourStep()
                .byCoordinates(new Coordinates(53.9, 27.57))
                .language(Language.ENGLISH)
                .count(15)
                .retrieve()
                .asJava();

        assertNotNull(forecast);
        assertNotNull(forecast.getLocation());
        assertNotNull(forecast.getWeatherForecasts());
        for (ThreeHourWeather weatherForecast : forecast.getWeatherForecasts()) {
            assertNotNull(weatherForecast.getWeatherStates());
            assertNotNull(weatherForecast.getForecastTime());
            assertNotNull(weatherForecast.getTemperature());
            assertNotNull(weatherForecast.getAtmosphericPressure());
            assertNotNull(weatherForecast.getHumidity());
            assertNotNull(weatherForecast.getWind());
        }
    }

    @Test
    public void whenGetForecastByCoordinatesRequestAsJSON_thenReturnNotNull() {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        final String forecastJson = getClient()
                .forecast5Day3HourStep()
                .byCoordinates(new Coordinates(53.9, 27.57))
                .language(Language.SPANISH)
                .count(15)
                .retrieve()
                .asJSON(UnitSystem.IMPERIAL);

        assertTrue(forecastJson.startsWith("{"));
    }

    @Test
    public void whenGetForecastByCoordinatesRequestAsXML_thenReturnNotNull() {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        final String forecastXml = getClient()
                .forecast5Day3HourStep()
                .byCoordinates(new Coordinates(53.9, 27.57))
                .language(Language.ENGLISH)
                .retrieve()
                .asXML(UnitSystem.METRIC);

        assertTrue(forecastXml.startsWith("<"));
    }

    @Test
    public void whenGetForecastByCoordinatesAsyncRequestAsJava_thenReturnNotNull() throws ExecutionException, InterruptedException {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        final CompletableFuture<FiveDaysThreeHoursForecast> forecastFuture = getClient()
                .forecast5Day3HourStep()
                .byCoordinates(new Coordinates(53.9, 27.57))
                .language(Language.ENGLISH)
                .count(15)
                .retrieveAsync()
                .asJava();

        assertNotNull(forecastFuture);
        assertNotNull(forecastFuture.get());
    }

    @Test
    public void whenRequestForecastForInvalidLocation_thenThrowAnException() {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        assertThrows(NoDataFoundException.class, () ->
                getClient()
                        .forecast5Day3HourStep()
                        .byCoordinates(new Coordinates(999, 999))
                        .retrieve()
                        .asJava()
        );
    }
}
