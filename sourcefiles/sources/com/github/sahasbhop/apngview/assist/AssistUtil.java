package com.github.sahasbhop.apngview.assist;

import android.content.Context;
import android.net.Uri;
import android.support.annotation.NonNull;
import ar.com.hjg.pngj.PngReaderApng;
import com.github.sahasbhop.apngview.ApngImageLoader;
import com.github.sahasbhop.flog.FLog;
import java.io.File;
import java.security.MessageDigest;
import java.util.Arrays;

public class AssistUtil {
    private static final char[] HEX_ARRAY = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
    public static final long MAX_SIZE = 5000000;

    private AssistUtil() {
    }

    public static void checkCahceSize(File cacheDir, long maxSize) {
        long cacheSize = getDirSize(cacheDir);
        if (ApngImageLoader.enableVerboseLog) {
            FLog.v("checkCacheSize: %d", Long.valueOf(cacheSize));
        }
        if (maxSize < 1 && cacheSize >= MAX_SIZE) {
            cleanDir(cacheDir, cacheSize - MAX_SIZE);
        } else if (maxSize > 0 && cacheSize >= maxSize) {
            cleanDir(cacheDir, cacheSize - maxSize);
        }
    }

    private static void cleanDir(File dir, long bytes) {
        long bytesDeleted = 0;
        File[] files = listFilesSortingByDate(dir);
        int length = files.length;
        int i = 0;
        while (i < length) {
            File file = files[i];
            bytesDeleted += file.length();
            boolean isSuccess = file.delete();
            if (ApngImageLoader.enableVerboseLog) {
                Object[] objArr = new Object[2];
                objArr[0] = isSuccess ? "success" : "failed";
                objArr[1] = file.getPath();
                FLog.v("Delete(%s): %s", objArr);
            }
            if (bytesDeleted < bytes) {
                i++;
            } else {
                return;
            }
        }
    }

    private static long getDirSize(File dir) {
        long size = 0;
        for (File file : listFilesSortingByDate(dir)) {
            if (file.isFile()) {
                size += file.length();
            }
        }
        return size;
    }

    public static File[] listFilesSortingByDate(File directory) {
        File[] files = directory.listFiles();
        Pair[] pairs = new Pair[files.length];
        for (int i = 0; i < files.length; i++) {
            pairs[i] = new Pair(files[i]);
        }
        Arrays.sort(pairs);
        for (int i2 = 0; i2 < files.length; i2++) {
            files[i2] = pairs[i2].f;
        }
        return files;
    }

    public static boolean isApng(File file) {
        try {
            PngReaderApng reader = new PngReaderApng(file);
            reader.end();
            if (reader.getApngNumFrames() > 1) {
                return true;
            }
            return false;
        } catch (Exception e) {
            if (!ApngImageLoader.enableDebugLog) {
                return false;
            }
            FLog.w("Error: %s", e.toString());
            return false;
        }
    }

    public static File getWorkingDir(Context context) {
        File workingDir = null;
        File cacheDir = context.getExternalCacheDir();
        if (cacheDir == null) {
            cacheDir = context.getCacheDir();
        }
        if (cacheDir != null) {
            workingDir = new File(String.format("%s/apng/.nomedia/", new Object[]{cacheDir.getPath()}));
            if (!workingDir.exists()) {
                workingDir.mkdirs();
            }
        }
        return workingDir;
    }

    public static File getCopiedFile(Context context, String imageUri) {
        String filename;
        try {
            filename = String.format("%s.png", new Object[]{md5(imageUri)});
        } catch (Exception e) {
            filename = Uri.parse(imageUri).getLastPathSegment();
        }
        File workingDir = getWorkingDir(context);
        if (workingDir == null || !workingDir.exists()) {
            return null;
        }
        return new File(workingDir, filename);
    }

    private static String md5(String message) throws Exception {
        return bytesToHex(MessageDigest.getInstance("md5").digest(message.getBytes("utf-8")));
    }

    private static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[(bytes.length * 2)];
        for (int j = 0; j < bytes.length; j++) {
            int v = bytes[j] & 255;
            hexChars[j * 2] = HEX_ARRAY[v >>> 4];
            hexChars[(j * 2) + 1] = HEX_ARRAY[v & 15];
        }
        return new String(hexChars);
    }

    static class Pair implements Comparable<Pair> {
        public File f;
        public long t;

        public Pair(File file) {
            this.f = file;
            this.t = file.lastModified();
        }

        public int compareTo(@NonNull Pair o) {
            long u = o.t;
            if (this.t < u) {
                return -1;
            }
            return this.t == u ? 0 : 1;
        }
    }
}
