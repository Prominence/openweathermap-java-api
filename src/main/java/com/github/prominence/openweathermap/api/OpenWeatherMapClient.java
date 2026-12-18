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

package com.github.prominence.openweathermap.api;

import com.github.prominence.openweathermap.api.annotation.SubscriptionAvailability;
import com.github.prominence.openweathermap.api.context.ApiConfiguration;
import com.github.prominence.openweathermap.api.context.ApiConfigurationHolder;
import com.github.prominence.openweathermap.api.request.RequestSettings;
import com.github.prominence.openweathermap.api.request.air.pollution.AirPollutionRequester;
import com.github.prominence.openweathermap.api.request.forecast.climatic.ClimaticForecastRequester;
import com.github.prominence.openweathermap.api.request.forecast.daily.DailyForecastRequester;
import com.github.prominence.openweathermap.api.request.forecast.free.FiveDayThreeHourStepForecastRequester;
import com.github.prominence.openweathermap.api.request.forecast.hourly.FourDaysHourlyForecastRequester;
import com.github.prominence.openweathermap.api.request.geocoding.GeocodingRequester;
import com.github.prominence.openweathermap.api.request.history.accumulated.AccumulatedParametersRequester;
import com.github.prominence.openweathermap.api.request.history.statistical.StatisticalWeatherRequester;
import com.github.prominence.openweathermap.api.request.history.weather.WeatherHistoryRequester;
import com.github.prominence.openweathermap.api.request.maps.WeatherMapsRequester;
import com.github.prominence.openweathermap.api.request.onecall.OneCallWeatherRequester;
import com.github.prominence.openweathermap.api.request.onecall.v4.OneCall4WeatherRequester;
import com.github.prominence.openweathermap.api.request.radiation.SolarRadiationRequester;
import com.github.prominence.openweathermap.api.request.roadrisk.RoadRiskRequester;
import com.github.prominence.openweathermap.api.request.weather.CurrentWeatherRequester;
import lombok.NonNull;

import static com.github.prominence.openweathermap.api.enums.SubscriptionPlan.ALL;
import static com.github.prominence.openweathermap.api.enums.SubscriptionPlan.DEVELOPER;
import static com.github.prominence.openweathermap.api.enums.SubscriptionPlan.ENTERPRISE;
import static com.github.prominence.openweathermap.api.enums.SubscriptionPlan.PAID;
import static com.github.prominence.openweathermap.api.enums.SubscriptionPlan.PROFESSIONAL;
import static com.github.prominence.openweathermap.api.enums.SubscriptionPlan.SPECIAL;

/**
 * The main public API client to communicate with OpenWeatherMap services.
 * Requires API key for usage. More info on the website <a href="https://openweathermap.org/api">https://openweathermap.org/api</a>.
 */
public class OpenWeatherMapClient {
    private final ApiConfiguration apiConfiguration;

    public OpenWeatherMapClient() {
        this(ApiConfigurationHolder.getConfiguration());
    }

    /**
     * Creates OpenWeatherMap client with the given API key and default settings.
     *
     * @param apiKey API key obtained on
     *               <a href="https://home.openweathermap.org/api_keys">OpenWeatherMap site</a>.
     */
    public OpenWeatherMapClient(@NonNull String apiKey) {
        this(ApiConfiguration.builder().apiKey(apiKey).build());
    }

    /**
     * Creates OpenWeatherMap client object.
     *
     * @param apiConfiguration configuration options.
     */
    public OpenWeatherMapClient(@NonNull ApiConfiguration apiConfiguration) {
        this.apiConfiguration = apiConfiguration;
    }

    /**
     * Current Weather <a href="https://openweathermap.org/current">API</a>.
     *
     * @return requester for retrieving current weather information.
     */
    @SubscriptionAvailability(plans = ALL)
    public CurrentWeatherRequester currentWeather() {
        return new CurrentWeatherRequester(getRequestSettings());
    }

    /**
     * Hourly forecast <a href="https://openweathermap.org/api/hourly-forecast">API</a>.
     *
     * @return requester for retrieving hourly weather forecast information for 4 days.
     */
    @SubscriptionAvailability(plans = {DEVELOPER, PROFESSIONAL, ENTERPRISE})
    public FourDaysHourlyForecastRequester forecastHourly4Days() {
        return new FourDaysHourlyForecastRequester(getRequestSettings());
    }

    /**
     * One Call <a href="https://openweathermap.org/api/one-call-api">API</a>.
     * To get information about current weather, minute forecast for 1 hour, hourly forecast for 48 hours, daily forecast for 7 days and government weather alerts.
     *
     * @return requester for retrieving one call weather information.
     * @deprecated use {@link #oneCall4()} for new integrations; {@link #oneCall3()} remains for the deprecated 3.0 API
     */
    @SubscriptionAvailability(plans = ALL)
    @Deprecated
    public OneCallWeatherRequester oneCall() {
        return oneCall3();
    }

    /**
     * One Call API 3.0 <a href="https://openweathermap.org/api/one-call-3">documentation</a>.
     * OpenWeather has marked One Call 3.0 as deprecated in favour of One Call 4.0; prefer {@link #oneCall4()} for new work.
     * Both versions share the same One Call subscription / call quota.
     *
     * @return requester for One Call API 3.0
     * @deprecated prefer {@link #oneCall4()}
     */
    @SubscriptionAvailability(plans = SPECIAL)
    @Deprecated
    public OneCallWeatherRequester oneCall3() {
        return new OneCallWeatherRequester(getRequestSettings());
    }

