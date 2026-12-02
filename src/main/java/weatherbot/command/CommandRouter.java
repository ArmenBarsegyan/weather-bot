package weatherbot.command;

import weatherbot.api.WeatherApiException;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Разбирает текст сообщения и передаёт его нужной команде.
 */
public class CommandRouter {
    private static final String COMMAND_PREFIX = "/";
    private static final String BOT_MENTION = "@";
    private static final String WORD_SEPARATOR = "\\s+";
    private static final int COMMAND_AND_ARGUMENTS = 2;
    private static final String NOT_COMMAND_TEXT = "Я понимаю только команды, они начинаются с /. Список команд: /help";
    private static final String UNKNOWN_COMMAND_TEXT = "Неизвестная команда. Список команд: /help";
    private static final String INTERNAL_ERROR_TEXT = "Что-то пошло не так. Попробуйте ещё раз позже.";

    private final Map<String, CommandHandler> handlers = new HashMap<>();

    public CommandRouter(List<CommandHandler> commands) {
        for (CommandHandler command : commands) {
            handlers.put(command.getName(), command);
        }
    }

    public String handle(long chatId, String text) {
        String trimmed = text.trim();
        if (!trimmed.startsWith(COMMAND_PREFIX)) {
            return NOT_COMMAND_TEXT;
        }
        String[] parts = trimmed.split(WORD_SEPARATOR, COMMAND_AND_ARGUMENTS);
        String arguments = "";
        if (parts.length == COMMAND_AND_ARGUMENTS) {
            arguments = parts[1].trim();
        }
        CommandHandler handler = handlers.get(extractName(parts[0]));
        if (handler == null) {
            return UNKNOWN_COMMAND_TEXT;
        }
        try {
            return handler.handle(chatId, arguments);
        } catch (WeatherApiException e) {
            return e.getMessage();
        } catch (RuntimeException e) {
            System.out.println("Ошибка при выполнении команды: " + e);
            return INTERNAL_ERROR_TEXT;
        }
    }

    private String extractName(String commandWord) {
        String name = commandWord.substring(COMMAND_PREFIX.length());
        int mentionIndex = name.indexOf(BOT_MENTION);
        if (mentionIndex >= 0) {
            name = name.substring(0, mentionIndex);
        }
        return name.toLowerCase(Locale.ROOT);
    }
}