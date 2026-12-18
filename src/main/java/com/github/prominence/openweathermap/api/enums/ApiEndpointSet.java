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

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Preset host sets for OpenWeatherMap API calls.
 * See <a href="https://openweathermap.org/api/china-endpoints">regional endpoints for China</a>.
 * Request path, parameters, auth and response format stay the same; only the hostname changes.
 */
public enum ApiEndpointSet {

    /**
     * Default global hosts: {@code api.openweathermap.org} / {@code pro.openweathermap.org}.
     * History / maps / tiles use dedicated global hosts (OWM does not publish China mirrors for them).
     */
    GLOBAL(
            "https://api.openweathermap.org/",
            "https://pro.openweathermap.org/"
    ),

    /**
     * Recommended hosts when calling from China: {@code cn-api.openweathermap.org} / {@code cn-pro.openweathermap.org}.
     * Existing API keys work without extra subscription cost.
     */
    CHINA(
            "https://cn-api.openweathermap.org/",
            "https://cn-pro.openweathermap.org/"
    );

    private static final String HISTORY_URL = "https://history.openweathermap.org/";
    private static final String MAPS_URL = "https://maps.openweathermap.org/";
    private static final String TILE_URL = "https://tile.openweathermap.org/";

    private final Map<ApiVariant, String> baseUrls;

    ApiEndpointSet(String baseUrl, String proUrl) {
        final Map<ApiVariant, String> urls = new EnumMap<>(ApiVariant.class);
        urls.put(ApiVariant.BASE, baseUrl);
        urls.put(ApiVariant.PRO, proUrl);
        urls.put(ApiVariant.HISTORY, HISTORY_URL);
        urls.put(ApiVariant.MAPS, MAPS_URL);
        urls.put(ApiVariant.TILE, TILE_URL);
        this.baseUrls = Collections.unmodifiableMap(urls);
    }

    /**
     * @return unmodifiable map of hosts for every {@link ApiVariant}
     */
    public Map<ApiVariant, String> getBaseUrls() {
        return baseUrls;
    }

    /**
     * @param variant API host kind
     * @return base URL including trailing slash
     */
    public String getBaseUrl(ApiVariant variant) {
        return baseUrls.get(variant);
    }
}
