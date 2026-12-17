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

package com.github.prominence.openweathermap.api.request.geocoding.direct;

import com.github.prominence.openweathermap.api.request.RequestSettings;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.github.prominence.openweathermap.api.request.RequestSettings.QUERY_VALUE_PARAM;
import static com.github.prominence.openweathermap.api.request.RequestSettings.ZIP_PARAM;

public class DirectGeocodingRequester {
    private final RequestSettings requestSettings;

    public DirectGeocodingRequester(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    /**
     * Direct geocoding by city name.
     *
     * @param cityName city name
     */
    public DirectGeocodingRequestCustomizer byLocationName(String cityName) {
        return byLocationName(cityName, null, null);
    }

    /**
     * Direct geocoding by city name and country code.
     *
     * @param cityName    city name
     * @param countryCode ISO 3166 country code
     */
    public DirectGeocodingRequestCustomizer byLocationName(String cityName, String countryCode) {
        return byLocationName(cityName, null, countryCode);
    }

    /**
     * Direct geocoding by city name, optional state code (USA), and country code.
     * Blank parts are omitted from the {@code q} parameter as per
     * <a href="https://openweathermap.org/api/geocoding-api">Geocoding API</a>.
     *
     * @param cityName    city name
     * @param stateCode   state code (USA only), may be {@code null}
     * @param countryCode ISO 3166 country code, may be {@code null}
     */
    public DirectGeocodingRequestCustomizer byLocationName(String cityName, String stateCode, String countryCode) {
        Objects.requireNonNull(cityName, "cityName");
        requestSettings.appendToURL("direct");
        requestSettings.putRequestParameter(QUERY_VALUE_PARAM, joinQueryParts(cityName, stateCode, countryCode));
        return new DirectGeocodingRequestCustomizer(requestSettings);
    }

    public ZipCodeGeocodingRequestCustomizer byZipCode(String zipCode, String countryCode) {
        Objects.requireNonNull(zipCode, "zipCode");
        Objects.requireNonNull(countryCode, "countryCode");
        requestSettings.appendToURL("zip");
        requestSettings.putRequestParameter(ZIP_PARAM, zipCode + "," + countryCode);
        return new ZipCodeGeocodingRequestCustomizer(requestSettings);
    }

    private static String joinQueryParts(String... parts) {
        return Arrays.stream(parts)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .collect(Collectors.joining(","));
    }
}
