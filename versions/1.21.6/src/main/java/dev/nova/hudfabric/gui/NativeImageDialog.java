package dev.nova.hudfabric.gui;

import java.awt.EventQueue;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

/** Opens the operating system's native image picker instead of a Swing browser. */
final class NativeImageDialog {
    private NativeImageDialog() { }

    static Path choose(String title) throws IOException {
        if (GraphicsEnvironment.isHeadless()) throw new IOException("A graphical file picker is unavailable.");
        AtomicReference<Path> selected = new AtomicReference<>();
        Runnable show = () -> {
            FileDialog dialog = new FileDialog((Frame) null, title, FileDialog.LOAD);
            dialog.setFilenameFilter((directory, name) -> {
                String lower = name.toLowerCase(java.util.Locale.ROOT);
                return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                        || lower.endsWith(".gif") || lower.endsWith(".bmp");
            });
            try {
                dialog.setAlwaysOnTop(true);
                dialog.setLocationRelativeTo(null);
                dialog.toFront();
                dialog.requestFocus();
                dialog.setVisible(true);
                String file = dialog.getFile();
                if (file != null && dialog.getDirectory() != null) selected.set(Path.of(dialog.getDirectory(), file));
            } finally {
                dialog.dispose();
            }
        };
        try {
            if (EventQueue.isDispatchThread()) show.run();
            else EventQueue.invokeAndWait(show);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Image selection was interrupted.", exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            throw new IOException("Could not open the native image picker.", cause == null ? exception : cause);
        } catch (RuntimeException exception) {
            throw new IOException("Could not open the native image picker.", exception);
        }
        return selected.get();
    }
}
