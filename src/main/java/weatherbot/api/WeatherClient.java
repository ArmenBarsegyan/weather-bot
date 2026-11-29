package weatherbot.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import weatherbot.config.AppConfig;
import weatherbot.model.CurrentWeather;
import weatherbot.model.DailyForecast;
import weatherbot.model.Location;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Получает погоду по координатам из Open-Meteo.
 */
public class WeatherClient {
    private static final String CURRENT_PARAMS =
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code";
    private static final String DAILY_PARAMS =
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum";
    private static final String TIMEZONE_PARAM = "&timezone=auto";
    private static final String DAYS_PARAM = "&forecast_days=";

    private final HttpJsonClient httpClient;
    private final String url;

    public WeatherClient(HttpJsonClient httpClient, AppConfig config) {
        this.httpClient = httpClient;
        this.url = config.getString("forecast.url");
    }

    public CurrentWeather getCurrent(Location location) throws WeatherApiException {
        JsonObject json = httpClient.get(buildUrl(location) + CURRENT_PARAMS + TIMEZONE_PARAM);
        try {
            JsonObject current = json.getAsJsonObject("current");
            return new CurrentWeather(
                    current.get("temperature_2m").getAsDouble(),
                    current.get("apparent_temperature").getAsDouble(),
                    current.get("relative_humidity_2m").getAsInt(),
                    current.get("wind_speed_10m").getAsDouble(),
                    current.get("weather_code").getAsInt());
        } catch (RuntimeException e) {
            throw new WeatherApiException("Не удалось разобрать данные о текущей погоде.", e);
        }
    }

    public List<DailyForecast> getDaily(Location location, int days) throws WeatherApiException {
        JsonObject json = httpClient.get(
                buildUrl(location) + DAILY_PARAMS + TIMEZONE_PARAM + DAYS_PARAM + days);
        try {
            JsonObject daily = json.getAsJsonObject("daily");
            JsonArray dates = daily.getAsJsonArray("time");
            JsonArray codes = daily.getAsJsonArray("weather_code");
            JsonArray maxTemperatures = daily.getAsJsonArray("temperature_2m_max");
            JsonArray minTemperatures = daily.getAsJsonArray("temperature_2m_min");
            JsonArray precipitation = daily.getAsJsonArray("precipitation_sum");
            List<DailyForecast> forecasts = new ArrayList<>();
            for (int i = 0; i < dates.size(); i++) {
                forecasts.add(new DailyForecast(
                        LocalDate.parse(dates.get(i).getAsString()),
                        minTemperatures.get(i).getAsDouble(),
                        maxTemperatures.get(i).getAsDouble(),
                        precipitation.get(i).getAsDouble(),
                        codes.get(i).getAsInt()));
            }
            return forecasts;
        } catch (RuntimeException e) {
            throw new WeatherApiException("Не удалось разобрать прогноз погоды.", e);
        }
    }

    private String buildUrl(Location location) {
        return url + "?latitude=" + formatCoordinate(location.latitude())
                + "&longitude=" + formatCoordinate(location.longitude());
    }

    private String formatCoordinate(double value) {
        return String.format(Locale.ROOT, "%.4f", value);
    }
}