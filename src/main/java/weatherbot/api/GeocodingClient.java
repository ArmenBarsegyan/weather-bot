package weatherbot.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import weatherbot.config.AppConfig;
import weatherbot.model.Location;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ищет город по названию через геокодинг Open-Meteo и возвращает координаты.
 */
public class GeocodingClient {
    private static final String RESULTS_FIELD = "results";

    private final HttpJsonClient httpClient;
    private final String url;
    private final int resultsCount;
    private final String language;

    public GeocodingClient(HttpJsonClient httpClient, AppConfig config) {
        this.httpClient = httpClient;
        this.url = config.getString("geocoding.url");
        this.resultsCount = config.getInt("search.results.count");
        this.language = config.getString("language");
    }

    public List<Location> search(String cityName) throws WeatherApiException {
        String encodedName = URLEncoder.encode(cityName, StandardCharsets.UTF_8);
        String requestUrl = url + "?name=" + encodedName
                + "&count=" + resultsCount
                + "&language=" + language
                + "&format=json";
        JsonObject json = httpClient.get(requestUrl);
        List<Location> locations = new ArrayList<>();
        if (!json.has(RESULTS_FIELD)) {
            return locations;
        }
        try {
            for (JsonElement element : json.getAsJsonArray(RESULTS_FIELD)) {
                locations.add(toLocation(element.getAsJsonObject()));
            }
        } catch (RuntimeException e) {
            throw new WeatherApiException("Не удалось разобрать ответ сервера поиска городов.", e);
        }
        return locations;
    }

    private Location toLocation(JsonObject item) {
        return new Location(
                item.get("name").getAsString(),
                readText(item, "admin1"),
                readText(item, "country"),
                item.get("latitude").getAsDouble(),
                item.get("longitude").getAsDouble());
    }

    private String readText(JsonObject item, String field) {
        JsonElement value = item.get(field);
        if (value == null || value.isJsonNull()) {
            return "";
        }
        return value.getAsString();
    }
}