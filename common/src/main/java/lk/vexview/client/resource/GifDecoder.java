package lk.vexview.client.resource;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.w3c.dom.Node;

/** Decode subframes with the JDK GIF reader and composite onto the logical screen. */
public final class GifDecoder {
    private record Frame(BufferedImage image, int delayMs) {}
    private final List<Frame> frames = new ArrayList<>();

    public int frameCount() { return frames.size(); }

    public int delay(int index) {
        return index >= 0 && index < frames.size() ? frames.get(index).delayMs() : -1;
    }

    public BufferedImage frame(int index) {
        return index >= 0 && index < frames.size() ? frames.get(index).image() : null;
    }

    private static Node child(Node parent, String name) {
        if (parent == null) return null;
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (name.equals(node.getNodeName())) return node;
        }
        return null;
    }

    private static String attr(Node node, String name, String fallback) {
        Node value = node == null ? null : node.getAttributes().getNamedItem(name);
        return value == null ? fallback : value.getNodeValue();
    }

    private static int number(Node node, String name) {
        return Integer.parseInt(attr(node, name, "0"));
    }

    private static Color background(Node stream) {
        Node table = child(stream, "GlobalColorTable");
        int index = number(table, "backgroundColorIndex");
        for (Node node = table == null ? null : table.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (number(node, "index") == index) return new Color(number(node, "red"), number(node, "green"), number(node, "blue"));
        }
        return new Color(0, true);
    }

    public int read(InputStream input) {
        frames.clear();
        var reader = ImageIO.getImageReadersByFormatName("gif").next();
        try (input; var stream = new MemoryCacheImageInputStream(input)) {
            reader.setInput(stream);
            Node metadata = reader.getStreamMetadata().getAsTree("javax_imageio_gif_stream_1.0");
            Node screen = child(metadata, "LogicalScreenDescriptor");
            int width = number(screen, "logicalScreenWidth"), height = number(screen, "logicalScreenHeight");
            TextureManager.checkSize(width, height);
            int count = reader.getNumImages(true);
            TextureManager.checkGifFrames(count);
            if ((long) width * height * count > 32L * 1024 * 1024) return 1;
            BufferedImage previous = null;
            Color bg = background(metadata);
            for (int i = 0; i < count; i++) {
                Node data = reader.getImageMetadata(i).getAsTree("javax_imageio_gif_image_1.0");
                Node descriptor = child(data, "ImageDescriptor");
                Node control = child(data, "GraphicControlExtension");
                int x = number(descriptor, "imageLeftPosition"), y = number(descriptor, "imageTopPosition");
                int w = reader.getWidth(i), h = reader.getHeight(i);
                TextureManager.checkSize(w, h);
                if (x + w > width || y + h > height) throw new IOException("GIF frame outside logical screen");
                BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                var graphics = image.createGraphics();
                try {
                    if (previous != null) graphics.drawImage(previous, 0, 0, null);
                    graphics.drawImage(reader.read(i), x, y, null);
                } finally {
                    graphics.dispose();
                }
                frames.add(new Frame(image, number(control, "delayTime") * 10));
                switch (attr(control, "disposalMethod", "none")) {
                    case "restoreToPrevious" -> { /* retain the canvas from before this frame */ }
                    case "restoreToBackgroundColor" -> {
                        previous = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                        var clear = previous.createGraphics();
                        try {
                            clear.drawImage(image, 0, 0, null);
                            clear.setComposite(AlphaComposite.Src);
                            clear.setColor(Boolean.parseBoolean(attr(control, "transparentColorFlag", "FALSE"))
                                    ? new Color(0, true) : bg);
                            clear.fillRect(x, y, w, h);
                        } finally {
                            clear.dispose();
                        }
                    }
                    default -> previous = image;
                }
            }
            return 0;
        } catch (IOException | RuntimeException invalid) {
            frames.clear();
            return 1;
        } finally {
            reader.dispose();
        }
    }
}
