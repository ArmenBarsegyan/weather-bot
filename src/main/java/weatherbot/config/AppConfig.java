package weatherbot.config;

public class AppConfig {
    private static final String TOKEN_VARIABLE = "TELEGRAM_BOT_TOKEN";

    public String getToken() {
        String token = System.getenv(TOKEN_VARIABLE);
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Не задана переменная окружения " + TOKEN_VARIABLE);
        }
        return token.trim();
    }
}