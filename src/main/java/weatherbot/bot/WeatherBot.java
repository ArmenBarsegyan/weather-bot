package weatherbot.bot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import weatherbot.command.CommandRouter;

public class WeatherBot implements LongPollingSingleThreadUpdateConsumer {
    private static final String TEXT_ONLY_TEXT = "Я понимаю только текст. Список команд: /help";

    private final TelegramClient telegramClient;
    private final CommandRouter router;

    public WeatherBot(String token, CommandRouter router) {
        this.telegramClient = new OkHttpTelegramClient(token);
        this.router = router;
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
        send(chatId, router.handle(chatId, update.getMessage().getText()));
    }

    private void send(long chatId, String text) {
        try {
            telegramClient.execute(new SendMessage(String.valueOf(chatId), text));
        } catch (TelegramApiException e) {
            System.out.println("Не удалось отправить сообщение: " + e.getMessage());
        }
    }
}