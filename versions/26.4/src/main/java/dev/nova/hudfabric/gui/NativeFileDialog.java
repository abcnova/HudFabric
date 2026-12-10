package dev.nova.hudfabric.gui;

import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDL_DialogFileCallback;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;

/**
 * The operating system's own open/save dialog (on Windows the normal Explorer dialog).
 * Minecraft 26.3 uses SDL, which shows the dialog itself; it has to be started on the game thread.
 */
public final class NativeFileDialog {
    public static final String[] SETTINGS = {"*.json"};
    public static final String[] IMAGES = {"*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"};

    private NativeFileDialog() { }

    /** Completes with the chosen file, or with null when the dialog was cancelled. */
    public static CompletableFuture<Path> choose(String title, boolean save, String suggestedName, Path folder, String description, String... patterns) {
        CompletableFuture<Path> result = new CompletableFuture<>();
        Minecraft.getInstance().execute(() -> {
            // Everything the dialog reads must stay alive until it answers.
            SDL_DialogFileFilter.Buffer filters = SDL_DialogFileFilter.calloc(1);
            ByteBuffer name = MemoryUtil.memUTF8(description);
            ByteBuffer pattern = MemoryUtil.memUTF8(String.join(";", java.util.Arrays.stream(patterns).map(p -> p.substring(2)).toList()));
            filters.get(0).name(name).pattern(pattern);
            SDL_DialogFileCallback[] holder = new SDL_DialogFileCallback[1];
            Runnable free = () -> { filters.free(); MemoryUtil.memFree(name); MemoryUtil.memFree(pattern); if (holder[0] != null) holder[0].free(); };
            holder[0] = SDL_DialogFileCallback.create((userdata, files, filter) -> {
                try {
                    if (files == MemoryUtil.NULL) result.completeExceptionally(new java.io.IOException("The file dialog failed."));
                    else {
                        long first = MemoryUtil.memGetAddress(files);
                        result.complete(first == MemoryUtil.NULL ? null : withExtension(Path.of(MemoryUtil.memUTF8(first)), save, patterns));
                    }
                } catch (RuntimeException exception) {
                    result.completeExceptionally(exception);
                } finally {
                    Minecraft.getInstance().execute(free); // not inside its own callback
                }
            });
            int props = SDLProperties.SDL_CreateProperties();
            try {
                SDLProperties.SDL_SetStringProperty(props, SDLDialog.SDL_PROP_FILE_DIALOG_TITLE_STRING, title);
                if (folder != null) SDLProperties.SDL_SetStringProperty(props, SDLDialog.SDL_PROP_FILE_DIALOG_LOCATION_STRING, save ? folder.resolve(suggestedName).toString() : folder.toString());
                SDLProperties.SDL_SetPointerProperty(props, SDLDialog.SDL_PROP_FILE_DIALOG_FILTERS_POINTER, filters.address());
                SDLProperties.SDL_SetNumberProperty(props, SDLDialog.SDL_PROP_FILE_DIALOG_NFILTERS_NUMBER, 1);
                SDLDialog.SDL_ShowFileDialogWithProperties(save ? SDLDialog.SDL_FILEDIALOG_SAVEFILE : SDLDialog.SDL_FILEDIALOG_OPENFILE, holder[0], MemoryUtil.NULL, props);
            } catch (RuntimeException exception) {
                result.completeExceptionally(exception);
                free.run();
            } finally {
                SDLProperties.SDL_DestroyProperties(props);
            }
        });
        return result;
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
}
