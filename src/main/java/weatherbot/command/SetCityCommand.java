package weatherbot.command;

import weatherbot.api.WeatherApiException;
import weatherbot.format.WeatherFormatter;
import weatherbot.model.Location;
import weatherbot.service.WeatherService;
import weatherbot.storage.UserCityStorage;

import java.util.List;
import java.util.Optional;

public class SetCityCommand implements CommandHandler {
    private static final String NO_CITY_TEXT = "Укажите город, например: /setcity Москва";

    private final WeatherService service;
    private final WeatherFormatter formatter;
    private final UserCityStorage storage;

    public SetCityCommand(WeatherService service, WeatherFormatter formatter, UserCityStorage storage) {
        this.service = service;
        this.formatter = formatter;
        this.storage = storage;
    }

    @Override
    public String getName() {
        return "setcity";
    }

    @Override
    public String getUsage() {
        return "/setcity город";
    }

    @Override
    public String getDescription() {
        return "запомнить ваш город, тогда /now и /forecast работают без названия";
    }

    @Override
    public String handle(long chatId, String arguments) throws WeatherApiException {
        if (arguments.isBlank()) {
            return showCurrentCity(chatId);
        }
        List<Location> locations = service.findLocations(arguments);
        if (locations.isEmpty()) {
            throw new WeatherApiException("Город «" + arguments + "» не найден. Проверьте название.");
        }
        storage.set(chatId, arguments);
        return "Ваш город: " + formatter.formatLocation(locations.get(0))
                + ". Теперь /now и /forecast работают без названия города.";
    }

    private String showCurrentCity(long chatId) throws WeatherApiException {
        Optional<String> city = storage.get(chatId);
        if (city.isEmpty()) {
            throw new WeatherApiException(NO_CITY_TEXT);
        }
        return "Ваш город: " + city.get() + ". Чтобы изменить, напишите /setcity и новый город.";
    }
}