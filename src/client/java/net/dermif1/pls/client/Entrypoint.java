package net.dermif1.pls.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import javax.swing.*;
import java.awt.*;

import static net.dermif1.pls.client.SplashScreen.getSplashWindow;

public class Entrypoint implements PreLaunchEntrypoint {
    public static Config CONFIG;
    @Override
    public void onPreLaunch() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) return;
        if (GraphicsEnvironment.isHeadless()) return;
        CONFIG=Config.get();
        try {
            SwingUtilities.invokeAndWait(SplashScreen::create);
        } catch (Exception e) {
            SplashScreen.close();
            e.printStackTrace();
        }
        installSafetyNets(Thread.currentThread());
    }

    private static void installSafetyNets(Thread thread) {
        Thread watchdog = new Thread(() -> {
            long start = System.currentTimeMillis();
            while (getSplashWindow() != null) {
                if (!thread.isAlive() || System.currentTimeMillis() - start > 120_000) {
                    SplashScreen.close();
                    return;
                }
                try { Thread.sleep(500); } catch (InterruptedException e) { return; }
            }
        }, "splash-watchdog");
        watchdog.setDaemon(true); // обов'язково, інакше сам тримає JVM живим
        watchdog.start();
    }
}
