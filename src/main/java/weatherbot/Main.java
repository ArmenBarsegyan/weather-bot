package weatherbot;

import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import weatherbot.bot.WeatherBot;
import weatherbot.command.CommandRouterFactory;
import weatherbot.config.AppConfig;

public class Main {
    public static void main(String[] args) {
        try (TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication()) {
            AppConfig config = new AppConfig();
            String token = config.getToken();
            application.registerBot(token, new WeatherBot(token, CommandRouterFactory.create(config)));
            System.out.println("Бот запущен. Для остановки нажмите Stop.");
            Thread.currentThread().join();
        } catch (Exception e) {
            System.out.println("Не удалось запустить бота: " + e.getMessage());
        }
    }
}