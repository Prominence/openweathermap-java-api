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

package com.github.prominence.openweathermap.api.request.history.accumulated;

import com.github.prominence.openweathermap.api.model.accumulated.AccumulatedTemperature;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.history.HistoryJsonListAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.history.HistoryJsonListRequestTerminator;

import java.time.OffsetDateTime;
import java.util.List;

import static com.github.prominence.openweathermap.api.request.RequestSettings.END_PARAM;
import static com.github.prominence.openweathermap.api.request.RequestSettings.START_PARAM;

/**
 * Customizer for accumulated temperature requests. Both {@code start} and {@code end} are required.
 */
public class AccumulatedTemperatureRequestCustomizer {

    private final RequestSettings requestSettings;

    AccumulatedTemperatureRequestCustomizer(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    /**
     * @param epochSeconds start of the period, unix time (UTC)
     */
    public AccumulatedTemperatureRequestCustomizer start(long epochSeconds) {
        requestSettings.putRequestParameter(START_PARAM, Long.toString(epochSeconds));
        return this;
    }

    public AccumulatedTemperatureRequestCustomizer start(OffsetDateTime start) {
        return start(start.toEpochSecond());
    }

    /**
     * @param epochSeconds end of the period, unix time (UTC)
     */
    public AccumulatedTemperatureRequestCustomizer end(long epochSeconds) {
        requestSettings.putRequestParameter(END_PARAM, Long.toString(epochSeconds));
        return this;
    }

    public AccumulatedTemperatureRequestCustomizer end(OffsetDateTime end) {
        return end(end.toEpochSecond());
    }

    /**
     * @param threshold temperature threshold; only values above it are accumulated
     */
    public AccumulatedTemperatureRequestCustomizer threshold(double threshold) {
        requestSettings.putRequestParameter("threshold", String.valueOf(threshold));
        return this;
    }

    public JsonApiTerminator<List<AccumulatedTemperature>> retrieve() {
        validate();
        return new HistoryJsonListRequestTerminator<>(requestSettings, AccumulatedTemperature[].class);
    }

    public JsonAsyncApiTerminator<List<AccumulatedTemperature>> retrieveAsync() {
        validate();
        return new HistoryJsonListAsyncRequestTerminator<>(requestSettings, AccumulatedTemperature[].class);
    }

    private void validate() {
        if (!requestSettings.getRequestParameters().containsKey(START_PARAM)
                || !requestSettings.getRequestParameters().containsKey(END_PARAM)) {
            throw new IllegalStateException("Both 'start' and 'end' must be specified.");
        }
    }
}
