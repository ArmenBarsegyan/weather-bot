package weatherbot.api;

/**
 * Ошибка при получении погоды. Текст сообщения понятен пользователю и показывается в чате.
 */
public class WeatherApiException extends Exception {
    public WeatherApiException(String message) {
        super(message);
    }

    public WeatherApiException(String message, Throwable cause) {
        super(message, cause);
    }
}