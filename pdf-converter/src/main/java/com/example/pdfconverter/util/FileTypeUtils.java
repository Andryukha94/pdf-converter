package com.example.pdfconverter.util;

import java.util.Locale;

public final class FileTypeUtils {
    private FileTypeUtils() {}

    public static String extension(String filename) {
        if (filename == null) return "";
        int i = filename.lastIndexOf('.');
        if (i < 0 || i == filename.length() - 1) return "";
        return filename.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    public static boolean isImageExt(String ext) {
        return "png".equals(ext) || "jpg".equals(ext) || "jpeg".equals(ext);
    }
}
