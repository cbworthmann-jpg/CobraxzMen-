package de.cobrax.menu;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Merkt sich die Einnahmen seit dem Spielstart. */
public final class Earnings {
    private static final Map<String, Double> BY_PLAYER = new HashMap<>();
    private static double total;

    public static void add(String player, double amount) {
        total += amount;
        BY_PLAYER.merge(player, amount, Double::sum);
    }

    public static void reset() {
        total = 0;
        BY_PLAYER.clear();
    }

    public static double total() {
        return total;
    }

    public static List<Map.Entry<String, Double>> top3() {
        return BY_PLAYER.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .toList();
    }

    public static String format(double value) {
        String[] units = {"", "K", "M", "B", "T"};
        int i = 0;
        while (value >= 1000 && i < units.length - 1) {
            value /= 1000;
            i++;
        }
        // abrunden, damit nie mehr angezeigt wird als wirklich da ist
        String number = String.format(Locale.ROOT, "%.2f", Math.floor(value * 100 + 1e-6) / 100);
        number = number.replaceAll("\\.?0+$", "");
        return "$" + number + units[i];
    }
}
