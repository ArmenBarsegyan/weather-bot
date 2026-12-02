package weatherbot.command;

import weatherbot.api.GeocodingClient;
import weatherbot.api.HttpJsonClient;
import weatherbot.api.WeatherClient;
import weatherbot.config.AppConfig;
import weatherbot.format.WeatherFormatter;
import weatherbot.service.WeatherService;
import weatherbot.storage.UserCityStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Собирает все части бота вместе: клиенты, сервис, хранилище и команды.
 */
public final class CommandRouterFactory {
    private CommandRouterFactory() {
    }

    public static CommandRouter create(AppConfig config) {
        HttpJsonClient httpClient = new HttpJsonClient(config);
        WeatherService service = new WeatherService(
                new GeocodingClient(httpClient, config), new WeatherClient(httpClient, config), config);
        WeatherFormatter formatter = new WeatherFormatter();
        UserCityStorage storage = new UserCityStorage();
        CityResolver cityResolver = new CityResolver(storage);

        List<CommandHandler> commands = List.of(
                new NowCommand(service, formatter, cityResolver),
                new ForecastCommand(service, formatter, cityResolver, config.getInt("forecast.default.days")),
                new CompareCommand(service, formatter, storage),
                new FindCommand(service, formatter),
                new SetCityCommand(service, formatter, storage));
        HelpCommand helpCommand = new HelpCommand(commands);

        List<CommandHandler> allCommands = new ArrayList<>(commands);
        allCommands.add(helpCommand);
        allCommands.add(new StartCommand(helpCommand));
        return new CommandRouter(allCommands);
    }
}