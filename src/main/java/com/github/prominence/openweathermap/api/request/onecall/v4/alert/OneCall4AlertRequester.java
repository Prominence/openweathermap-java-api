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

package com.github.prominence.openweathermap.api.request.onecall.v4.alert;

import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4Alert;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.onecall.v4.OneCall4JsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.onecall.v4.OneCall4JsonRequestTerminator;
import lombok.NonNull;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Requester for One Call 4.0 weather alert details.
 */
public class OneCall4AlertRequester {

    private final RequestSettings requestSettings;

    public OneCall4AlertRequester(RequestSettings requestSettings, @NonNull String alertId) {
        this.requestSettings = requestSettings;
        final String encodedId = URLEncoder.encode(alertId, StandardCharsets.UTF_8);
        this.requestSettings.appendToURL("data/4.0/onecall/alert/" + encodedId);
    }

    public JsonApiTerminator<OneCall4Alert> retrieve() {
        return new OneCall4JsonRequestTerminator<>(requestSettings, OneCall4Alert.class);
    }

    public JsonAsyncApiTerminator<OneCall4Alert> retrieveAsync() {
        return new OneCall4JsonAsyncRequestTerminator<>(requestSettings, OneCall4Alert.class);
    }
}
