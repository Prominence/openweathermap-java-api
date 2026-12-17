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

package com.github.prominence.openweathermap.api.enums;

import com.github.prominence.openweathermap.api.OpenWeatherMapClient;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.core.net.HttpClient;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiEndpointSetTest {

    @Test
    void chinaPreset_ShouldMapBothVariants() {
        assertEquals("https://cn-api.openweathermap.org/", ApiEndpointSet.CHINA.getBaseUrl(ApiVariant.BASE));
        assertEquals("https://cn-pro.openweathermap.org/", ApiEndpointSet.CHINA.getBaseUrl(ApiVariant.PRO));
    }

    @Test
    void chinaEndpoints_ShouldBeUsedInRequestUrl() {
        final HttpClient httpClient = mock(HttpClient.class);
        final ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        when(httpClient.executeGetRequest(urlCaptor.capture())).thenReturn("{}");

        new OpenWeatherMapClient(ApiConfiguration.builder()
                .apiKey("apiKeyValue")
                .chinaEndpoints()
                .httpClient(httpClient)
                .build())
                .currentWeather()
                .byCoordinates(new Coordinates(31.23, 121.47))
                .retrieve()
                .asJava();

        assertTrue(urlCaptor.getValue().startsWith("https://cn-api.openweathermap.org/data/2.5/weather?"));
    }
}
