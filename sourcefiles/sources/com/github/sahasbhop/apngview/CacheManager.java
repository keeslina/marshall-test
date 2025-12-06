package com.github.sahasbhop.apngview;

import android.support.annotation.NonNull;
import com.github.sahasbhop.flog.FLog;
import java.io.File;
import java.util.Arrays;

public class CacheManager {
    public static final long MAX_SIZE = 500000;
    private static boolean VERBOSE = true;

    private CacheManager() {
    }

    public static void checkCahceSize(File cacheDir, long maxSize) {
        long cacheSize = getDirSize(cacheDir);
        if (VERBOSE) {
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
            if (VERBOSE) {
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
