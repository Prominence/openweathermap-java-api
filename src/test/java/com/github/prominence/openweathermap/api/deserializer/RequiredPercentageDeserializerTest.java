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

package com.github.prominence.openweathermap.api.deserializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequiredPercentageDeserializerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void whenPercentageAboveHundred_thenValueIsClampedToHundred() throws Exception {
        final Holder holder = objectMapper.readValue("{\"value\":112}", Holder.class);
        assertEquals(100, holder.value);
    }

    @Test
    public void whenPercentageNegative_thenValueIsClampedToZero() throws Exception {
        final Holder holder = objectMapper.readValue("{\"value\":-33}", Holder.class);
        assertEquals(0, holder.value);
    }

    @Test
    public void whenPercentageValid_thenValueIsPreserved() throws Exception {
        final Holder holder = objectMapper.readValue("{\"value\":62}", Holder.class);
        assertEquals(62, holder.value);
    }

    private static class Holder {
        @JsonDeserialize(using = RequiredPercentageDeserializer.class)
        public Integer value;
    }
}
