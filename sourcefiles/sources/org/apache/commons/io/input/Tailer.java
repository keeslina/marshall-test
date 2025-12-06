package org.apache.commons.io.input;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class Tailer implements Runnable {
    private static final int DEFAULT_BUFSIZE = 4096;
    private static final int DEFAULT_DELAY_MILLIS = 1000;
    private static final String RAF_MODE = "r";
    private final long delayMillis;
    private final boolean end;
    private final File file;
    private final byte[] inbuf;
    private final TailerListener listener;
    private final boolean reOpen;
    private volatile boolean run;

    public Tailer(File file2, TailerListener listener2) {
        this(file2, listener2, 1000);
    }

    public Tailer(File file2, TailerListener listener2, long delayMillis2) {
        this(file2, listener2, delayMillis2, false);
    }

    public Tailer(File file2, TailerListener listener2, long delayMillis2, boolean end2) {
        this(file2, listener2, delayMillis2, end2, 4096);
    }

    public Tailer(File file2, TailerListener listener2, long delayMillis2, boolean end2, boolean reOpen2) {
        this(file2, listener2, delayMillis2, end2, reOpen2, 4096);
    }

    public Tailer(File file2, TailerListener listener2, long delayMillis2, boolean end2, int bufSize) {
        this(file2, listener2, delayMillis2, end2, false, bufSize);
    }

    public Tailer(File file2, TailerListener listener2, long delayMillis2, boolean end2, boolean reOpen2, int bufSize) {
        this.run = true;
        this.file = file2;
        this.delayMillis = delayMillis2;
        this.end = end2;
        this.inbuf = new byte[bufSize];
        this.listener = listener2;
        listener2.init(this);
        this.reOpen = reOpen2;
    }

    public static Tailer create(File file2, TailerListener listener2, long delayMillis2, boolean end2, int bufSize) {
        Tailer tailer = new Tailer(file2, listener2, delayMillis2, end2, bufSize);
        Thread thread = new Thread(tailer);
        thread.setDaemon(true);
        thread.start();
        return tailer;
    }

    public static Tailer create(File file2, TailerListener listener2, long delayMillis2, boolean end2, boolean reOpen2, int bufSize) {
        Tailer tailer = new Tailer(file2, listener2, delayMillis2, end2, reOpen2, bufSize);
        Thread thread = new Thread(tailer);
        thread.setDaemon(true);
        thread.start();
        return tailer;
    }

    public static Tailer create(File file2, TailerListener listener2, long delayMillis2, boolean end2) {
        return create(file2, listener2, delayMillis2, end2, 4096);
    }

    public static Tailer create(File file2, TailerListener listener2, long delayMillis2, boolean end2, boolean reOpen2) {
        return create(file2, listener2, delayMillis2, end2, reOpen2, 4096);
    }

    public static Tailer create(File file2, TailerListener listener2, long delayMillis2) {
        return create(file2, listener2, delayMillis2, false);
    }

    public static Tailer create(File file2, TailerListener listener2) {
        return create(file2, listener2, 1000, false);
    }

    public File getFile() {
        return this.file;
    }

    public long getDelay() {
        return this.delayMillis;
    }

    /* JADX WARNING: Removed duplicated region for block: B:56:0x0092 A[Catch:{ Exception -> 0x00b5, all -> 0x00c0 }] */
    /* JADX WARNING: Removed duplicated region for block: B:78:0x00ce  */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void run() {
        /*
            r14 = this;
            r8 = 0
            r2 = 0
            r6 = 0
            r9 = r8
        L_0x0006:
            boolean r11 = r14.run     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            if (r11 == 0) goto L_0x003f
            if (r9 != 0) goto L_0x003f
            java.io.RandomAccessFile r8 = new java.io.RandomAccessFile     // Catch:{ FileNotFoundException -> 0x001e }
            java.io.File r11 = r14.file     // Catch:{ FileNotFoundException -> 0x001e }
            java.lang.String r12 = "r"
            r8.<init>(r11, r12)     // Catch:{ FileNotFoundException -> 0x001e }
        L_0x0015:
            if (r8 != 0) goto L_0x0029
            long r12 = r14.delayMillis     // Catch:{ InterruptedException -> 0x0026 }
            java.lang.Thread.sleep(r12)     // Catch:{ InterruptedException -> 0x0026 }
            r9 = r8
            goto L_0x0006
        L_0x001e:
            r0 = move-exception
            org.apache.commons.io.input.TailerListener r11 = r14.listener     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            r11.fileNotFound()     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            r8 = r9
            goto L_0x0015
        L_0x0026:
            r11 = move-exception
            r9 = r8
            goto L_0x0006
        L_0x0029:
            boolean r11 = r14.end     // Catch:{ Exception -> 0x00c8 }
            if (r11 == 0) goto L_0x003c
            java.io.File r11 = r14.file     // Catch:{ Exception -> 0x00c8 }
            long r6 = r11.length()     // Catch:{ Exception -> 0x00c8 }
        L_0x0033:
            long r2 = java.lang.System.currentTimeMillis()     // Catch:{ Exception -> 0x00c8 }
            r8.seek(r6)     // Catch:{ Exception -> 0x00c8 }
            r9 = r8
            goto L_0x0006
        L_0x003c:
            r6 = 0
            goto L_0x0033
        L_0x003f:
            boolean r11 = r14.run     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            if (r11 == 0) goto L_0x00b0
            java.io.File r11 = r14.file     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            boolean r1 = org.apache.commons.io.FileUtils.isFileNewer((java.io.File) r11, (long) r2)     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            java.io.File r11 = r14.file     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            long r4 = r11.length()     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            int r11 = (r4 > r6 ? 1 : (r4 == r6 ? 0 : -1))
            if (r11 >= 0) goto L_0x0072
            org.apache.commons.io.input.TailerListener r11 = r14.listener     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            r11.fileRotated()     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            r10 = r9
            java.io.RandomAccessFile r8 = new java.io.RandomAccessFile     // Catch:{ FileNotFoundException -> 0x0069 }
            java.io.File r11 = r14.file     // Catch:{ FileNotFoundException -> 0x0069 }
            java.lang.String r12 = "r"
            r8.<init>(r11, r12)     // Catch:{ FileNotFoundException -> 0x0069 }
            r6 = 0
            org.apache.commons.io.IOUtils.closeQuietly((java.io.Closeable) r10)     // Catch:{ FileNotFoundException -> 0x00cc }
            r9 = r8
            goto L_0x003f
        L_0x0069:
            r0 = move-exception
            r8 = r9
        L_0x006b:
            org.apache.commons.io.input.TailerListener r11 = r14.listener     // Catch:{ Exception -> 0x00c8 }
            r11.fileNotFound()     // Catch:{ Exception -> 0x00c8 }
            r9 = r8
            goto L_0x003f
        L_0x0072:
            int r11 = (r4 > r6 ? 1 : (r4 == r6 ? 0 : -1))
            if (r11 <= 0) goto L_0x00a0
            long r6 = r14.readLines(r9)     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            long r2 = java.lang.System.currentTimeMillis()     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
        L_0x007e:
            boolean r11 = r14.reOpen     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            if (r11 == 0) goto L_0x0085
            org.apache.commons.io.IOUtils.closeQuietly((java.io.Closeable) r9)     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
        L_0x0085:
            long r12 = r14.delayMillis     // Catch:{ InterruptedException -> 0x00ca }
            java.lang.Thread.sleep(r12)     // Catch:{ InterruptedException -> 0x00ca }
        L_0x008a:
            boolean r11 = r14.run     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            if (r11 == 0) goto L_0x00ce
            boolean r11 = r14.reOpen     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            if (r11 == 0) goto L_0x00ce
            java.io.RandomAccessFile r8 = new java.io.RandomAccessFile     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            java.io.File r11 = r14.file     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            java.lang.String r12 = "r"
            r8.<init>(r11, r12)     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            r8.seek(r6)     // Catch:{ Exception -> 0x00c8 }
        L_0x009e:
            r9 = r8
            goto L_0x003f
        L_0x00a0:
            if (r1 == 0) goto L_0x007e
            r6 = 0
            r9.seek(r6)     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            long r6 = r14.readLines(r9)     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            long r2 = java.lang.System.currentTimeMillis()     // Catch:{ Exception -> 0x00b5, all -> 0x00c0 }
            goto L_0x007e
        L_0x00b0:
            org.apache.commons.io.IOUtils.closeQuietly((java.io.Closeable) r9)
            r8 = r9
        L_0x00b4:
            return
        L_0x00b5:
            r0 = move-exception
            r8 = r9
        L_0x00b7:
            org.apache.commons.io.input.TailerListener r11 = r14.listener     // Catch:{ all -> 0x00c6 }
            r11.handle((java.lang.Exception) r0)     // Catch:{ all -> 0x00c6 }
            org.apache.commons.io.IOUtils.closeQuietly((java.io.Closeable) r8)
            goto L_0x00b4
        L_0x00c0:
            r11 = move-exception
            r8 = r9
        L_0x00c2:
            org.apache.commons.io.IOUtils.closeQuietly((java.io.Closeable) r8)
            throw r11
        L_0x00c6:
            r11 = move-exception
            goto L_0x00c2
        L_0x00c8:
            r0 = move-exception
            goto L_0x00b7
        L_0x00ca:
            r11 = move-exception
            goto L_0x008a
        L_0x00cc:
            r0 = move-exception
            goto L_0x006b
        L_0x00ce:
            r8 = r9
            goto L_0x009e
        */
        throw new UnsupportedOperationException("Method not decompiled: org.apache.commons.io.input.Tailer.run():void");
    }

    public void stop() {
        this.run = false;
    }

    private long readLines(RandomAccessFile reader) throws IOException {
        int num;
        StringBuilder sb = new StringBuilder();
        long pos = reader.getFilePointer();
        long rePos = pos;
        boolean seenCR = false;
        while (this.run && (num = reader.read(this.inbuf)) != -1) {
            for (int i = 0; i < num; i++) {
                byte ch = this.inbuf[i];
                switch (ch) {
                    case 10:
                        seenCR = false;
                        this.listener.handle(sb.toString());
                        sb.setLength(0);
                        rePos = ((long) i) + pos + 1;
                        break;
                    case 13:
                        if (seenCR) {
                            sb.append(13);
                        }
                        seenCR = true;
                        break;
                    default:
                        if (seenCR) {
                            seenCR = false;
                            this.listener.handle(sb.toString());
                            sb.setLength(0);
                            rePos = ((long) i) + pos + 1;
                        }
                        sb.append((char) ch);
                        break;
                }
            }
            pos = reader.getFilePointer();
        }
        reader.seek(rePos);
        return rePos;
    }
}
