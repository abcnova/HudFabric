package dev.nova.hudfabric.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.awt.Desktop;

/** A local-only settings backup file. Nothing is uploaded or transmitted. */
public final class HudFabricSettingsFile {
    private static final Path EXPORT = FabricLoader.getInstance().getConfigDir()
            .resolve("hudfabric").resolve("exports").resolve("hudfabric-settings.json");
    private static final long MAX_BYTES = 64_000;

    private HudFabricSettingsFile() { }

    public static Path path() {
        return EXPORT;
    }

    public static void export(String json) throws IOException {
        Files.createDirectories(EXPORT.getParent());
        Path temporary = EXPORT.resolveSibling(EXPORT.getFileName() + ".tmp");
        try {
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, EXPORT, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, EXPORT, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static void openExportDirectory() throws IOException {
        Files.createDirectories(EXPORT.getParent());
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            throw new IOException("Opening folders is not supported on this device.");
        }
        Desktop.getDesktop().open(EXPORT.getParent().toFile());
    }

    public static String read() throws IOException {
        if (!Files.isRegularFile(EXPORT) || Files.size(EXPORT) > MAX_BYTES) {
            throw new IOException("Settings file is missing or too large.");
        }
        return Files.readString(EXPORT, StandardCharsets.UTF_8);
    }
}
