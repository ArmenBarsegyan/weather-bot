package weatherbot.command;

import weatherbot.api.WeatherApiException;
import weatherbot.format.WeatherFormatter;
import weatherbot.service.WeatherService;

import java.util.Arrays;

public class ForecastCommand implements CommandHandler {
    private static final String DAYS_PATTERN = "\\d{1,9}";
    private static final String WORD_SEPARATOR = "\\s+";

    private final WeatherService service;
    private final WeatherFormatter formatter;
    private final CityResolver cityResolver;
    private final int defaultDays;

    public ForecastCommand(WeatherService service, WeatherFormatter formatter,
                           CityResolver cityResolver, int defaultDays) {
        this.service = service;
        this.formatter = formatter;
        this.cityResolver = cityResolver;
        this.defaultDays = defaultDays;
    }

    @Override
    public String getName() {
        return "forecast";
    }

    @Override
    public String getUsage() {
        return "/forecast [город] [дни]";
    }

    @Override
    public String getDescription() {
        return "прогноз на несколько дней (по умолчанию " + defaultDays
                + ", максимум " + service.getMaxForecastDays() + ")";
    }

    @Override
    public String handle(long chatId, String arguments) throws WeatherApiException {
        String[] words = arguments.isBlank() ? new String[0] : arguments.trim().split(WORD_SEPARATOR);
        int days = defaultDays;
        int cityWordsCount = words.length;
        if (words.length > 0 && words[words.length - 1].matches(DAYS_PATTERN)) {
            days = Integer.parseInt(words[words.length - 1]);
            cityWordsCount--;
        }
        String cityArgument = String.join(" ", Arrays.copyOf(words, cityWordsCount));
        String city = cityResolver.resolve(chatId, cityArgument);
        return formatter.formatForecast(service.getForecast(city, days));
    }
}