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

package com.github.prominence.openweathermap.api.request.history.statistical;

import com.github.prominence.openweathermap.api.model.statistical.StatisticalWeatherPeriodResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.history.HistoryJsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.history.HistoryJsonRequestTerminator;

public class StatisticalMonthlyRequestCustomizer {

    private final RequestSettings requestSettings;

    StatisticalMonthlyRequestCustomizer(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    /**
     * @param month month number, 1-12
     */
    public StatisticalMonthlyRequestCustomizer month(int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be in range 1-12.");
        }
        requestSettings.putRequestParameter("month", Integer.toString(month));
        return this;
    }

    public JsonApiTerminator<StatisticalWeatherPeriodResponse> retrieve() {
        validate();
        return new HistoryJsonRequestTerminator<>(requestSettings, StatisticalWeatherPeriodResponse.class);
    }

    public JsonAsyncApiTerminator<StatisticalWeatherPeriodResponse> retrieveAsync() {
        validate();
        return new HistoryJsonAsyncRequestTerminator<>(requestSettings, StatisticalWeatherPeriodResponse.class);
    }

    private void validate() {
        if (!requestSettings.getRequestParameters().containsKey("month")) {
            throw new IllegalStateException("'month' must be specified.");
        }
    }
}
