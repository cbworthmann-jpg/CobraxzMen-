package de.cobrax.menu;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MoneyParser {
    public static final double MINIMUM = 2_000_000;

    // Name muss ganz am Anfang stehen, damit Spieler die Animation nicht per Chat faelschen koennen
    private static final Pattern PAID = Pattern.compile(
            "^\\s*(\\.?[A-Za-z0-9_]{1,16}) paid you \\$\\s?([0-9][0-9,]*(?:\\.[0-9]+)?)\\s?([KMBTkmbt])?(?![A-Za-z0-9])");

    public record Payment(String player, double amount, String text) {}

    public static Payment parse(String line) {
        Matcher m = PAID.matcher(line);
        if (!m.find()) return null;
        double amount = Double.parseDouble(m.group(2).replace(",", ""));
        String suffix = m.group(3) == null ? "" : m.group(3).toUpperCase(java.util.Locale.ROOT);
        amount *= switch (suffix) {
            case "K" -> 1e3;
            case "M" -> 1e6;
            case "B" -> 1e9;
            case "T" -> 1e12;
            default -> 1;
        };
        return new Payment(m.group(1), amount, "$" + m.group(2) + suffix);
    }
}
