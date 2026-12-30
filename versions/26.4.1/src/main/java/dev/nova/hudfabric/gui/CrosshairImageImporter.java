package dev.nova.hudfabric.gui;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;

/** Converts a local image into a bounded 17x17 ARGB crosshair without retaining its path. */
final class CrosshairImageImporter {
    private CrosshairImageImporter() { }

    static int[] choosePixels(String title) throws Exception {
        Path selected = NativeImageDialog.choose(title);
        if (selected == null) return null;
        File file = selected.toFile();
        if (!file.isFile() || file.length() <= 0 || file.length() > 8L * 1024 * 1024) {
            throw new IOException("The selected image is empty or larger than 8 MB.");
        }
        try (ImageInputStream input = ImageIO.createImageInputStream(file)) {
            if (input == null) throw new IOException("The selected file is not a supported image.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("The selected file is not a supported image.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 512 || height > 512) {
                    throw new IOException("Images must be between 1×1 and 512×512 pixels.");
                }
                BufferedImage image = reader.read(0);
                if (image == null) throw new IOException("The selected image could not be decoded.");
                int[] result = new int[17 * 17];
                double scale = Math.min(17.0 / width, 17.0 / height);
                int drawW = Math.max(1, (int) Math.round(width * scale));
                int drawH = Math.max(1, (int) Math.round(height * scale));
                int offsetX = (17 - drawW) / 2, offsetY = (17 - drawH) / 2;
                for (int y = 0; y < drawH; y++) for (int x = 0; x < drawW; x++) {
                    int sx = Math.min(width - 1, (int) ((x + 0.5) * width / drawW));
                    int sy = Math.min(height - 1, (int) ((y + 0.5) * height / drawH));
                    int argb = image.getRGB(sx, sy);
                    result[(offsetY + y) * 17 + offsetX + x] = (argb >>> 24) < 24 ? 0 : argb;
                }
                return result;
            } finally {
                reader.dispose();
            }
        }
    }
}
