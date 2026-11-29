package weatherbot.model;

public record CurrentWeather(
        double temperature,
        double feelsLike,
        int humidity,
        double windSpeed,
        int weatherCode) {
}