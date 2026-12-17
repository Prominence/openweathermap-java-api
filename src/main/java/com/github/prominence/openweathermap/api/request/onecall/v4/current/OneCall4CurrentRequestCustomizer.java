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

package com.github.prominence.openweathermap.api.request.onecall.v4.current;

import com.github.prominence.openweathermap.api.enums.Language;
import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4CurrentResponse;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.JsonApiTerminator;
import com.github.prominence.openweathermap.api.request.generic.JsonAsyncApiTerminator;
import com.github.prominence.openweathermap.api.request.onecall.v4.OneCall4JsonAsyncRequestTerminator;
import com.github.prominence.openweathermap.api.request.onecall.v4.OneCall4JsonRequestTerminator;

/**
 * Customizer for One Call 4.0 current weather requests.
 */
public class OneCall4CurrentRequestCustomizer {

    private final RequestSettings requestSettings;

    OneCall4CurrentRequestCustomizer(RequestSettings requestSettings) {
        this.requestSettings = requestSettings;
    }

    public OneCall4CurrentRequestCustomizer language(Language language) {
        requestSettings.setLanguage(language);
        return this;
    }

    public JsonApiTerminator<OneCall4CurrentResponse> retrieve() {
        return new OneCall4JsonRequestTerminator<>(requestSettings, OneCall4CurrentResponse.class);
    }

    public JsonAsyncApiTerminator<OneCall4CurrentResponse> retrieveAsync() {
        return new OneCall4JsonAsyncRequestTerminator<>(requestSettings, OneCall4CurrentResponse.class);
    }
}
