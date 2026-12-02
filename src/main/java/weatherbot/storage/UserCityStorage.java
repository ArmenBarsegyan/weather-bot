package weatherbot.storage;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Хранит город по умолчанию для каждого чата. Данные лежат в памяти и пропадают при перезапуске бота.
 */
public class UserCityStorage {
    private final Map<Long, String> cities = new ConcurrentHashMap<>();

    public Optional<String> get(long chatId) {
        return Optional.ofNullable(cities.get(chatId));
    }

    public void set(long chatId, String city) {
        cities.put(chatId, city);
    }
}