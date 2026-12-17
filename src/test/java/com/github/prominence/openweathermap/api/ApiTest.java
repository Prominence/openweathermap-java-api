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

package com.github.prominence.openweathermap.api;

import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import org.junit.jupiter.api.BeforeAll;

import java.util.Optional;

public class ApiTest {
    public static final String OPENWEATHER_API_KEY = "OPENWEATHER_API_KEY";
    public static final String RUN_ONE_CALL = "RUN_ONE_CALL";
    private static OpenWeatherMapClient client;

    @BeforeAll
    public static void retrieveApiKey() {
        String apiKey = Optional.ofNullable(System.getenv(OPENWEATHER_API_KEY))
                .orElse("PLEASE SET OPENWEATHER_API_KEY ENV VAR!");
        client = new OpenWeatherMapClient(ApiConfiguration.builder().apiKey(apiKey).build());
    }

    protected static OpenWeatherMapClient getClient() {
        return client;
    }

    protected static boolean isLiveApiEnabled() {
        final String key = System.getenv(OPENWEATHER_API_KEY);
        return key != null && !key.isBlank();
    }

    protected static boolean isOneCallLiveEnabled() {
        return System.getenv(RUN_ONE_CALL) != null;
    }
}
