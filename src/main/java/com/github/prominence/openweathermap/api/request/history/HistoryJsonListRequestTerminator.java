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

package com.github.prominence.openweathermap.api.request.history;

import com.github.prominence.openweathermap.api.core.net.RequestExecutor;
import com.github.prominence.openweathermap.api.enums.ApiVariant;
import com.github.prominence.openweathermap.api.enums.ResponseType;
import com.github.prominence.openweathermap.api.enums.UnitSystem;
import com.github.prominence.openweathermap.api.exception.ApiPayloadParseException;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * JSON-only terminator for history host endpoints returning a top-level JSON array.
 *
 * @param <E> element type
 */
@Slf4j
public class HistoryJsonListRequestTerminator<E> implements JsonApiTerminator<List<E>> {

    private final RequestSettings requestSettings;
    private final Class<E[]> arrayType;

    public HistoryJsonListRequestTerminator(RequestSettings requestSettings, Class<E[]> arrayType) {
        this.requestSettings = requestSettings;
        this.arrayType = arrayType;
    }

    @Override
    public List<E> asJava(final UnitSystem unitSystem) {
        final String json = asJSON(unitSystem);
        try {
            return Arrays.asList(requestSettings.getApiConfiguration().getObjectReader().readValue(json, arrayType));
        } catch (Exception e) {
            log.error("Failed to map JSON: {}", json, e);
            throw new ApiPayloadParseException("Cannot parse Weather response", e);
        }
    }

    @Override
    public String asJSON(final UnitSystem unitSystem) {
        requestSettings.setUnitSystem(Optional.ofNullable(unitSystem).orElse(UnitSystem.STANDARD));
        requestSettings.setResponseType(ResponseType.JSON);
        return new RequestExecutor(requestSettings).getResponse(ApiVariant.HISTORY);
    }
}
