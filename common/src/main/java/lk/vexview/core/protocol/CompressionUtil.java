package lk.vexview.core.protocol;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class CompressionUtil {
    private CompressionUtil() {
    }

    public static byte[] compress(String value) throws IOException {
        if (value == null || value.isEmpty()) {
            return value != null ? value.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(value.getBytes(StandardCharsets.UTF_8));
            gzip.finish();
        }
        return out.toByteArray();
    }

    public static String decompress(byte[] data) throws IOException {
        if (data == null || data.length == 0) {
            return "";
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(data));
        try {
            byte[] buf = new byte[1024];
            int bytesRead;
            while ((bytesRead = gzip.read(buf)) >= 0) {
                out.write(buf, 0, bytesRead);
            }
        } finally {
            gzip.close();
        }
        return out.toString(StandardCharsets.UTF_8);
    }
}
