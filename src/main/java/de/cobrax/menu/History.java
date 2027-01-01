package de.cobrax.menu;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Alle Zahlungen, dauerhaft gespeichert (eine Zeile pro Zahlung: Zeit, Name, Betrag). */
public final class History {
    public record Entry(long time, String player, double amount) {}

    public record Total(String player, double sum, double biggest) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static Path file;

    public static void load() {
        load(FabricLoader.getInstance().getConfigDir().resolve("cobraxmenu-history.txt"));
    }

    static void load(Path path) {
        file = path;
        ENTRIES.clear();
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] part = line.split("\t");
                if (part.length != 3) continue;
                try {
                    ENTRIES.add(new Entry(Long.parseLong(part[0]), part[1], Double.parseDouble(part[2])));
                } catch (NumberFormatException ignored) {
                    // kaputte Zeile ueberspringen
                }
            }
        } catch (IOException e) {
            System.err.println("Cobrax Menu: Verlauf nicht lesbar: " + e.getMessage());
        }
    }

    public static void add(String player, double amount) {
        Entry entry = new Entry(System.currentTimeMillis(), player, amount);
        ENTRIES.add(entry);
        try {
            Files.writeString(file, entry.time() + "\t" + player + "\t" + amount + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Cobrax Menu: Verlauf nicht speicherbar: " + e.getMessage());
        }
    }

    /** Die neuesten zuerst. */
    public static List<Entry> latest(int count) {
        List<Entry> result = new ArrayList<>();
        for (int i = ENTRIES.size() - 1; i >= 0 && result.size() < count; i--) {
            result.add(ENTRIES.get(i));
        }
        return result;
    }

    /** Summe pro Spieler, die groesste Summe zuerst. */
    public static List<Total> totals(int count) {
        Map<String, Total> byName = new HashMap<>();
        for (Entry e : ENTRIES) {
            byName.merge(e.player(), new Total(e.player(), e.amount(), e.amount()),
                    (a, b) -> new Total(a.player(), a.sum() + b.sum(), Math.max(a.biggest(), b.biggest())));
        }
        return byName.values().stream()
                .sorted((a, b) -> Double.compare(b.sum(), a.sum()))
                .limit(count)
                .toList();
    }

    /** Die groesste einzelne Zahlung, oder null. */
    public static Entry record() {
        Entry best = null;
        for (Entry e : ENTRIES) {
            if (best == null || e.amount() > best.amount()) best = e;
        }
        return best;
    }
}
