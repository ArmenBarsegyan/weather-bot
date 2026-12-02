package weatherbot.command;

import weatherbot.api.WeatherApiException;
import weatherbot.format.WeatherFormatter;
import weatherbot.model.CityWeather;
import weatherbot.service.WeatherService;
import weatherbot.storage.UserCityStorage;

import java.util.Optional;

public class CompareCommand implements CommandHandler {
    private static final String CITY_SEPARATOR = ",";
    private static final int TWO_CITIES = 2;
    private static final String USAGE_TEXT =
            "Укажите два города через запятую, например: /compare Москва, Берлин. "
                    + "Если сохранён ваш город, можно указать только второй.";

    private final WeatherService service;
    private final WeatherFormatter formatter;
    private final UserCityStorage storage;

    public CompareCommand(WeatherService service, WeatherFormatter formatter, UserCityStorage storage) {
        this.service = service;
        this.formatter = formatter;
        this.storage = storage;
    }

    @Override
    public String getName() {
        return "compare";
    }

    @Override
    public String getUsage() {
        return "/compare город1, город2";
    }

    @Override
    public String getDescription() {
        return "сравнить погоду в двух городах";
    }

    @Override
    public String handle(long chatId, String arguments) throws WeatherApiException {
        String[] cities = parseCities(chatId, arguments);
        CityWeather first = service.getCurrentWeather(cities[0]);
        CityWeather second = service.getCurrentWeather(cities[1]);
        return formatter.formatComparison(first, second);
    }

    private String[] parseCities(long chatId, String arguments) throws WeatherApiException {
        String[] parts = arguments.split(CITY_SEPARATOR);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        if (parts.length == TWO_CITIES && !parts[0].isEmpty() && !parts[1].isEmpty()) {
            return parts;
        }
        Optional<String> savedCity = storage.get(chatId);
        if (parts.length == 1 && !parts[0].isEmpty() && savedCity.isPresent()) {
            return new String[]{savedCity.get(), parts[0]};
        }
        throw new WeatherApiException(USAGE_TEXT);
    }
}