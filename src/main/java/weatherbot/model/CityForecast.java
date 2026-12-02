package weatherbot.model;

import java.util.List;

public record CityForecast(Location location, List<DailyForecast> days) {
}