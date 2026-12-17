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

package com.github.prominence.openweathermap.api.request.onecall;

import com.github.prominence.openweathermap.api.ApiTest;
import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.conf.TimeoutSettings;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.enums.UnitSystem;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import com.github.prominence.openweathermap.api.model.onecall.assistant.OneCallAssistantResponse;
import com.github.prominence.openweathermap.api.model.onecall.overview.OneCallWeatherOverview;
import com.github.prominence.openweathermap.api.model.onecall.summary.OneCallDaySummary;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class OneCall3ExtendedIntegrationTest extends ApiTest {

    private static final Coordinates COORDS = new Coordinates(39.099724, -94.578331);

    @Test
    public void daySummary_buildsUrlAndMapsFixture() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture()))
                .thenReturn(readResource("/responses/valid/onecall3-day-summary.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final OneCallDaySummary summary = new OpenWeatherMapClient(configuration)
                .oneCall3()
                .daySummary()
                .byCoordinatesAndDate(COORDS, LocalDate.of(2020, 3, 4))
                .timezone(ZoneOffset.ofHours(2))
                .retrieve()
                .asJava(UnitSystem.STANDARD);

        final String url = urlCaptor.getValue();
        assertTrue(url.contains("/data/3.0/onecall/day_summary?"));
        assertTrue(url.contains("date=2020-03-04"));
        assertTrue(url.contains("tz=%2B02%3A00") || url.contains("tz=+02:00"));
        assertNotNull(summary.getTemperature().getMax());
        assertEquals(0, summary.getPrecipitation().getTotal().intValue());
    }

    @Test
    public void overview_buildsUrlAndMapsFixture() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture()))
                .thenReturn(readResource("/responses/valid/onecall3-overview.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final OneCallWeatherOverview overview = new OpenWeatherMapClient(configuration)
                .oneCall3()
                .overview()
                .byCoordinates(new Coordinates(51.509865, -0.118092))
                .date(LocalDate.of(2024, 5, 13))
                .retrieve()
                .asJava(UnitSystem.METRIC);

        assertTrue(urlCaptor.getValue().contains("/data/3.0/onecall/overview?"));
        assertTrue(urlCaptor.getValue().contains("date=2024-05-13"));
        assertTrue(overview.getWeatherOverview().contains("overcast"));
    }

    @Test
    public void assistant_postsWithApiKeyHeader() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        final ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executePostRequest(urlCaptor.capture(), bodyCaptor.capture()))
                .thenReturn(readResource("/responses/valid/onecall3-assistant.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final OneCallAssistantResponse response = new OpenWeatherMapClient(configuration)
                .oneCall3()
                .assistant()
                .prompt("What's weather like in London?")
                .asJava();

        assertTrue(urlCaptor.getValue().startsWith("https://api.openweathermap.org/assistant/session"));
        assertTrue(bodyCaptor.getValue().contains("London"));
        assertEquals("d47d2211-f1cf-409c-8297-617d74945571", response.getSessionId());
        assertNotNull(response.getAnswer());
        verify(httpClient).setRequestHeaders(org.mockito.ArgumentMatchers.argThat(
                headers -> "apiKeyValue".equals(headers.get("X-Api-Key"))));
    }

    @Test
    public void live_daySummary_ok() {
        Assumptions.assumeTrue(isLiveApiEnabled(), "Api key is not set, skip.");
        Assumptions.assumeTrue(isOneCallLiveEnabled(), "Skipping one-call API calls.");

        final OneCallDaySummary summary = liveClient()
                .oneCall3()
                .daySummary()
                .byCoordinatesAndDate(COORDS, LocalDate.of(2020, 3, 4))
                .retrieve()
                .asJava(UnitSystem.METRIC);

        assertEquals("2020-03-04", summary.getDate());
        assertNotNull(summary.getTemperature());
        assertNotNull(summary.getTemperature().getMax());
    }

    @Test
    public void live_overview_ok() {
        Assumptions.assumeTrue(isLiveApiEnabled(), "Api key is not set, skip.");
        Assumptions.assumeTrue(isOneCallLiveEnabled(), "Skipping one-call API calls.");

        final OneCallWeatherOverview overview = liveClient()
                .oneCall3()
                .withTimeoutSettings(new TimeoutSettings(5000, 30000))
                .overview()
                .byCoordinates(new Coordinates(51.5, -0.1))
                .retrieve()
                .asJava(UnitSystem.METRIC);

        assertNotNull(overview.getWeatherOverview());
        assertFalse(overview.getWeatherOverview().isBlank());
    }

    @Test
    public void live_assistant_ok() {
        Assumptions.assumeTrue(isLiveApiEnabled(), "Api key is not set, skip.");
        Assumptions.assumeTrue(isOneCallLiveEnabled(), "Skipping one-call API calls.");

        final OpenWeatherMapClient client = liveClient();
        final OneCallAssistantResponse first = client
                .oneCall3()
                .withTimeoutSettings(new TimeoutSettings(5000, 60000))
                .assistant()
                .prompt("What's the weather like in London?")
                .asJava();

        assertNotNull(first.getAnswer());
        assertFalse(first.getAnswer().isBlank());
        assertNotNull(first.getSessionId());

        final OneCallAssistantResponse second = client
                .oneCall3()
                .withTimeoutSettings(new TimeoutSettings(5000, 60000))
                .assistant()
                .session(first.getSessionId())
                .prompt("Do I need an umbrella tomorrow?")
                .asJava();

        assertNotNull(second.getAnswer());
        assertEquals(first.getSessionId(), second.getSessionId());
    }

    private static OpenWeatherMapClient liveClient() {
        return new OpenWeatherMapClient(ApiConfiguration.builder()
                .apiKey(System.getenv(OPENWEATHER_API_KEY))
                .defaultTimeoutSettings(new TimeoutSettings(5000, 30000))
                .build());
    }

    @Test
    public void assistant_resumesSession() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executePostRequest(urlCaptor.capture(), anyString()))
                .thenReturn(readResource("/responses/valid/onecall3-assistant.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        new OpenWeatherMapClient(configuration)
                .oneCall3()
                .assistant()
                .session("d47d2211-f1cf-409c-8297-617d74945571")
                .prompt("Do I need a hat?")
                .asJava();

        assertTrue(urlCaptor.getValue().contains("/assistant/session/d47d2211-f1cf-409c-8297-617d74945571"));
    }

    private static String readResource(String path) throws IOException {
        try (InputStream inputStream = Objects.requireNonNull(
                OneCall3ExtendedIntegrationTest.class.getResourceAsStream(path))) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
