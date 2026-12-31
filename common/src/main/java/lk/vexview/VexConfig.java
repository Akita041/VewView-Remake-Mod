package lk.vexview;

import java.io.File;

/**
 * Client configuration and runtime paths.
 */
public final class VexConfig {
    public static String path;
    public static boolean debug;
    public static int maxTextureCache;

    private VexConfig() {
    }

    public static void init() {
        path = "vexview";
        File file = new File(path);
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    static {
        debug = false;
        maxTextureCache = 256;
    }
}
