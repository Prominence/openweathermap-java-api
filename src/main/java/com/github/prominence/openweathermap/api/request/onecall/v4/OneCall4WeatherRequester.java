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

package com.github.prominence.openweathermap.api.request.onecall.v4;

import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4CurrentResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4DailyResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4FifteenMinuteResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4HourlyResponse;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4MinutelyResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.GenericRequester;
import com.github.prominence.openweathermap.api.request.onecall.v4.alert.OneCall4AlertRequester;
import com.github.prominence.openweathermap.api.request.onecall.v4.current.OneCall4CurrentRequester;
import com.github.prominence.openweathermap.api.request.onecall.v4.timeline.OneCall4TimelineRequester;
import lombok.NonNull;

/**
 * Entry point for One Call API 4.0
 * (<a href="https://openweathermap.org/api/one-call-4">documentation</a>).
 */
public class OneCall4WeatherRequester extends GenericRequester<OneCall4WeatherRequester> {

    private static final String BASE_PATH = "data/4.0/onecall";

    public OneCall4WeatherRequester(RequestSettings requestSettings) {
        super(requestSettings);
    }

    /**
     * Current weather conditions.
     */
    public OneCall4CurrentRequester current() {
        return new OneCall4CurrentRequester(requestSettings);
    }

    /**
     * Minute-by-minute forecast for the next ~60 minutes ({@code /timeline/1min}).
     */
    public OneCall4TimelineRequester<OneCall4MinutelyResponse> minutely() {
        return new OneCall4TimelineRequester<>(requestSettings, BASE_PATH + "/timeline/1min", OneCall4MinutelyResponse.class);
    }

    /**
     * 15-minute forecast timeline ({@code /timeline/15min}).
     */
    public OneCall4TimelineRequester<OneCall4FifteenMinuteResponse> fifteenMinutes() {
        return new OneCall4TimelineRequester<>(requestSettings, BASE_PATH + "/timeline/15min", OneCall4FifteenMinuteResponse.class);
    }

    /**
     * Hourly timeline with history and forecast ({@code /timeline/1h}).
     */
    public OneCall4TimelineRequester<OneCall4HourlyResponse> hourly() {
        return new OneCall4TimelineRequester<>(requestSettings, BASE_PATH + "/timeline/1h", OneCall4HourlyResponse.class);
    }

    /**
     * Daily timeline with history and long-range outlook ({@code /timeline/1day}).
     */
    public OneCall4TimelineRequester<OneCall4DailyResponse> daily() {
        return new OneCall4TimelineRequester<>(requestSettings, BASE_PATH + "/timeline/1day", OneCall4DailyResponse.class);
    }

    /**
     * Detailed weather alert by ID returned from timeline {@code alerts} arrays.
     *
     * @param alertId alert identifier
     */
    public OneCall4AlertRequester alert(@NonNull String alertId) {
        return new OneCall4AlertRequester(requestSettings, alertId);
    }
}
