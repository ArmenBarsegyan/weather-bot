package weatherbot.bot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

public class WeatherBot implements LongPollingSingleThreadUpdateConsumer {
    private static final String START_COMMAND = "/start";
    private static final String WELCOME_TEXT = "Привет! Я бот погоды. Скоро научусь показывать погоду в любом городе.";
    private static final String UNKNOWN_TEXT = "Пока я понимаю только команду /start.";
    private static final String TEXT_ONLY_TEXT = "Я понимаю только текст.";

    private final TelegramClient telegramClient;

    public WeatherBot(String token) {
        this.telegramClient = new OkHttpTelegramClient(token);
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        long chatId = update.getMessage().getChatId();
        if (!update.getMessage().hasText()) {
            send(chatId, TEXT_ONLY_TEXT);
            return;
        }
        String text = update.getMessage().getText().trim();
        send(chatId, START_COMMAND.equals(text) ? WELCOME_TEXT : UNKNOWN_TEXT);
    }

    private void send(long chatId, String text) {
        try {
            telegramClient.execute(new SendMessage(String.valueOf(chatId), text));
        } catch (TelegramApiException e) {
            System.out.println("Не удалось отправить сообщение: " + e.getMessage());
        }
    }
}