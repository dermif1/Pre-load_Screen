package net.dermif1.pls.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

public class SplashScreen {
    private static JWindow splashScreen;
    public static Window getSplashWindow() {
        return splashScreen;
    }

    public static void create() {
        if (System.getProperty("os.name").toLowerCase().contains("mac")) throw new Error("Compatibility OS Error: Mac os is not work, for now.");
        Config cfg = Entrypoint.CONFIG;

        URL ImageURL = getImageURL();

        splashScreen = new JWindow();
        splashScreen.setAlwaysOnTop(true);

        ImageIcon icon = new ImageIcon(ImageURL);
        boolean gif = ImageURL.getPath().toLowerCase().endsWith(".gif");
        if (!gif && cfg.width > 0 && cfg.height > 0) {
            icon = new ImageIcon(icon.getImage()
                    .getScaledInstance(cfg.width, cfg.height, Image.SCALE_SMOOTH));
        } else if (!gif && cfg.width > 0) {
            int srcW = icon.getIconWidth();
            int srcH = icon.getIconHeight();
            int w = cfg.width;
            int h = srcH * w / srcW;   // висота за пропорціями
            icon = new ImageIcon(icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
        }

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.BLACK);
        root.add(new JLabel(icon), BorderLayout.CENTER);

        splashScreen.setContentPane(root);
        splashScreen.pack();
        splashScreen.setLocationRelativeTo(null); // по центру екрана
        splashScreen.setVisible(true);
    }

    private static @NonNull URL getImageURL() {
        URL ImageURL;

        try {
            if (Entrypoint.CONFIG.loadingFile.exists()) ImageURL = Entrypoint.CONFIG.loadingFile.toURL();
            else throw new RuntimeException("Nothing to render");
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid loading image URL", e);
        }
        return ImageURL;
    }

    public static void close() {
        SwingUtilities.invokeLater(() -> {
            if (splashScreen != null) {
                splashScreen.dispose();
                splashScreen = null;
            }
        });
    }
}
