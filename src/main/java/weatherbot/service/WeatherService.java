package weatherbot.service;

import weatherbot.api.GeocodingClient;
import weatherbot.api.WeatherApiException;
import weatherbot.api.WeatherClient;
import weatherbot.config.AppConfig;
import weatherbot.model.CityForecast;
import weatherbot.model.CityWeather;
import weatherbot.model.Location;

import java.util.List;

public class WeatherService {
    private final GeocodingClient geocodingClient;
    private final WeatherClient weatherClient;
    private final int maxForecastDays;

    public WeatherService(GeocodingClient geocodingClient, WeatherClient weatherClient, AppConfig config) {
        this.geocodingClient = geocodingClient;
        this.weatherClient = weatherClient;
        this.maxForecastDays = config.getInt("forecast.max.days");
    }

    public int getMaxForecastDays() {
        return maxForecastDays;
    }

    public List<Location> findLocations(String cityName) throws WeatherApiException {
        return geocodingClient.search(cityName);
    }

    public CityWeather getCurrentWeather(String cityName) throws WeatherApiException {
        Location location = findFirstLocation(cityName);
        return new CityWeather(location, weatherClient.getCurrent(location));
    }

    public CityForecast getForecast(String cityName, int days) throws WeatherApiException {
        if (days < 1 || days > maxForecastDays) {
            throw new WeatherApiException("Количество дней должно быть от 1 до " + maxForecastDays + ".");
        }
        Location location = findFirstLocation(cityName);
        return new CityForecast(location, weatherClient.getDaily(location, days));
    }

    private Location findFirstLocation(String cityName) throws WeatherApiException {
        List<Location> locations = geocodingClient.search(cityName);
        if (locations.isEmpty()) {
            throw new WeatherApiException("Город «" + cityName + "» не найден. Проверьте название.");
        }
        return locations.get(0);
    }
}