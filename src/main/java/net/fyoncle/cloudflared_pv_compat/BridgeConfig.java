package net.fyoncle.cloudflared_pv_compat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class BridgeConfig {
    public enum Mode {
        AUTO, ALWAYS, NEVER
    }

    private static Mode mode = Mode.AUTO;

    public static Mode mode() {
        return mode;
    }

    /** config/cloudflared_pv_compat.properties -> bridge=auto|always|never */
    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("cloudflared_pv_compat.properties");
        Properties p = new Properties();
        try {
            if (Files.isRegularFile(file)) {
                try (var in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                p.setProperty("bridge", "auto");
                try (var out = Files.newOutputStream(file)) {
                    p.store(out, "auto = bridge only when joined via cloudflared://, always, never");
                }
            }
        } catch (IOException ignored) {
        }
        try {
            mode = Mode.valueOf(p.getProperty("bridge", "auto").trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            mode = Mode.AUTO;
        }
    }

    private BridgeConfig() {
    }
}
