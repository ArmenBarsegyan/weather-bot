package weatherbot.command;

import weatherbot.api.WeatherApiException;
import weatherbot.format.WeatherFormatter;
import weatherbot.service.WeatherService;

public class NowCommand implements CommandHandler {
    private final WeatherService service;
    private final WeatherFormatter formatter;
    private final CityResolver cityResolver;

    public NowCommand(WeatherService service, WeatherFormatter formatter, CityResolver cityResolver) {
        this.service = service;
        this.formatter = formatter;
        this.cityResolver = cityResolver;
    }

    @Override
    public String getName() {
        return "now";
    }

    @Override
    public String getUsage() {
        return "/now [город]";
    }

    @Override
    public String getDescription() {
        return "погода сейчас";
    }

    @Override
    public String handle(long chatId, String arguments) throws WeatherApiException {
        String city = cityResolver.resolve(chatId, arguments);
        return formatter.formatCurrent(service.getCurrentWeather(city));
    }
}