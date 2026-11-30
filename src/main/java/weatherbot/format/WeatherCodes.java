package weatherbot.format;

import java.util.Map;

/**
 * Расшифровка кодов погоды WMO, которые возвращает Open-Meteo.
 */
public final class WeatherCodes {
    private static final String UNKNOWN = "Неизвестно";

    private static final Map<Integer, String> DESCRIPTIONS = Map.ofEntries(
            Map.entry(0, "Ясно"),
            Map.entry(1, "В основном ясно"),
            Map.entry(2, "Переменная облачность"),
            Map.entry(3, "Пасмурно"),
            Map.entry(45, "Туман"),
            Map.entry(48, "Изморозь"),
            Map.entry(51, "Лёгкая морось"),
            Map.entry(53, "Морось"),
            Map.entry(55, "Сильная морось"),
            Map.entry(56, "Ледяная морось"),
            Map.entry(57, "Сильная ледяная морось"),
            Map.entry(61, "Небольшой дождь"),
            Map.entry(63, "Дождь"),
            Map.entry(65, "Сильный дождь"),
            Map.entry(66, "Ледяной дождь"),
            Map.entry(67, "Сильный ледяной дождь"),
            Map.entry(71, "Небольшой снег"),
            Map.entry(73, "Снег"),
            Map.entry(75, "Сильный снег"),
            Map.entry(77, "Снежная крупа"),
            Map.entry(80, "Небольшой ливень"),
            Map.entry(81, "Ливень"),
            Map.entry(82, "Сильный ливень"),
            Map.entry(85, "Небольшой снегопад"),
            Map.entry(86, "Сильный снегопад"),
            Map.entry(95, "Гроза"),
            Map.entry(96, "Гроза с небольшим градом"),
            Map.entry(99, "Гроза с сильным градом"));

    private WeatherCodes() {
    }

    public static String describe(int code) {
        return DESCRIPTIONS.getOrDefault(code, UNKNOWN);
    }
}