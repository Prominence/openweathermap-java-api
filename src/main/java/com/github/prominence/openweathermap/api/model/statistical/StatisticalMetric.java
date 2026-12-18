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

package com.github.prominence.openweathermap.api.model.statistical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Statistical values for a single weather parameter.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatisticalMetric {
    @JsonProperty("record_min")
    private BigDecimal recordMin;
    @JsonProperty("record_max")
    private BigDecimal recordMax;
    @JsonProperty("average_min")
    private BigDecimal averageMin;
    @JsonProperty("average_max")
    private BigDecimal averageMax;
    @JsonProperty("median")
    private BigDecimal median;
    @JsonProperty("mean")
    private BigDecimal mean;
    @JsonProperty("p25")
    private BigDecimal percentile25;
    @JsonProperty("p75")
    private BigDecimal percentile75;
    @JsonProperty("st_dev")
    private BigDecimal standardDeviation;
    @JsonProperty("num")
    private Integer numberOfObservations;
}
