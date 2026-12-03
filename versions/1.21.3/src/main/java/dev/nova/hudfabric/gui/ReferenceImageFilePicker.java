package dev.nova.hudfabric.gui;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

/** Imports a bounded, local building reference into HudFabric's private config folder. */
public final class ReferenceImageFilePicker {
    private ReferenceImageFilePicker() { }

    public static boolean chooseAndSave(String title) throws IOException {
        Path source = NativeImageDialog.choose(title);
        if (source == null) return false;
        if (!Files.isRegularFile(source) || Files.size(source) < 1 || Files.size(source) > 16L * 1024 * 1024)
            throw new IOException("The image must be a non-empty file smaller than 16 MB.");
        BufferedImage image;
        try (ImageInputStream input = ImageIO.createImageInputStream(source.toFile())) {
            if (input == null) throw new IOException("The selected file is not a supported image.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("The selected file is not a supported image.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 1024 || height > 1024)
                    throw new IOException("Use a supported image no larger than 1024 by 1024 pixels.");
                image = reader.read(0);
                if (image == null) throw new IOException("The selected image could not be decoded.");
            } finally { reader.dispose(); }
        }
        Path target = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("hudfabric/reference-image.png");
        Files.createDirectories(target.getParent());
        Path temporary = target.resolveSibling("reference-image.png.tmp");
        if (!ImageIO.write(image, "PNG", temporary.toFile())) throw new IOException("Could not encode the selected image as PNG.");
        try {
            Files.move(temporary, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
            Files.move(temporary, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        return true;
    }
}
