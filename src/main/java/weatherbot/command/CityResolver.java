package weatherbot.command;

import weatherbot.api.WeatherApiException;
import weatherbot.storage.UserCityStorage;

/**
 * Определяет город для команды: из аргумента или из сохранённого города пользователя.
 */
public class CityResolver {
    private static final String NO_CITY_TEXT =
            "Укажите город, например: /now Москва. Или сохраните свой город командой /setcity Москва.";

    private final UserCityStorage storage;

    public CityResolver(UserCityStorage storage) {
        this.storage = storage;
    }

    public String resolve(long chatId, String cityArgument) throws WeatherApiException {
        if (!cityArgument.isBlank()) {
            return cityArgument.trim();
        }
        return storage.get(chatId).orElseThrow(() -> new WeatherApiException(NO_CITY_TEXT));
    }
}