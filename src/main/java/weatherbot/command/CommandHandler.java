package weatherbot.command;

import weatherbot.api.WeatherApiException;

/**
 * Общий контракт команды бота. Каждая команда отвечает за свою работу,
 * а выбор нужной команды делает CommandRouter.
 */
public interface CommandHandler {
    String getName();

    String getUsage();

    String getDescription();

    String handle(long chatId, String arguments) throws WeatherApiException;
}