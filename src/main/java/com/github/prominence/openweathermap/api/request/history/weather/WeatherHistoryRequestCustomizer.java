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

package com.github.prominence.openweathermap.api.request.history.weather;

import com.github.prominence.openweathermap.api.model.history.WeatherHistoryResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.history.HistoryJsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.history.HistoryJsonRequestTerminator;

import java.time.OffsetDateTime;

import static com.github.prominence.openweathermap.api.request.RequestSettings.COUNT_PARAM;
import static com.github.prominence.openweathermap.api.request.RequestSettings.END_PARAM;
import static com.github.prominence.openweathermap.api.request.RequestSettings.START_PARAM;

/**
 * Customizer for Weather History requests.
 * {@code start}, {@code end} and {@code count} are optional (per OWM); {@code count} can replace {@code end}.
 */
public class WeatherHistoryRequestCustomizer {

    private final RequestSettings requestSettings;

    WeatherHistoryRequestCustomizer(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    /**
     * @param epochSeconds start of the period, unix time (UTC)
     */
    public WeatherHistoryRequestCustomizer start(long epochSeconds) {
        requestSettings.putRequestParameter(START_PARAM, Long.toString(epochSeconds));
        return this;
    }

    public WeatherHistoryRequestCustomizer start(OffsetDateTime start) {
        return start(start.toEpochSecond());
    }

    /**
     * @param epochSeconds end of the period, unix time (UTC)
     */
    public WeatherHistoryRequestCustomizer end(long epochSeconds) {
        requestSettings.putRequestParameter(END_PARAM, Long.toString(epochSeconds));
        return this;
    }

    public WeatherHistoryRequestCustomizer end(OffsetDateTime end) {
        return end(end.toEpochSecond());
    }

    /**
     * @param count number of hourly timestamps to return (can be used instead of {@code end})
     */
    public WeatherHistoryRequestCustomizer count(int count) {
        requestSettings.putRequestParameter(COUNT_PARAM, Integer.toString(count));
        return this;
    }

    public JsonApiTerminator<WeatherHistoryResponse> retrieve() {
        return new HistoryJsonRequestTerminator<>(requestSettings, WeatherHistoryResponse.class);
    }

    public JsonAsyncApiTerminator<WeatherHistoryResponse> retrieveAsync() {
        return new HistoryJsonAsyncRequestTerminator<>(requestSettings, WeatherHistoryResponse.class);
    }
}
