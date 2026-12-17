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

package com.github.prominence.openweathermap.api.request.onecall.summary;

import com.github.prominence.openweathermap.api.enums.Language;
import com.github.prominence.openweathermap.api.model.onecall.summary.OneCallDaySummary;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.onecall.OneCallJsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.onecall.OneCallJsonRequestTerminator;
import lombok.NonNull;

import java.time.ZoneOffset;

import static com.github.prominence.openweathermap.api.request.RequestSettings.TIMEZONE_PARAM;

/**
 * Customizer for One Call 3.0 {@code /day_summary}.
 */
public class OneCallDaySummaryRequestCustomizer {

    private final RequestSettings requestSettings;

    OneCallDaySummaryRequestCustomizer(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    public OneCallDaySummaryRequestCustomizer language(Language language) {
        requestSettings.setLanguage(language);
        return this;
    }

    /**
     * Manual timezone override in {@code ±HH:MM} form when OWM auto-detection is wrong.
     */
    public OneCallDaySummaryRequestCustomizer timezone(@NonNull String tzOffset) {
        requestSettings.putRequestParameter(TIMEZONE_PARAM, tzOffset);
        return this;
    }

    public OneCallDaySummaryRequestCustomizer timezone(@NonNull ZoneOffset zoneOffset) {
        return timezone(zoneOffset.getId().replace("Z", "+00:00"));
    }

    public JsonApiTerminator<OneCallDaySummary> retrieve() {
        return new OneCallJsonRequestTerminator<>(requestSettings, OneCallDaySummary.class);
    }

    public JsonAsyncApiTerminator<OneCallDaySummary> retrieveAsync() {
        return new OneCallJsonAsyncRequestTerminator<>(requestSettings, OneCallDaySummary.class);
    }
}
