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
import lombok.Data;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FlexiblePrecipitationAmountDeserializerTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void deserializesPlainNumber() throws Exception {
        Holder holder = mapper.readValue("{\"amount\":1.25}", Holder.class);
        assertEquals(0, new BigDecimal("1.25").compareTo(holder.amount));
    }

    @Test
    void deserializesOneHourObject() throws Exception {
        Holder holder = mapper.readValue("{\"amount\":{\"1h\":3.5}}", Holder.class);
        assertEquals(0, new BigDecimal("3.5").compareTo(holder.amount));
    }

    @Test
    void deserializesNull() throws Exception {
        Holder holder = mapper.readValue("{\"amount\":null}", Holder.class);
        assertNull(holder.amount);
    }

    @Data
    private static class Holder {
        @JsonDeserialize(using = FlexiblePrecipitationAmountDeserializer.class)
        private BigDecimal amount;
    }
}
