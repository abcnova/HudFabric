package dev.nova.hudfabric.gui;

import java.io.IOException;
import java.nio.file.Path;

/** Opens the operating system's image picker. */
final class NativeImageDialog {
    private NativeImageDialog() { }

    static Path choose(String title) throws IOException {
        return NativeFileDialog.chooseNow(title, false, "", null, "PNG, JPG, GIF, BMP", NativeFileDialog.IMAGES);
    }
}
