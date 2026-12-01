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
    private static int width = 1024;
    private static int height = 1024;
    private static JWindow splashScreen;
    public static Window getSplashWindow() {
        return splashScreen;
    }

    public static void create() {
        if (System.getProperty("os.name").toLowerCase().contains("mac")) throw new Error("Compatibility OS Error: Mac os is not work, for now.");
        URL ImageURL = getImageURL();

        splashScreen = new JWindow();
        splashScreen.setAlwaysOnTop(true);
        splashScreen.setSize(width, height);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.BLACK);
        root.add(new JLabel(new ImageIcon(ImageURL)), BorderLayout.CENTER);

        splashScreen.setContentPane(root);
        splashScreen.pack();
        splashScreen.setLocationRelativeTo(null); // по центру екрана
        splashScreen.setVisible(true);
    }

    private static @NonNull URL getImageURL() {
        URL ImageURL;
        File loadingImage = FabricLoader.getInstance().getConfigDir().resolve(PreLoadScreenClient.MOD_ID).resolve("loading.png").toFile();
        File loadingGIF = FabricLoader.getInstance().getConfigDir().resolve(PreLoadScreenClient.MOD_ID).resolve("loading.gif").toFile();

        try {
            if (loadingGIF.exists()) ImageURL = loadingGIF.toURI().toURL();
            else if (loadingImage.exists()) ImageURL = loadingImage.toURI().toURL();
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
