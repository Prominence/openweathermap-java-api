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

package com.github.prominence.openweathermap.api.core.net;

import com.github.prominence.openweathermap.api.conf.TimeoutSettings;

import java.util.Collections;
import java.util.Map;

public interface HttpClient {
    void setTimeoutSettings(TimeoutSettings timeoutSettings);

    /**
     * Extra HTTP headers for the next request(s). Default is a no-op for custom clients.
     */
    default void setRequestHeaders(Map<String, String> headers) {
        // optional
    }

    default Map<String, String> getRequestHeaders() {
        return Collections.emptyMap();
    }

    String executeGetRequest(String url);

    /**
     * GET request returning raw bytes (e.g. map PNG tiles).
     */
    default byte[] executeGetRequestForBytes(String url) {
        return executeGetRequest(url).getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    String executePostRequest(String url, String body);
}
