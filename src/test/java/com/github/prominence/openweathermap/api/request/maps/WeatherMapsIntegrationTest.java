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

package com.github.prominence.openweathermap.api.request.maps;

import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.enums.WeatherMapLayer;
import com.github.prominence.openweathermap.api.enums.WeatherMapOperation;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WeatherMapsIntegrationTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G'};

    private final HttpClient httpClient = mock(HttpClient.class);
    private final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    private final OpenWeatherMapClient client = new OpenWeatherMapClient(
            ApiConfiguration.builder().apiKey("apiKeyValue").httpClient(httpClient).build());

    @Test
    void classicTile_ShouldUseTileHost() {
        when(httpClient.executeGetRequestForBytes(urlCaptor.capture())).thenReturn(PNG);

        final byte[] actual = client.weatherMaps().classic(WeatherMapLayer.TEMPERATURE, 3, 4, 5).retrieve().asBytes();

        assertArrayEquals(PNG, actual);
        assertEquals("https://tile.openweathermap.org/map/temp_new/3/4/5.png?appid=apiKeyValue", urlCaptor.getValue());
    }

    @Test
    void classicTile_ShouldBuildUrlWithoutRequest() {
        final String url = client.weatherMaps().classic(WeatherMapLayer.CLOUDS, 1, 0, 0).retrieve().asURL();

        assertEquals("https://tile.openweathermap.org/map/clouds_new/1/0/0.png?appid=apiKeyValue", url);
    }

    @Test
    void weatherTile_ShouldUseMapsHostWithDate() {
        when(httpClient.executeGetRequestForBytes(urlCaptor.capture())).thenReturn(PNG);

        final byte[] actual = client.weatherMaps().weather(WeatherMapOperation.PAC0, 2, 1, 1).date(1578384000L)
                .retrieve().asBytes();

        assertArrayEquals(PNG, actual);
        final String url = urlCaptor.getValue();
        assertTrue(url.startsWith("https://maps.openweathermap.org/maps/2.0/weather/PAC0/2/1/1?"), url);
        assertTrue(url.contains("date=1578384000"), url);
        assertTrue(url.contains("appid=apiKeyValue"), url);
    }

    @Test
    void weatherTile_ShouldOmitDateWhenNotSet() {
        final String url = client.weatherMaps().weather(WeatherMapOperation.CL, 2, 1, 1).retrieve().asURL();

        assertEquals("https://maps.openweathermap.org/maps/2.0/weather/CL/2/1/1?appid=apiKeyValue", url);
    }

    @Test
    void radarTile_ShouldUseMapsHostWithTm() throws ExecutionException, InterruptedException {
        when(httpClient.executeGetRequestForBytes(urlCaptor.capture())).thenReturn(PNG);

        final byte[] actual = client.weatherMaps().radar(4, 5, 6).timestamp(1578384000L).retrieveAsync().asBytes().get();

        assertArrayEquals(PNG, actual);
        final String url = urlCaptor.getValue();
        assertTrue(url.startsWith("https://maps.openweathermap.org/maps/2.0/radar/4/5/6?"), url);
        assertTrue(url.contains("tm=1578384000"), url);
    }
}
