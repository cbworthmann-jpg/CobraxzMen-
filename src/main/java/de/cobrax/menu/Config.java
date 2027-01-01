package de.cobrax.menu;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cobraxmenu.properties");

    public static final long[] GOALS = {10_000_000L, 50_000_000L, 100_000_000L, 500_000_000L, 1_000_000_000L};
    public static final long[] LIMITS = {10_000L, 100_000L, 500_000L, 1_000_000L, 2_000_000L};

    public static boolean moneyAnimation = true;
    public static boolean counter = true;
    public static boolean goalBar = true;
    public static boolean topPayers = true;
    public static boolean hideSmall = false;
    public static boolean history = true;
    public static int goalIndex = 1;
    public static int limitIndex = 1;

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            p.load(in);
        } catch (IOException e) {
            System.err.println("Cobrax Menu: Einstellungen nicht lesbar: " + e.getMessage());
            return;
        }
        moneyAnimation = bool(p, "moneyAnimation", moneyAnimation);
        counter = bool(p, "counter", counter);
        goalBar = bool(p, "goalBar", goalBar);
        topPayers = bool(p, "topPayers", topPayers);
        hideSmall = bool(p, "hideSmall", hideSmall);
        history = bool(p, "history", history);
        goalIndex = index(p, "goalIndex", goalIndex, GOALS.length);
        limitIndex = index(p, "limitIndex", limitIndex, LIMITS.length);
    }

    private static boolean bool(Properties p, String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(fallback)));
    }

    private static int index(Properties p, String key, int fallback, int size) {
        try {
            return Math.floorMod(Integer.parseInt(p.getProperty(key, "" + fallback)), size);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("moneyAnimation", "" + moneyAnimation);
        p.setProperty("counter", "" + counter);
        p.setProperty("goalBar", "" + goalBar);
        p.setProperty("topPayers", "" + topPayers);
        p.setProperty("hideSmall", "" + hideSmall);
        p.setProperty("history", "" + history);
        p.setProperty("goalIndex", "" + goalIndex);
        p.setProperty("limitIndex", "" + limitIndex);
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "Cobrax Menu");
        } catch (IOException e) {
            System.err.println("Cobrax Menu: Einstellungen nicht speicherbar: " + e.getMessage());
        }
    }
}
