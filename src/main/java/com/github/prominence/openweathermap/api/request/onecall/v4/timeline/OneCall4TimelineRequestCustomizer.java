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

import com.github.prominence.openweathermap.api.enums.Language;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4TimelineResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.onecall.OneCallJsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.onecall.OneCallJsonRequestTerminator;

import static com.github.prominence.openweathermap.api.request.RequestSettings.COUNT_PARAM;
import static com.github.prominence.openweathermap.api.request.RequestSettings.START_PARAM;

/**
 * Customizer for One Call 4.0 timeline requests.
 *
 * @param <R> concrete timeline response type
 */
public class OneCall4TimelineRequestCustomizer<R extends OneCall4TimelineResponse<?>> {

    private final RequestSettings requestSettings;
    private final Class<R> responseType;

    OneCall4TimelineRequestCustomizer(RequestSettings requestSettings, Class<R> responseType) {
        this.requestSettings = requestSettings;
        this.responseType = responseType;
    }

    public OneCall4TimelineRequestCustomizer<R> language(Language language) {
        requestSettings.setLanguage(language);
        return this;
    }

    /**
     * UTC unix timestamp used as the timeline starting point (OWM {@code start} parameter).
     * When omitted, the API defaults to the current UTC time.
     */
    public OneCall4TimelineRequestCustomizer<R> start(long unixSeconds) {
        requestSettings.putRequestParameter(START_PARAM, String.valueOf(unixSeconds));
        return this;
    }

    /**
     * Optional page size hint ({@code cnt}), as used in OWM pagination URLs.
     */
    public OneCall4TimelineRequestCustomizer<R> count(int cnt) {
        if (cnt < 1) {
            throw new IllegalArgumentException("cnt must be >= 1");
        }
        requestSettings.putRequestParameter(COUNT_PARAM, String.valueOf(cnt));
        return this;
    }

    public JsonApiTerminator<R> retrieve() {
        return new OneCallJsonRequestTerminator<>(requestSettings, responseType);
    }

    public JsonAsyncApiTerminator<R> retrieveAsync() {
        return new OneCallJsonAsyncRequestTerminator<>(requestSettings, responseType);
    }
}
