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

package com.github.prominence.openweathermap.api.request.onecall.v4;

import com.github.prominence.openweathermap.api.model.onecall.v4.OneCall4TimelineResponse;
import lombok.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Helpers for walking One Call 4.0 {@code next}/{@code prev} pagination links.
 */
public final class OneCall4Pages {

    private OneCall4Pages() {
    }

    /**
     * Collect the first page plus following {@code next} pages up to {@code maxPages} total.
     *
     * @param firstPage   already fetched page
     * @param nextFetcher loads a page by absolute pagination URL
     * @param maxPages    inclusive limit (must be &gt;= 1)
     */
    public static <R extends OneCall4TimelineResponse<?>> List<R> collectNext(
            @NonNull R firstPage,
            @NonNull Function<String, R> nextFetcher,
            int maxPages) {
        if (maxPages < 1) {
            throw new IllegalArgumentException("maxPages must be >= 1");
        }
        final List<R> pages = new ArrayList<>();
        R page = firstPage;
        while (page != null && pages.size() < maxPages) {
            pages.add(page);
            if (!page.hasNext()) {
                break;
            }
            page = nextFetcher.apply(page.getNextUrl());
        }
        return pages;
    }

    /**
     * Lazy stream of pages starting from {@code firstPage}, following {@code next} links.
     */
    public static <R extends OneCall4TimelineResponse<?>> Stream<R> streamNext(
            @NonNull R firstPage,
            @NonNull Function<String, R> nextFetcher) {
        return Stream.iterate(
                firstPage,
                page -> page != null,
                page -> page.hasNext() ? nextFetcher.apply(page.getNextUrl()) : null
        ).takeWhile(page -> page != null);
    }
}
