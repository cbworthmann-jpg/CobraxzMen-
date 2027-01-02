package de.cobrax.menu;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MoneyParser {
    public static final double MINIMUM = 1_000_000;

    // Vor dem Namen ist nur ein Rang erlaubt, sonst koennte man die Animation per Chat faelschen.
    // Das $ ist freiwillig, Gross- und Kleinschreibung ist egal.
    // Vor dem Namen: Kopf-Bild ("[Name head]"), Raenge in [] und Symbole. Normaler Text ist nicht erlaubt.
    private static final String NAME =
            "^(?:\\[[^\\]]{0,80}\\]|[^A-Za-z0-9_.:\\[\\]<>])*(\\.?[A-Za-z0-9_]{1,16})\\s+";
    private static final String AMOUNT =
            "\\$?\\s*([0-9](?:[0-9.,]*[0-9])?)\\s?([KMBT])?\\s?\\$?(?![A-Za-z0-9])";

    // Englisch: "Steve paid you $2M"
    private static final Pattern ENGLISH = Pattern.compile(
            NAME + "(?:has )?paid you\\s+" + AMOUNT, Pattern.CASE_INSENSITIVE);
    // Deutsch: "Steve hat dir $2M gezahlt"
    private static final Pattern GERMAN = Pattern.compile(
            NAME + "hat\\s+dir\\s+" + AMOUNT + "\\s+(?:gezahlt|bezahlt|geschickt|gesendet|\u00fcberwiesen)",
            Pattern.CASE_INSENSITIVE);

    public record Payment(String player, double amount, String text) {}

    public static Payment parse(String line) {
        // Farbcodes und Sonder-Leerzeichen entfernen
        String clean = line.replaceAll("\u00a7.", "").replace('\u00a0', ' ').trim();
        Matcher m = ENGLISH.matcher(clean);
        if (!m.find()) {
            m = GERMAN.matcher(clean);
            if (!m.find()) return null;
        }
        String suffix = m.group(3) == null ? "" : m.group(3).toUpperCase(java.util.Locale.ROOT);
        String number = normalize(m.group(2), suffix.isEmpty());
        double amount;
        try {
            amount = Double.parseDouble(number);
        } catch (NumberFormatException e) {
            return null;
        }
        amount *= switch (suffix) {
            case "K" -> 1e3;
            case "M" -> 1e6;
            case "B" -> 1e9;
            case "T" -> 1e12;
            default -> 1;
        };
        return new Payment(m.group(1), amount, "$" + number + suffix);
    }

    // "2,000,000" und "2.000.000" sind Tausender, "2,5" und "2.5" sind Kommazahlen
    private static String normalize(String number, boolean noSuffix) {
        if (number.matches("\\d{1,3}(,\\d{3})+(\\.\\d+)?")) return number.replace(",", "");
        if (number.matches("\\d{1,3}(\\.\\d{3})+(,\\d+)?") && (noSuffix || number.indexOf('.') != number.lastIndexOf('.'))) {
            return number.replace(".", "").replace(',', '.');
        }
        return number.replace(',', '.');
    }
}
