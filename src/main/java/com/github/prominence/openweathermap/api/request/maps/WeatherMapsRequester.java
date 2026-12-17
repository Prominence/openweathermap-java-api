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

package com.github.prominence.openweathermap.api.request.maps;

import com.github.prominence.openweathermap.api.enums.WeatherMapLayer;
import com.github.prominence.openweathermap.api.enums.WeatherMapOperation;
import com.github.prominence.openweathermap.api.enums.ApiVariant;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.generic.GenericRequester;

/**
 * Weather Maps (PNG tiles).
 * <ul>
 *     <li>Weather Maps 1.0 ({@link #classic}) - all subscription plans,
 *     <a href="https://openweathermap.org/api/weathermaps">documentation</a>.</li>
 *     <li>Weather Maps 2.0 ({@link #weather}, {@link #radar}) - paid subscriptions,
 *     <a href="https://openweathermap.org/api/weather-map-2">documentation</a>.</li>
 * </ul>
 * Weather Maps 3.0 is only available through the OpenWeather JavaScript SDK and has no REST API,
 * so it is not supported by this library.
 */
public class WeatherMapsRequester extends GenericRequester<WeatherMapsRequester> {

    public WeatherMapsRequester(RequestSettings requestSettings) {
        super(requestSettings);
    }

    /**
     * Weather Maps 1.0 tile: {@code map/{layer}/{z}/{x}/{y}.png} on the tile host.
     *
     * @param layer map layer
     * @param zoom  zoom level
     * @param x     tile x coordinate
     * @param y     tile y coordinate
     */
    public MapTileRequestCustomizer classic(WeatherMapLayer layer, int zoom, int x, int y) {
        requestSettings.appendToURL("map/" + layer.getValue() + "/" + zoom + "/" + x + "/" + y + ".png");
        return new MapTileRequestCustomizer(requestSettings, ApiVariant.TILE);
    }

    /**
     * Weather Maps 2.0 tile: {@code maps/2.0/weather/{op}/{z}/{x}/{y}}. Optional {@link MapTileRequestCustomizer#date(long)}.
     *
     * @param operation weather map operation
     * @param zoom      zoom level
     * @param x         tile x coordinate
     * @param y         tile y coordinate
     */
    public MapTileRequestCustomizer weather(WeatherMapOperation operation, int zoom, int x, int y) {
        requestSettings.appendToURL("maps/2.0/weather/" + operation.getValue() + "/" + zoom + "/" + x + "/" + y);
        return new MapTileRequestCustomizer(requestSettings, ApiVariant.MAPS);
    }

    /**
     * Weather Maps 2.0 radar tile: {@code maps/2.0/radar/{z}/{x}/{y}}. Optional {@link MapTileRequestCustomizer#timestamp(long)}.
     *
     * @param zoom zoom level
     * @param x    tile x coordinate
     * @param y    tile y coordinate
     */
    public MapTileRequestCustomizer radar(int zoom, int x, int y) {
        requestSettings.appendToURL("maps/2.0/radar/" + zoom + "/" + x + "/" + y);
        return new MapTileRequestCustomizer(requestSettings, ApiVariant.MAPS);
    }
}
