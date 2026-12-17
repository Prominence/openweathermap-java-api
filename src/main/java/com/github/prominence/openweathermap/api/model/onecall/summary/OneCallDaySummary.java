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

package com.github.prominence.openweathermap.api.model.onecall.summary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.github.prominence.openweathermap.api.deserializer.TemperatureValueDeserializer;
import com.github.prominence.openweathermap.api.deserializer.WindSpeedDeserializer;
import com.github.prominence.openweathermap.api.model.generic.location.Coordinates;
import com.github.prominence.openweathermap.api.model.generic.temperature.TemperatureValue;
import com.github.prominence.openweathermap.api.model.generic.wind.WindSpeed;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Aggregated daily weather from One Call 3.0 {@code /day_summary}.
 */
@Data
public class OneCallDaySummary {

    @JsonProperty("lat")
    private double latitude;
    @JsonProperty("lon")
    private double longitude;
    @JsonProperty("tz")
    private String timezoneOffset;
    @JsonProperty("date")
    private String date;
    @JsonProperty("units")
    private String units;
    @JsonProperty("cloud_cover")
    private AfternoonValue cloudCover;
    @JsonProperty("humidity")
    private AfternoonValue humidity;
    @JsonProperty("precipitation")
    private PrecipitationTotal precipitation;
    @JsonProperty("temperature")
    private DaySummaryTemperature temperature;
    @JsonProperty("pressure")
    private AfternoonValue pressure;
    @JsonProperty("wind")
    private DaySummaryWind wind;

    @JsonIgnore
    public Coordinates getCoordinates() {
        return new Coordinates(latitude, longitude);
    }

    @Data
    public static class AfternoonValue {
        @JsonProperty("afternoon")
        private BigDecimal afternoon;
    }

    @Data
    public static class PrecipitationTotal {
        @JsonProperty("total")
        private BigDecimal total;
    }

    @Data
    public static class DaySummaryTemperature {
        @JsonDeserialize(using = TemperatureValueDeserializer.class)
        @JsonProperty("min")
        private TemperatureValue min;
        @JsonDeserialize(using = TemperatureValueDeserializer.class)
        @JsonProperty("max")
        private TemperatureValue max;
        @JsonDeserialize(using = TemperatureValueDeserializer.class)
        @JsonProperty("afternoon")
        private TemperatureValue afternoon;
        @JsonDeserialize(using = TemperatureValueDeserializer.class)
        @JsonProperty("night")
        private TemperatureValue night;
        @JsonDeserialize(using = TemperatureValueDeserializer.class)
        @JsonProperty("evening")
        private TemperatureValue evening;
        @JsonDeserialize(using = TemperatureValueDeserializer.class)
        @JsonProperty("morning")
        private TemperatureValue morning;
    }

    @Data
    public static class DaySummaryWind {
        @JsonProperty("max")
        private MaxWind max;
    }

    @Data
    public static class MaxWind {
        @JsonDeserialize(using = WindSpeedDeserializer.class)
        @JsonProperty("speed")
        private WindSpeed speed;
        @JsonProperty("direction")
        private Integer direction;
    }
}
