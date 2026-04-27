package com.windingflow.lambda.util;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Objects;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/11/28
 */
@Slf4j
public class IOUtil {

    public static final String FILE_SEPARATOR = System.getProperty("file.separator");

    public static String getResourcesPath() {
        String base = System.getProperty("user.dir");
        return base + "\\src\\main\\resources";
    }

    public static String getRealFilePath(String path) {
        return path.replace("/", FILE_SEPARATOR).replace("\\", FILE_SEPARATOR);
    }

    public static String getFilePathFromResources(String path) {
        return getRealFilePath(getResourcesPath() + FILE_SEPARATOR + path);
    }

    public static String getFilePath(String path) {
        return getRealFilePath(System.getProperty("user.dir") + FILE_SEPARATOR + path);
    }

    public static File byte2File(byte[] bytes, String fileName) {
        File toFile = null;
        if (bytes == null || bytes.length <= 0) {
            toFile = null;
        } else {
            InputStream ins = null;
            toFile = new File(System.getProperty("java.io.tmpdir") + System.getProperty("file.separator") + Objects.requireNonNull(fileName));
            bytesToFile(bytes, toFile);
        }
        return toFile;
    }

    private static void bytesToFile(byte[] bytes, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            os.write(bytes);
            os.close();
        } catch (Exception e) {
            log.error("Transfer InputStream to File failed", e);
        }
    }

}
