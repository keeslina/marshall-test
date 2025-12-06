package com.github.sahasbhop.apngview;

import android.content.Context;
import android.net.Uri;
import com.github.sahasbhop.flog.FLog;
import com.nostra13.universalimageloader.core.assist.ContentLengthInputStream;
import com.nostra13.universalimageloader.core.download.BaseImageDownloader;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.apache.commons.io.FileUtils;

public class ApngImageDownloader extends BaseImageDownloader {
    private static final int BUFFER_SIZE = 32768;
    private Context mContext;
    private ExecutorService mExecutor = Executors.newSingleThreadExecutor();

    public ApngImageDownloader(Context context) {
        super(context);
        this.mContext = context;
    }

    /* access modifiers changed from: protected */
    public InputStream getStreamFromFile(final String imageUri, Object extra) throws IOException {
        final InputStream imageStream = super.getStreamFromFile(imageUri, extra);
        try {
            return this.mExecutor.submit(new Callable<InputStream>() {
                public InputStream call() throws Exception {
                    return ApngImageDownloader.this.processImage(imageUri, imageStream);
                }
            }).get();
        } catch (Exception e) {
            FLog.w("Error: %s", e.toString());
            return null;
        }
    }

    /* access modifiers changed from: protected */
    public InputStream getStreamFromAssets(final String imageUri, Object extra) throws IOException {
        final InputStream imageStream = super.getStreamFromAssets(imageUri, extra);
        try {
            return this.mExecutor.submit(new Callable<InputStream>() {
                public InputStream call() throws Exception {
                    return ApngImageDownloader.this.processImage(imageUri, imageStream);
                }
            }).get();
        } catch (Exception e) {
            FLog.w("Error: %s", e.toString());
            return null;
        }
    }

    /* access modifiers changed from: protected */
    public InputStream getStreamFromNetwork(final String imageUri, Object extra) throws IOException {
        final InputStream imageStream = super.getStreamFromNetwork(imageUri, extra);
        try {
            return this.mExecutor.submit(new Callable<InputStream>() {
                public InputStream call() throws Exception {
                    return ApngImageDownloader.this.processImage(imageUri, imageStream);
                }
            }).get();
        } catch (Exception e) {
            FLog.w("Error: %s", e.toString());
            return null;
        }
    }

    /* access modifiers changed from: private */
    public InputStream processImage(String imageUri, InputStream imageStream) {
        if (imageUri == null || imageStream == null) {
            return imageStream;
        }
        boolean isPng = false;
        try {
            String path = Uri.parse(imageUri).getPath();
            if (path == null || !path.endsWith(".png")) {
                isPng = false;
            } else {
                isPng = true;
            }
        } catch (Exception e) {
        }
        if (isPng) {
            CacheManager.checkCahceSize(ApngHelper.getWorkingDir(this.mContext), 0);
            File targetFile = ApngHelper.getCopiedFile(this.mContext, imageUri);
            if (targetFile == null) {
                FLog.w("Can't copy a file!!! %s", imageUri);
            } else if (!targetFile.exists()) {
                FLog.d("Copy\nfrom: %s\nto: %s", imageUri, targetFile.getPath());
                try {
                    FileUtils.copyURLToFile(new URL(imageUri), targetFile);
                } catch (MalformedURLException e2) {
                    FileUtils.copyInputStreamToFile(imageStream, targetFile);
                }
                try {
                    FLog.d("Copy finished", new Object[0]);
                    FileInputStream input = new FileInputStream(targetFile);
                    imageStream = new ContentLengthInputStream(new BufferedInputStream(input, 32768), input.available());
                } catch (Exception e3) {
                    FLog.w("Error: %s", e3.toString());
                }
            }
        }
        return imageStream;
    }
}
