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

import com.github.prominence.openweathermap.api.enums.ApiVariant;
import com.github.prominence.openweathermap.api.request.RequestSettings;

import java.time.OffsetDateTime;

import static com.github.prominence.openweathermap.api.request.RequestSettings.DATE_PARAM;

public class MapTileRequestCustomizer {
    static final String RADAR_TIME_PARAM = "tm";

    private final RequestSettings requestSettings;
    private final ApiVariant variant;

    MapTileRequestCustomizer(RequestSettings requestSettings, ApiVariant variant) {
        this.requestSettings = requestSettings;
        this.variant = variant;
    }

    /**
     * Weather Maps 2.0 only: date of the tile, unix time (UTC).
     */
    public MapTileRequestCustomizer date(long epochSeconds) {
        requestSettings.putRequestParameter(DATE_PARAM, Long.toString(epochSeconds));
        return this;
    }

    public MapTileRequestCustomizer date(OffsetDateTime date) {
        return date(date.toEpochSecond());
    }

    /**
     * Radar only: tile time ({@code tm}), unix time (UTC).
     */
    public MapTileRequestCustomizer timestamp(long epochSeconds) {
        requestSettings.putRequestParameter(RADAR_TIME_PARAM, Long.toString(epochSeconds));
        return this;
    }

    public MapTileRequestCustomizer timestamp(OffsetDateTime time) {
        return timestamp(time.toEpochSecond());
    }

    public MapTileRequestTerminator retrieve() {
        return new MapTileRequestTerminator(requestSettings, variant);
    }

    public MapTileAsyncRequestTerminator retrieveAsync() {
        return new MapTileAsyncRequestTerminator(new MapTileRequestTerminator(requestSettings, variant));
    }
}
