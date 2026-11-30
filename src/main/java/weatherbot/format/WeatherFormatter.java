package weatherbot.format;

import weatherbot.model.CityForecast;
import weatherbot.model.CityWeather;
import weatherbot.model.CurrentWeather;
import weatherbot.model.DailyForecast;
import weatherbot.model.Location;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class WeatherFormatter {
    private static final String CELSIUS = " °C";
    private static final double TEMPERATURE_EPSILON = 0.05;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMMM (EEE)", Locale.forLanguageTag("ru"));

    public String formatCurrent(CityWeather cityWeather) {
        CurrentWeather current = cityWeather.current();
        StringBuilder sb = new StringBuilder();
        sb.append("Погода сейчас: ").append(formatLocation(cityWeather.location())).append('\n');
        sb.append(WeatherCodes.describe(current.weatherCode())).append('\n');
        sb.append("Температура: ").append(number(current.temperature())).append(CELSIUS)
                .append(" (ощущается как ").append(number(current.feelsLike())).append(CELSIUS).append(")\n");
        sb.append("Влажность: ").append(current.humidity()).append(" %\n");
        sb.append("Ветер: ").append(number(current.windSpeed())).append(" км/ч");
        return sb.toString();
    }

    public String formatForecast(CityForecast forecast) {
        StringBuilder sb = new StringBuilder();
        sb.append("Прогноз погоды: ").append(formatLocation(forecast.location())).append('\n');
        for (DailyForecast day : forecast.days()) {
            sb.append('\n').append(day.date().format(DATE_FORMAT)).append('\n');
            sb.append(WeatherCodes.describe(day.weatherCode()))
                    .append(", от ").append(number(day.minTemperature()))
                    .append(" до ").append(number(day.maxTemperature())).append(CELSIUS)
                    .append(", осадки ").append(number(day.precipitation())).append(" мм");
        }
        return sb.toString();
    }

    public String formatComparison(CityWeather first, CityWeather second) {
        StringBuilder sb = new StringBuilder("Сравнение погоды\n\n");
        appendShortLine(sb, first);
        appendShortLine(sb, second);
        double difference = first.current().temperature() - second.current().temperature();
        if (Math.abs(difference) < TEMPERATURE_EPSILON) {
            sb.append("\nТемпература одинаковая.");
        } else {
            CityWeather warmer = difference > 0 ? first : second;
            sb.append("\nТеплее в: ").append(formatLocation(warmer.location()))
                    .append(" (на ").append(number(Math.abs(difference))).append(CELSIUS).append(")");
        }
        return sb.toString();
    }

    public String formatLocations(List<Location> locations) {
        StringBuilder sb = new StringBuilder("Найденные города:\n");
        for (int i = 0; i < locations.size(); i++) {
            Location location = locations.get(i);
            sb.append(i + 1).append(". ").append(formatLocation(location))
                    .append(" (").append(String.format(Locale.ROOT, "%.2f, %.2f",
                            location.latitude(), location.longitude())).append(")\n");
        }
        return sb.toString().trim();
    }

    public String formatLocation(Location location) {
        StringBuilder sb = new StringBuilder(location.name());
        if (!location.region().isBlank() && !location.region().equals(location.name())) {
            sb.append(", ").append(location.region());
        }
        if (!location.country().isBlank()) {
            sb.append(", ").append(location.country());
        }
        return sb.toString();
    }

    private void appendShortLine(StringBuilder sb, CityWeather cityWeather) {
        CurrentWeather current = cityWeather.current();
        sb.append(formatLocation(cityWeather.location())).append(": ")
                .append(number(current.temperature())).append(CELSIUS).append(", ")
                .append(WeatherCodes.describe(current.weatherCode())).append(", ветер ")
                .append(number(current.windSpeed())).append(" км/ч\n");
    }

    private String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}