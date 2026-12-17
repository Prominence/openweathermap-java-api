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

package com.github.prominence.openweathermap.api.enums;

/**
 * Weather Maps 2.0 operations (layers).
 * Served from {@code maps.openweathermap.org}, paid subscriptions only.
 */
public enum WeatherMapOperation {
    /**
     * Convective precipitation.
     */
    PAC0("PAC0"),
    /**
     * Precipitation intensity.
     */
    PR0("PR0"),
    /**
     * Accumulated precipitation.
     */
    PA0("PA0"),
    /**
     * Accumulated precipitation - rain.
     */
    PAR0("PAR0"),
    /**
     * Accumulated precipitation - snow.
     */
    PAS0("PAS0"),
    /**
     * Depth of snow.
     */
    SD0("SD0"),
    /**
     * Wind speed at an altitude of 10 meters.
     */
    WS10("WS10"),
    /**
     * Joint display of wind speed and direction.
     */
    WND("WND"),
    /**
     * Atmospheric pressure on mean sea level.
     */
    APM("APM"),
    /**
     * Air temperature at a height of 2 meters.
     */
    TA2("TA2"),
    /**
     * Dew point temperature.
     */
    TD2("TD2"),
    /**
     * Soil temperature 0-10 cm.
     */
    TS0("TS0"),
    /**
     * Soil temperature &gt;10 cm.
     */
    TS10("TS10"),
    /**
     * Relative humidity.
     */
    HRD0("HRD0"),
    /**
     * Cloudiness.
     */
    CL("CL");

    private final String value;

    WeatherMapOperation(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
