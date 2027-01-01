package de.cobrax.menu;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MoneyParser {
    public static final double MINIMUM = 1_000_000;

    // Vor dem Namen ist nur ein Rang erlaubt, sonst koennte man die Animation per Chat faelschen.
    // Das $ ist freiwillig, Gross- und Kleinschreibung ist egal.
    private static final Pattern PAID = Pattern.compile(
            "^(?:(?:\\[[^\\]:]{1,20}\\]|\\+)\\s*)?(\\.?[A-Za-z0-9_]{1,16}) (?:has )?paid you \\$?\\s?"
                    + "([0-9][0-9,]*(?:\\.[0-9]+)?)\\s?([KMBT])?(?![A-Za-z0-9])",
            Pattern.CASE_INSENSITIVE);

    public record Payment(String player, double amount, String text) {}

    public static Payment parse(String line) {
        // Farbcodes und Sonder-Leerzeichen entfernen
        String clean = line.replaceAll("\u00a7.", "").replace('\u00a0', ' ').trim();
        Matcher m = PAID.matcher(clean);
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
