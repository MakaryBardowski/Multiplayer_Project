package com.mccurry.game.file;

import java.io.InputStream;

public class FileLoader {

    public static InputStream loadResource(String path) {
        var normalizedPath = path.startsWith("/") ? path : "/" + path;
        return FileLoader.class.getResourceAsStream(normalizedPath);
    }
}
