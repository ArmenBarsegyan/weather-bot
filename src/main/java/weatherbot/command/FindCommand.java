package weatherbot.command;

import weatherbot.api.WeatherApiException;
import weatherbot.format.WeatherFormatter;
import weatherbot.model.Location;
import weatherbot.service.WeatherService;

import java.util.List;

public class FindCommand implements CommandHandler {
    private static final String NO_CITY_TEXT = "Укажите название города, например: /find Берлин";
    private static final String NOT_FOUND_TEXT = "Ничего не найдено. Проверьте название.";

    private final WeatherService service;
    private final WeatherFormatter formatter;

    public FindCommand(WeatherService service, WeatherFormatter formatter) {
        this.service = service;
        this.formatter = formatter;
    }

    @Override
    public String getName() {
        return "find";
    }

    @Override
    public String getUsage() {
        return "/find город";
    }

    @Override
    public String getDescription() {
        return "найти города с таким названием";
    }

    @Override
    public String handle(long chatId, String arguments) throws WeatherApiException {
        if (arguments.isBlank()) {
            throw new WeatherApiException(NO_CITY_TEXT);
        }
        List<Location> locations = service.findLocations(arguments);
        if (locations.isEmpty()) {
            return NOT_FOUND_TEXT;
        }
        return formatter.formatLocations(locations);
    }
}