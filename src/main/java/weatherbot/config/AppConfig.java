package weatherbot.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class AppConfig {
    private static final String TOKEN_VARIABLE = "TELEGRAM_BOT_TOKEN";
    private static final String CONFIG_FILE = "/config.properties";

    private final Properties properties = new Properties();

    public AppConfig() {
        try (InputStream stream = AppConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (stream == null) {
                throw new IllegalStateException("Не найден файл настроек " + CONFIG_FILE);
            }
            properties.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать файл настроек " + CONFIG_FILE, e);
        }
    }

    public String getToken() {
        String token = System.getenv(TOKEN_VARIABLE);
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Не задана переменная окружения " + TOKEN_VARIABLE);
        }
        return token.trim();
    }

    public String getString(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("В настройках нет параметра " + key);
        }
        return value.trim();
    }

    public int getInt(String key) {
        try {
            return Integer.parseInt(getString(key));
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Параметр " + key + " должен быть числом");
        }
    }
}