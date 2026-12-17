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

package com.github.prominence.openweathermap.api.request.onecall.current;

import com.github.prominence.openweathermap.api.ApiTest;
import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.enums.Language;
import com.github.prominence.openweathermap.api.enums.UnitSystem;
import com.github.prominence.openweathermap.api.exception.InvalidAuthTokenException;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import com.github.prominence.openweathermap.api.model.onecall.current.OneCallCurrentForecast;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CurrentWeatherOneCallApi3IntegrationTest extends ApiTest {

    @Test
    public void testBuilder_ShouldGenerateExpectedUrl_whenCalledWithValidData() {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();
        when(httpClient.executeGetRequest(urlCaptor.capture())).thenReturn("{}");

        new OpenWeatherMapClient(configuration)
                .oneCall3()
                .current()
                .byCoordinates(new Coordinates(53.54, 27.34))
                .language(Language.ENGLISH)
                .retrieve()
                .asJava();

        final String url = urlCaptor.getValue();
        assertTrue(url.startsWith("https://api.openweathermap.org/data/3.0/onecall?"));
        assertTrue(url.contains("appid=apiKeyValue"));
        assertTrue(url.contains("lat=53.54"));
        assertTrue(url.contains("lon=27.34"));
        assertTrue(url.contains("lang=en"));
        assertTrue(url.contains("units=standard"));
        assertTrue(url.contains("mode=json"));
    }

    @Test
    public void whenRetrieveCurrentOneCall3ResponseAsJava_thenSummaryIsMapped() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();
        when(httpClient.executeGetRequest(anyString())).thenReturn(readResource("/responses/valid/onecall-current.json"));

        final OneCallCurrentForecast forecast = new OpenWeatherMapClient(configuration)
                .oneCall3()
                .current()
                .byCoordinates(new Coordinates(53.54, 27.34))
                .language(Language.ENGLISH)
                .retrieve()
                .asJava();

        assertNotNull(forecast);
        assertNotNull(forecast.getDailyForecast());
        assertNotNull(forecast.getDailyForecast().get(0).getSummary());
    }

    @Test
    public void whenRetrieveCurrentOneCall3ResponseAsJava_live_thenOk() {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        Assumptions.assumeTrue(System.getenv(RUN_ONE_CALL) != null, "Skipping one-call API calls.");

        final OneCallCurrentForecast forecast = getClient()
                .oneCall3()
                .current()
                .byCoordinates(new Coordinates(53.54, 27.34))
                .language(Language.ENGLISH)
                .retrieve()
                .asJava();

        assertNotNull(forecast);
        assertNotNull(forecast.getDailyForecast().get(0).getSummary());
    }

    @Test
    public void whenRetrieveCurrentOneCall3AsyncResponseAsJava_live_thenOk() throws ExecutionException, InterruptedException {
        Assumptions.assumeTrue(System.getenv(OPENWEATHER_API_KEY) != null, "Api key is not set, skip.");
        Assumptions.assumeTrue(System.getenv(RUN_ONE_CALL) != null, "Skipping one-call API calls.");

        final OneCallCurrentForecast forecast = getClient()
                .oneCall3()
                .current()
                .byCoordinates(new Coordinates(53.54, 27.34))
                .language(Language.ENGLISH)
                .retrieveAsync()
                .asJava()
                .get();

        assertNotNull(forecast);
        assertNotNull(forecast.getDailyForecast().get(0).getSummary());
    }

    @Test
    public void whenRequestOneCall3WithInvalidApiKey_thenThrowAnException() {
        final HttpClient httpClient = mock(HttpClient.class);
        when(httpClient.executeGetRequest(anyString())).thenThrow(InvalidAuthTokenException.class);
        final OpenWeatherMapClient client = new OpenWeatherMapClient(ApiConfiguration.builder()
                .apiKey("invalidKey")
                .httpClient(httpClient)
                .build());
        assertThrows(InvalidAuthTokenException.class, () ->
                client.oneCall3()
                        .current()
                        .byCoordinates(new Coordinates(53.54, 27.34))
                        .language(Language.ENGLISH)
                        .retrieve()
                        .asJSON(UnitSystem.METRIC)
        );
    }

    private static String readResource(String path) throws IOException {
        try (InputStream inputStream = Objects.requireNonNull(
                CurrentWeatherOneCallApi3IntegrationTest.class.getResourceAsStream(path))) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
