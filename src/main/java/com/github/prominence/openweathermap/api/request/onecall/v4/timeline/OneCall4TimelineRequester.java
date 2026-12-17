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

package com.github.prominence.openweathermap.api.request.onecall.v4.timeline;

import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4TimelineResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import lombok.NonNull;

import static com.github.prominence.openweathermap.api.request.RequestSettings.LATITUDE_PARAM;
import static com.github.prominence.openweathermap.api.request.RequestSettings.LONGITUDE_PARAM;

/**
 * Requester for One Call 4.0 timeline endpoints.
 *
 * @param <R> concrete timeline response type
 */
public class OneCall4TimelineRequester<R extends OneCall4TimelineResponse<?>> {

    private final RequestSettings requestSettings;
    private final Class<R> responseType;

    public OneCall4TimelineRequester(RequestSettings requestSettings, String urlPath, Class<R> responseType) {
        this.requestSettings = requestSettings;
        this.responseType = responseType;
        this.requestSettings.appendToURL(urlPath);
    }

    public OneCall4TimelineRequestCustomizer<R> byCoordinates(@NonNull Coordinates coordinates) {
        requestSettings.putRequestParameter(LATITUDE_PARAM, String.valueOf(coordinates.getLatitude()));
        requestSettings.putRequestParameter(LONGITUDE_PARAM, String.valueOf(coordinates.getLongitude()));
        return new OneCall4TimelineRequestCustomizer<>(requestSettings, responseType);
    }

    /**
     * Follow an absolute {@code next} / {@code prev} URL returned by a previous timeline response.
     * The URL is used as-is (already includes query parameters and API key).
     */
    public OneCall4TimelineRequestCustomizer<R> byPaginationUrl(@NonNull String absoluteUrl) {
        requestSettings.setAbsoluteRequestUrl(absoluteUrl);
        return new OneCall4TimelineRequestCustomizer<>(requestSettings, responseType);
    }
}
