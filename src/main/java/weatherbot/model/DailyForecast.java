package weatherbot.model;

import java.time.LocalDate;

public record DailyForecast(
        LocalDate date,
        double minTemperature,
        double maxTemperature,
        double precipitation,
        int weatherCode) {
}