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

package com.github.prominence.openweathermap.api.request.onecall.assistant;

import com.github.prominence.openweathermap.api.core.net.RequestExecutor;
import com.github.prominence.openweathermap.api.enums.ApiVariant;
import com.github.prominence.openweathermap.api.exception.ApiPayloadParseException;
import com.github.prominence.openweathermap.api.model.onecall.assistant.OneCallAssistantResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;

/**
 * Terminates AI Weather Assistant requests (POST, no units/mode query params).
 */
@Slf4j
public class OneCallAssistantRequestTerminator {

    private final RequestSettings requestSettings;

    OneCallAssistantRequestTerminator(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    public OneCallAssistantResponse asJava() {
        return mapToObject(asJSON());
    }

    public String asJSON() {
        return new RequestExecutor(requestSettings).getResponse(ApiVariant.BASE, RequestExecutor.Method.POST);
    }

    public CompletableFuture<OneCallAssistantResponse> asJavaAsync() {
        return CompletableFuture.supplyAsync(this::asJava);
    }

    public CompletableFuture<String> asJSONAsync() {
        return CompletableFuture.supplyAsync(this::asJSON);
    }

    private OneCallAssistantResponse mapToObject(String json) {
        try {
            return requestSettings.getApiConfiguration().getObjectReader()
                    .readValue(json, OneCallAssistantResponse.class);
        } catch (Exception e) {
            log.error("Failed to map assistant JSON: {}", json, e);
            throw new ApiPayloadParseException("Cannot parse AI Weather Assistant response", e);
        }
    }
}
