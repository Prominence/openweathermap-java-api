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

package com.github.prominence.openweathermap.api.request.onecall.v4;

import com.github.prominence.openweathermap.api.ApiTest;
import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.enums.Language;
import com.github.prominence.openweathermap.api.enums.UnitSystem;
import com.github.prominence.openweathermap.api.enums.WeatherCondition;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4Alert;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4CurrentResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4DailyResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4FifteenMinuteResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4HourlyResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4MinutelyResponse;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class OneCall4IntegrationTest extends ApiTest {

    private static final Coordinates LONDON = new Coordinates(51.5, -0.1);

    @Test
    public void current_buildsExpectedUrl() {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();
        when(httpClient.executeGetRequest(urlCaptor.capture())).thenReturn("{}");

        new OpenWeatherMapClient(configuration)
                .oneCall4()
                .current()
                .byCoordinates(LONDON)
                .language(Language.ENGLISH)
                .retrieve()
                .asJava();

        final String url = urlCaptor.getValue();
        assertTrue(url.startsWith("https://api.openweathermap.org/data/4.0/onecall/current?"));
        assertTrue(url.contains("appid=apiKeyValue"));
        assertTrue(url.contains("lat=51.5"));
        assertTrue(url.contains("lon=-0.1"));
        assertTrue(url.contains("lang=en"));
        assertTrue(url.contains("units=standard"));
    }

    @Test
    public void current_mapsFixture() throws IOException {
        final OneCall4CurrentResponse response = clientWithFixture("/responses/valid/onecall4-current.json")
                .oneCall4()
                .current()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava(UnitSystem.METRIC);

        assertNotNull(response.getCurrent());
        assertEquals(WeatherCondition.CLEAR, response.getCurrent().getWeatherStates().get(0));
        assertEquals(2, response.getCurrent().getAlertIdsOrEmpty().size());
        assertEquals("Europe/London", response.getTimezone().getId());
    }

    @Test
    public void minutely_buildsExpectedUrlAndMapsFixture() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture())).thenReturn(readResource("/responses/valid/onecall4-1min.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final OneCall4MinutelyResponse response = new OpenWeatherMapClient(configuration)
                .oneCall4()
                .minutely()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava();

        assertTrue(urlCaptor.getValue().contains("/data/4.0/onecall/timeline/1min?"));
        assertEquals(2, response.getData().size());
        assertEquals(0, BigDecimal.ZERO.compareTo(response.getData().get(0).getPrecipitation()));
    }

    @Test
    public void fifteenMinutes_mapsPaginationNext() throws IOException {
        final OneCall4FifteenMinuteResponse response = clientWithFixture("/responses/valid/onecall4-15min.json")
                .oneCall4()
                .fifteenMinutes()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava();

        assertTrue(response.hasNext());
        assertFalse(response.hasPrev());
        assertTrue(response.getNextUrl().contains("/timeline/15min?"));
        assertEquals(1, response.getData().size());
    }

    @Test
    public void hourly_followsPaginationUrlAsAbsoluteRequest() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture()))
                .thenReturn(readResource("/responses/valid/onecall4-1h.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final String paginationUrl =
                "https://api.openweathermap.org/data/4.0/onecall/timeline/1h?lat=51.5000&lon=-0.1000&start=1777524000&appid=apiKeyValue";

        final OneCall4HourlyResponse response = new OpenWeatherMapClient(configuration)
                .oneCall4()
                .hourly()
                .byPaginationUrl(paginationUrl)
                .retrieve()
                .asJava();

        assertEquals(paginationUrl, urlCaptor.getValue());
        assertTrue(response.hasNext());
        assertTrue(response.hasPrev());
        assertNotNull(response.getData().get(0).getRainOneHour());
    }

    @Test
    public void daily_mapsFixtureWithStartParam() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture()))
                .thenReturn(readResource("/responses/valid/onecall4-1day.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final OneCall4DailyResponse response = new OpenWeatherMapClient(configuration)
                .oneCall4()
                .daily()
                .byCoordinates(LONDON)
                .start(1777460400L)
                .retrieve()
                .asJava();

        assertTrue(urlCaptor.getValue().contains("/timeline/1day?"));
        assertTrue(urlCaptor.getValue().contains("start=1777460400"));
        assertNotNull(response.getData().get(0).getTemperature());
        assertNotNull(response.getData().get(0).getMoonPhase());
        assertTrue(response.hasNext());
        assertTrue(response.hasPrev());
    }

    @Test
    public void daily_acceptsRainAsObjectOrNumber() throws IOException {
        final OneCall4DailyResponse response = clientWithFixture("/responses/valid/onecall4-1day-rain-object.json")
                .oneCall4()
                .daily()
                .byCoordinates(LONDON)
                .count(10)
                .retrieve()
                .asJava();

        assertEquals(0, new BigDecimal("1.5").compareTo(response.getData().get(0).getRain()));
        assertEquals(0, new BigDecimal("2.25").compareTo(response.getData().get(0).getSnow()));
    }

    @Test
    public void daily_countParamInUrl() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture())).thenReturn("{}");
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        new OpenWeatherMapClient(configuration)
                .oneCall4()
                .daily()
                .byCoordinates(LONDON)
                .count(10)
                .retrieve()
                .asJava();

        assertTrue(urlCaptor.getValue().contains("cnt=10"));
    }

    @Test
    public void pages_collectNext() throws IOException {
        final OneCall4DailyResponse first = clientWithFixture("/responses/valid/onecall4-1day.json")
                .oneCall4()
                .daily()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava();

        final AtomicInteger fetches = new AtomicInteger();
        final List<OneCall4DailyResponse> pages = OneCall4Pages.collectNext(first, url -> {
            fetches.incrementAndGet();
            try {
                return clientWithFixture("/responses/valid/onecall4-1day-rain-object.json")
                        .oneCall4()
                        .daily()
                        .byPaginationUrl(url)
                        .retrieve()
                        .asJava();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }, 2);

        assertEquals(2, pages.size());
        assertEquals(1, fetches.get());
        assertFalse(pages.get(1).hasNext());
    }

    @Test
    public void live_current_ok() {
        Assumptions.assumeTrue(isLiveApiEnabled(), "Api key is not set, skip.");
        Assumptions.assumeTrue(isOneCallLiveEnabled(), "Skipping one-call API calls.");

        final OneCall4CurrentResponse response = getClient()
                .oneCall4()
                .current()
                .byCoordinates(LONDON)
                .language(Language.ENGLISH)
                .retrieve()
                .asJava(UnitSystem.METRIC);

        assertNotNull(response.getCurrent());
        assertNotNull(response.getCurrent().getTemperature());
        assertNotNull(response.getTimezone());
    }

    @Test
    public void live_timelines_and_pagination_ok() {
        Assumptions.assumeTrue(isLiveApiEnabled(), "Api key is not set, skip.");
        Assumptions.assumeTrue(isOneCallLiveEnabled(), "Skipping one-call API calls.");

        final OneCall4MinutelyResponse minutely = getClient()
                .oneCall4()
                .minutely()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava();
        assertNotNull(minutely.getData());
        assertFalse(minutely.getData().isEmpty());

        final OneCall4FifteenMinuteResponse fifteen = getClient()
                .oneCall4()
                .fifteenMinutes()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava(UnitSystem.METRIC);
        assertNotNull(fifteen.getData());
        assertFalse(fifteen.getData().isEmpty());

        final OneCall4HourlyResponse hourly = getClient()
                .oneCall4()
                .hourly()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava(UnitSystem.METRIC);
        assertNotNull(hourly.getData());
        assertFalse(hourly.getData().isEmpty());

        OneCall4DailyResponse daily = getClient()
                .oneCall4()
                .daily()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava(UnitSystem.METRIC);
        assertNotNull(daily.getData());
        assertFalse(daily.getData().isEmpty());

        if (daily.hasNext()) {
            daily = getClient()
                    .oneCall4()
                    .daily()
                    .byPaginationUrl(daily.getNextUrl())
                    .retrieve()
                    .asJava(UnitSystem.METRIC);
            assertNotNull(daily.getData());
            assertFalse(daily.getData().isEmpty());
        }
    }

    @Test
    public void live_alert_ok_whenPresent() {
        Assumptions.assumeTrue(isLiveApiEnabled(), "Api key is not set, skip.");
        Assumptions.assumeTrue(isOneCallLiveEnabled(), "Skipping one-call API calls.");

        final OneCall4CurrentResponse current = getClient()
                .oneCall4()
                .current()
                .byCoordinates(LONDON)
                .retrieve()
                .asJava();

        Assumptions.assumeTrue(
                current.getCurrent() != null && !current.getCurrent().getAlertIdsOrEmpty().isEmpty(),
                "No alerts for London right now, skip alert live check.");

        final String alertId = current.getCurrent().getAlertIdsOrEmpty().get(0);
        final OneCall4Alert alert = getClient()
                .oneCall4()
                .alert(alertId)
                .retrieve()
                .asJava();

        assertNotNull(alert.getId());
        assertNotNull(alert.getSenderName());
    }

    @Test
    public void alert_buildsPathAndMapsFixture() throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture()))
                .thenReturn(readResource("/responses/valid/onecall4-alert.json"));
        final ApiConfiguration configuration = ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build();

        final String alertId = "8B46C632-DCA7-44D7-8BDF-02445621BAFF";
        final OneCall4Alert alert = new OpenWeatherMapClient(configuration)
                .oneCall4()
                .alert(alertId)
                .retrieve()
                .asJava();

        assertTrue(urlCaptor.getValue().contains("/data/4.0/onecall/alert/" + alertId));
        assertEquals("METEO-FRANCE", alert.getSenderName());
        assertEquals(2, alert.getDescriptions().size());
        assertEquals("Thunderstorm", alert.getTags().get(0));
    }

    private OpenWeatherMapClient clientWithFixture(String resourcePath) throws IOException {
        final HttpClient httpClient = mock(HttpClient.class);
        when(httpClient.executeGetRequest(anyString())).thenReturn(readResource(resourcePath));
        return new OpenWeatherMapClient(ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build());
    }

    private static String readResource(String path) throws IOException {
        try (InputStream inputStream = Objects.requireNonNull(
                OneCall4IntegrationTest.class.getResourceAsStream(path))) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
