package lk.vexview.core.protocol;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class CompressionUtil {
    private CompressionUtil() {
    }

    public static byte[] compress(String text) throws IOException {
        if (text == null || text.isEmpty()) {
            if (text != null) {
                return text.getBytes(StandardCharsets.UTF_8);
            }
            return new byte[0];
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOutput = new GZIPOutputStream(byteArrayOutputStream)) {
            gzipOutput.write(text.getBytes(StandardCharsets.UTF_8));
            gzipOutput.finish();
        }
        return byteArrayOutputStream.toByteArray();
    }

    public static String decompress(byte[] bytes) throws IOException {
        if (bytes == null || bytes.length == 0) {
            return "";
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        GZIPInputStream gzipInput = new GZIPInputStream(new ByteArrayInputStream(bytes));
        try {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = gzipInput.read(buffer)) >= 0) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
        } finally {
            gzipInput.close();
        }
        return byteArrayOutputStream.toString(StandardCharsets.UTF_8);
    }
}
