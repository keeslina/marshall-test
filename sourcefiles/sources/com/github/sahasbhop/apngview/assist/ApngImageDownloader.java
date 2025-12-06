package com.github.sahasbhop.apngview.assist;

import android.content.Context;
import com.github.sahasbhop.apngview.ApngImageLoader;
import com.github.sahasbhop.flog.FLog;
import com.nostra13.universalimageloader.core.download.BaseImageDownloader;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
            if (!ApngImageLoader.enableDebugLog) {
                return null;
            }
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
            if (!ApngImageLoader.enableDebugLog) {
                return null;
            }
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
            if (!ApngImageLoader.enableDebugLog) {
                return null;
            }
            FLog.w("Error: %s", e.toString());
            return null;
        }
    }

    /* access modifiers changed from: private */
    /* JADX WARNING: Code restructure failed: missing block: B:33:0x008b, code lost:
        org.apache.commons.io.FileUtils.copyInputStreamToFile(r15, r6);
     */
    /* JADX WARNING: Failed to process nested try/catch */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public java.io.InputStream processImage(java.lang.String r14, java.io.InputStream r15) {
        /*
            r13 = this;
            r8 = 1
            r9 = 0
            if (r14 == 0) goto L_0x0006
            if (r15 != 0) goto L_0x0008
        L_0x0006:
            r2 = r15
        L_0x0007:
            return r2
        L_0x0008:
            r4 = 0
            android.net.Uri r7 = android.net.Uri.parse(r14)     // Catch:{ Exception -> 0x00a2 }
            java.lang.String r5 = r7.getPath()     // Catch:{ Exception -> 0x00a2 }
            if (r5 == 0) goto L_0x0020
            java.lang.String r10 = ".png"
            boolean r10 = r5.endsWith(r10)     // Catch:{ Exception -> 0x00a2 }
            if (r10 == 0) goto L_0x0020
            r4 = r8
        L_0x001c:
            if (r4 != 0) goto L_0x0022
            r2 = r15
            goto L_0x0007
        L_0x0020:
            r4 = r9
            goto L_0x001c
        L_0x0022:
            android.content.Context r10 = r13.mContext
            java.io.File r0 = com.github.sahasbhop.apngview.assist.AssistUtil.getWorkingDir(r10)
            r10 = 0
            com.github.sahasbhop.apngview.assist.AssistUtil.checkCahceSize(r0, r10)
            android.content.Context r10 = r13.mContext
            java.io.File r6 = com.github.sahasbhop.apngview.assist.AssistUtil.getCopiedFile(r10, r14)
            if (r6 != 0) goto L_0x0044
            boolean r10 = com.github.sahasbhop.apngview.ApngImageLoader.enableDebugLog
            if (r10 == 0) goto L_0x0042
            java.lang.String r10 = "Can't copy a file!!! %s"
            java.lang.Object[] r8 = new java.lang.Object[r8]
            r8[r9] = r14
            com.github.sahasbhop.flog.FLog.w((java.lang.String) r10, (java.lang.Object[]) r8)
        L_0x0042:
            r2 = r15
            goto L_0x0007
        L_0x0044:
            boolean r10 = r6.exists()
            if (r10 != 0) goto L_0x0042
            boolean r10 = com.github.sahasbhop.apngview.ApngImageLoader.enableVerboseLog
            if (r10 == 0) goto L_0x005e
            java.lang.String r10 = "Copy\nfrom: %s\nto: %s"
            r11 = 2
            java.lang.Object[] r11 = new java.lang.Object[r11]
            r11[r9] = r14
            java.lang.String r12 = r6.getPath()
            r11[r8] = r12
            com.github.sahasbhop.flog.FLog.v((java.lang.String) r10, (java.lang.Object[]) r11)
        L_0x005e:
            java.net.URL r7 = new java.net.URL     // Catch:{ MalformedURLException -> 0x008a }
            r7.<init>(r14)     // Catch:{ MalformedURLException -> 0x008a }
            org.apache.commons.io.FileUtils.copyURLToFile(r7, r6)     // Catch:{ MalformedURLException -> 0x008a }
        L_0x0066:
            boolean r10 = com.github.sahasbhop.apngview.ApngImageLoader.enableVerboseLog     // Catch:{ Exception -> 0x008f }
            if (r10 == 0) goto L_0x0072
            java.lang.String r10 = "Copy finished"
            r11 = 0
            java.lang.Object[] r11 = new java.lang.Object[r11]     // Catch:{ Exception -> 0x008f }
            com.github.sahasbhop.flog.FLog.v((java.lang.String) r10, (java.lang.Object[]) r11)     // Catch:{ Exception -> 0x008f }
        L_0x0072:
            java.io.FileInputStream r3 = new java.io.FileInputStream     // Catch:{ Exception -> 0x008f }
            r3.<init>(r6)     // Catch:{ Exception -> 0x008f }
            com.nostra13.universalimageloader.core.assist.ContentLengthInputStream r2 = new com.nostra13.universalimageloader.core.assist.ContentLengthInputStream     // Catch:{ Exception -> 0x008f }
            java.io.BufferedInputStream r10 = new java.io.BufferedInputStream     // Catch:{ Exception -> 0x008f }
            r11 = 32768(0x8000, float:4.5918E-41)
            r10.<init>(r3, r11)     // Catch:{ Exception -> 0x008f }
            int r11 = r3.available()     // Catch:{ Exception -> 0x008f }
            r2.<init>(r10, r11)     // Catch:{ Exception -> 0x008f }
            r15 = r2
            goto L_0x0042
        L_0x008a:
            r1 = move-exception
            org.apache.commons.io.FileUtils.copyInputStreamToFile(r15, r6)     // Catch:{ Exception -> 0x008f }
            goto L_0x0066
        L_0x008f:
            r1 = move-exception
            boolean r10 = com.github.sahasbhop.apngview.ApngImageLoader.enableDebugLog
            if (r10 == 0) goto L_0x0042
            java.lang.String r10 = "Error: %s"
            java.lang.Object[] r8 = new java.lang.Object[r8]
            java.lang.String r11 = r1.toString()
            r8[r9] = r11
            com.github.sahasbhop.flog.FLog.w((java.lang.String) r10, (java.lang.Object[]) r8)
            goto L_0x0042
        L_0x00a2:
            r10 = move-exception
            goto L_0x001c
        */
        throw new UnsupportedOperationException("Method not decompiled: com.github.sahasbhop.apngview.assist.ApngImageDownloader.processImage(java.lang.String, java.io.InputStream):java.io.InputStream");
    }
}
