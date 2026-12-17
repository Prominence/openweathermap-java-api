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

package com.github.prominence.openweathermap.api.request.onecall.overview;

import com.github.prominence.openweathermap.api.model.onecall.overview.OneCallWeatherOverview;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.onecall.OneCallJsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.onecall.OneCallJsonRequestTerminator;
import lombok.NonNull;

import java.time.LocalDate;

import static com.github.prominence.openweathermap.api.request.RequestSettings.DATE_PARAM;

/**
 * Customizer for One Call 3.0 {@code /overview}.
 */
public class OneCallOverviewRequestCustomizer {

    private final RequestSettings requestSettings;

    OneCallOverviewRequestCustomizer(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    /**
     * Date for the overview ({@code YYYY-MM-DD}). Today and tomorrow only; defaults to today.
     */
    public OneCallOverviewRequestCustomizer date(@NonNull LocalDate date) {
        requestSettings.putRequestParameter(DATE_PARAM, date.toString());
        return this;
    }

    public JsonApiTerminator<OneCallWeatherOverview> retrieve() {
        return new OneCallJsonRequestTerminator<>(requestSettings, OneCallWeatherOverview.class);
    }

    public JsonAsyncApiTerminator<OneCallWeatherOverview> retrieveAsync() {
        return new OneCallJsonAsyncRequestTerminator<>(requestSettings, OneCallWeatherOverview.class);
    }
}
