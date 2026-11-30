package resources;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

public class ImageLoader {

    public static BufferedImage loadImage(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }

        // Normalize leading slash for classpath lookup
        String resourcePath = path.startsWith("/") ? path : "/" + path;
        URL url = ImageLoader.class.getResource(resourcePath);

        if (url != null) {
            try {
                return ImageIO.read(url);
            } catch (IOException e) {
                System.out.println("Error reading classpath image: " + path);
            }
        }

        // Fallback to direct file path on disk
        File file = new File(path);
        if (file.exists()) {
            try {
                return ImageIO.read(file);
            } catch (IOException e) {
                System.out.println("Error reading file image: " + file.getAbsolutePath());
            }
        }

        System.out.println("Image not found in classpath or disk: " + path + " (working dir: " + new File(".").getAbsolutePath() + ")");
        return null;
    }
}