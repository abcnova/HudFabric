package dev.nova.hudfabric.gui;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/**
 * The operating system's own open/save dialog (on Windows the normal Explorer dialog).
 * MinecraftClient runs Java without a desktop toolkit, so this uses the dialog library that ships with the game.
 */
public final class NativeFileDialog {
    public static final String[] SETTINGS = {"*.json"};
    public static final String[] IMAGES = {"*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"};

    private NativeFileDialog() { }

    /** Completes with the chosen file, or with null when the dialog was cancelled. Call it from the game thread. */
    public static CompletableFuture<Path> choose(String title, boolean save, String suggestedName, Path folder, String description, String... patterns) {
        return CompletableFuture.supplyAsync(() -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(patterns.length);
                for (String pattern : patterns) filters.put(stack.UTF8(pattern));
                filters.flip();
                String start = folder == null ? "" : save ? folder.resolve(suggestedName).toString() : folder + java.io.File.separator;
                String chosen = save ? TinyFileDialogs.tinyfd_saveFileDialog(clean(title), start, filters, description)
                        : TinyFileDialogs.tinyfd_openFileDialog(clean(title), start, filters, description, false);
                return chosen == null || chosen.isBlank() ? null : withExtension(Path.of(chosen), save, patterns);
            }
        });
    }

    /** Same as {@link #choose}, but waits; only for worker threads. */
    public static Path chooseNow(String title, boolean save, String suggestedName, Path folder, String description, String... patterns) throws java.io.IOException {
        try {
            return choose(title, save, suggestedName, folder, description, patterns).get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new java.io.IOException("The file dialog was interrupted.", exception);
        } catch (java.util.concurrent.ExecutionException exception) {
            throw new java.io.IOException("Could not open the file dialog.", exception.getCause());
        }
    }

    static Path withExtension(Path path, boolean save, String... patterns) {
        String name = path.getFileName().toString(), extension = patterns[0].substring(1);
        return save && !name.toLowerCase(java.util.Locale.ROOT).endsWith(extension) ? path.resolveSibling(name + extension) : path;
    }

    // The dialog library rejects quotes and some symbols in titles.
    private static String clean(String title) { return title.replaceAll("[\"'`]", ""); }
}
