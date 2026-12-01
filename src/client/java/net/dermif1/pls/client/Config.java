package net.dermif1.pls.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static final Path GameDir = FabricLoader.getInstance().getGameDir();
    public boolean enabled = true;
    public int width = 960;          // 0 = оригінальний розмір картинки
    public int height = 540;
    public File loadingFile = GameDir.resolve("config").resolve("pre-load-screen").resolve("loading.png").toFile();

    private static Config instance;

    public static synchronized Config get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static final String TEMPLATE = """
            # Pre-load Screen
            # Show splash window (true/false)
            enabled=true
            # Size of splash window, if size=0, then size will be original.
            width=960
            height=540
            # Path to starter image/gif
            path=./config/pre-load-screen/loading.png
            """;

    private static Config load() {
        Config cfg = new Config();
        Path file = FabricLoader.getInstance().getConfigDir()
                .resolve(PreLoadScreenClient.MOD_ID).resolve("pre-load-screen.properties");
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, TEMPLATE, StandardCharsets.UTF_8);
                return cfg;
            }
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                p.load(r);
            }
            cfg.enabled = Boolean.parseBoolean(p.getProperty("enabled", "true").trim());
            cfg.width = parseInt(p, "width", cfg.width, 0, 7680);
            cfg.height = parseInt(p, "height", cfg.height, 0, 4320);
            cfg.loadingFile = GameDir.resolve(p.getProperty("path", "./config/pre-load-screen/loading.png")).toFile();

        } catch (IOException e) {
            e.printStackTrace();
        }
        return cfg;
    }

    private static int parseInt(Properties p, String key, int def, int min, int max) {
        try {
            int v = Integer.parseInt(p.getProperty(key, String.valueOf(def)).trim());
            return Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}