    /**
     * One Call API 4.0 <a href="https://openweathermap.org/api/one-call-4">documentation</a>.
     * Separate endpoints for current weather, 1-minute / 15-minute / hourly / daily timelines, and alert details.
     * Timeline responses may include absolute {@code next}/{@code prev} URLs for pagination
     * (use {@code .byPaginationUrl(...)} on the matching timeline requester).
     *
     * Included in the One Call API subscription only (shared quota with 3.0).
     *
     * @return requester for One Call API 4.0
     */
    @SubscriptionAvailability(plans = SPECIAL)
    public OneCall4WeatherRequester oneCall4() {
        return new OneCall4WeatherRequester(getRequestSettings());
    }

    /**
     * Daily forecast <a href="https://openweathermap.org/api/hourly-forecast">API</a>.
     *
     * @return requester for retrieving daily weather forecast information for 16 days.
     */
    @SubscriptionAvailability(plans = PAID)
    public DailyForecastRequester forecastDaily16Days() {
        return new DailyForecastRequester(getRequestSettings());
    }

    /**
     * Climatic forecast <a href="https://openweathermap.org/api/forecast30">API</a>.
     *
     * @return requester for retrieving climatic weather forecast information for 30 days.
     */
    @SubscriptionAvailability(plans = {DEVELOPER, PROFESSIONAL, ENTERPRISE})
    public ClimaticForecastRequester climaticForecast30Days() {
        return new ClimaticForecastRequester(getRequestSettings());
    }

    /**
     * Solar Radiation <a href="https://openweathermap.org/api/solar-radiation">API</a>.
     *
     * @return requester for retrieving solar radiation information.
     */
    @SubscriptionAvailability(plans = SPECIAL)
    public SolarRadiationRequester solarRadiation() {
        return new SolarRadiationRequester(getRequestSettings());
    }

    /**
     * 5 Day / 3 Hour Forecast <a href="https://openweathermap.org/forecast5">API</a>.
     *
     * @return requester for retrieving 5 day/3-hour weather forecast information.
     */
    @SubscriptionAvailability(plans = ALL)
    public FiveDayThreeHourStepForecastRequester forecast5Day3HourStep() {
        return new FiveDayThreeHourStepForecastRequester(getRequestSettings());
    }

    /**
     * Road Risk <a href="https://openweathermap.org/api/road-risk">API</a>.
     *
     * @return requester for retrieving road risk information.
     */
    @SubscriptionAvailability(plans = SPECIAL)
    public RoadRiskRequester roadRisk() {
        return new RoadRiskRequester(getRequestSettings());
    }

    /**
     * Air Pollution <a href="https://openweathermap.org/api/air-pollution">API</a>.
     * Air Pollution API provides current, forecast and historical air pollution data for any coordinates on the globe.
     *
     * @return requester for air pollution information retrieval.
     */
    @SubscriptionAvailability(plans = ALL)
    public AirPollutionRequester airPollution() {
        return new AirPollutionRequester(getRequestSettings());
    }

    @SubscriptionAvailability(plans = ALL)
    public GeocodingRequester geocoding() {
        return new GeocodingRequester(getRequestSettings());
    }

    /**
     * Weather History <a href="https://openweathermap.org/history">API</a> (hourly data).
     *
     * @return requester for retrieving hourly historical weather.
     */
    @SubscriptionAvailability(plans = {PROFESSIONAL, ENTERPRISE})
    public WeatherHistoryRequester weatherHistory() {
        return new WeatherHistoryRequester(getRequestSettings());
    }

    /**
     * Accumulated Parameters <a href="https://openweathermap.org/api/accumulated-parameters">API</a>
     * (accumulated temperature and precipitation).
     *
     * @return requester for accumulated parameters.
     */
    @SubscriptionAvailability(plans = {PROFESSIONAL, ENTERPRISE})
    public AccumulatedParametersRequester accumulatedParameters() {
        return new AccumulatedParametersRequester(getRequestSettings());
    }

    /**
     * Statistical Weather Data <a href="https://openweathermap.org/api/statistics-api">API</a>.
     * Climate Indices are Enterprise-only without a public REST API and are not supported.
     *
     * @return requester for yearly / monthly / daily weather statistics.
     */
    @SubscriptionAvailability(plans = ENTERPRISE)
    public StatisticalWeatherRequester statisticalWeather() {
        return new StatisticalWeatherRequester(getRequestSettings());
    }

    /**
     * Weather Maps (PNG tiles). Weather Maps 1.0 is available for all plans, Weather Maps 2.0 and radar
     * for paid plans. Weather Maps 3.0 is available only via the OpenWeather JavaScript SDK (no REST API).
     *
     * @return requester for weather map tiles.
     */
    @SubscriptionAvailability(plans = ALL)
    public WeatherMapsRequester weatherMaps() {
        return new WeatherMapsRequester(getRequestSettings());
    }

    private RequestSettings getRequestSettings() {
        return new RequestSettings(apiConfiguration);
    }
}
