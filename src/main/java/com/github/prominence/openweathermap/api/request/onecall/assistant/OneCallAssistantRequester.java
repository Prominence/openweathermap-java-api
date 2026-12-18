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

import com.github.prominence.openweathermap.api.request.RequestSettings;
import lombok.NonNull;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static com.github.prominence.openweathermap.api.request.RequestSettings.API_KEY_PARAM_NAME;

/**
 * Requester for One Call AI Weather Assistant ({@code POST /assistant/session}).
 * Uses {@code X-Api-Key} header authentication as required by OWM.
 */
public class OneCallAssistantRequester {

    private final RequestSettings requestSettings;

    public OneCallAssistantRequester(RequestSettings parentSettings) {
        this.requestSettings = new RequestSettings(parentSettings.getApiConfiguration());
        this.requestSettings.setTimeoutSettings(parentSettings.getTimeoutSettings());
        this.requestSettings.appendToURL("assistant/session");
        // OWM expects X-Api-Key header for assistant, not appid query param
        this.requestSettings.removeRequestParameter(API_KEY_PARAM_NAME);
        this.requestSettings.putRequestHeader("X-Api-Key", parentSettings.getApiConfiguration().getApiKey());
    }

    /**
     * Start a new assistant session with the given prompt.
     */
    public OneCallAssistantRequestTerminator prompt(@NonNull String prompt) {
        requestSettings.setPayloadObject(new OneCallAssistantPromptPayload(prompt));
        return new OneCallAssistantRequestTerminator(requestSettings);
    }

    /**
     * Resume an existing session.
     */
    public OneCallAssistantSessionRequester session(@NonNull String sessionId) {
        final String encoded = URLEncoder.encode(sessionId, StandardCharsets.UTF_8);
        requestSettings.appendToURL("/" + encoded);
        return new OneCallAssistantSessionRequester(requestSettings);
    }
}
