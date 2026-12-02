package weatherbot.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import weatherbot.config.AppConfig;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpJsonClient {
    private final HttpClient httpClient;
    private final Duration timeout;
    private final String userAgent;

    public HttpJsonClient(AppConfig config) {
        this.timeout = Duration.ofSeconds(config.getInt("timeout.seconds"));
        this.userAgent = config.getString("user.agent");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
    }

    public JsonObject get(String url) throws WeatherApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(timeout)
                .header("User-Agent", userAgent)
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != HttpURLConnection.HTTP_OK) {
                throw new WeatherApiException("Сервер погоды вернул ошибку, код " + response.statusCode());
            }
            return JsonParser.parseString(response.body()).getAsJsonObject();
        } catch (IOException e) {
            throw new WeatherApiException("Не удалось связаться с сервером погоды. Попробуйте позже.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("Запрос был прерван.", e);
        } catch (JsonParseException | IllegalStateException e) {
            throw new WeatherApiException("Сервер погоды вернул непонятный ответ.", e);
        }
    }
}