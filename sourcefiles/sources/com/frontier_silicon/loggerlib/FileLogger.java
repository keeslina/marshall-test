package com.frontier_silicon.loggerlib;

import android.util.Log;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.SequenceInputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.apache.commons.io.IOUtils;

public class FileLogger {
    private final String mFileExtension;
    private final String mFullFilePath;
    private boolean mIsFirstLine = true;
    private final boolean mIsHTMLOutput;
    /* access modifiers changed from: private */
    public long mMaxFileSize;
    private Queue<String> mQueue;
    private Thread mThread;
    SimpleDateFormat mTimeFormat;

    public FileLogger(String filePath, String extension, boolean outputHTML, long maxSize) {
        this.mFullFilePath = filePath;
        this.mFileExtension = extension;
        this.mIsHTMLOutput = outputHTML;
        this.mTimeFormat = new SimpleDateFormat("H:mm:ss.SSS");
        this.mQueue = new ConcurrentLinkedQueue();
        this.mMaxFileSize = maxSize;
        this.mThread = new Thread(new LogConsumer(this.mQueue), "FileLogConsummer");
        this.mThread.start();
    }

    public void logToFile(String logTag, String logMsg, LogLevel logLevel) {
        String logMessage = getFormattedMessage(logTag, logMsg, logLevel);
        if (this.mThread.isInterrupted()) {
            Log.e("NetRemote", "FileLogging thread is down!!");
        } else {
            this.mQueue.add(logMessage);
        }
    }

    public String getLogFileFullPath(boolean historic) {
        if (historic) {
            return this.mFullFilePath + "-old" + this.mFileExtension;
        }
        return this.mFullFilePath + this.mFileExtension;
    }

    public String getCombinedLogFileFullPath() {
        return this.mFullFilePath + "-concat" + this.mFileExtension;
    }

    private String getFormattedMessage(String logTag, String logMsg, LogLevel logLevel) {
        String fontColor;
        String finalLogLine = "";
        if (this.mIsHTMLOutput) {
            switch (logLevel) {
                case Warning:
                    fontColor = "#ffff00";
                    break;
                case Error:
                    fontColor = "#ff0000";
                    break;
                default:
                    fontColor = "#000000";
                    break;
            }
            if (this.mIsFirstLine) {
                this.mIsFirstLine = false;
                finalLogLine = "<body bgcolor=\"#c0c0c0\">";
            }
            return finalLogLine + "<font color=\"" + fontColor + "\">" + logMsg + "</font><hr>\n";
        }
        return this.mTimeFormat.format(new Date(System.currentTimeMillis())) + " " + logTag + " " + logLevel + " : " + sanitizeText(logMsg);
    }

    private String sanitizeText(String msg) {
        if (!msg.endsWith(IOUtils.LINE_SEPARATOR_UNIX)) {
            return msg + IOUtils.LINE_SEPARATOR_UNIX;
        }
        return msg;
    }

    public static void mergeFiles(File file1, File file2, File outputFile) {
        try {
            FileInputStream fistream1 = new FileInputStream(file1);
            FileInputStream fistream2 = new FileInputStream(file2);
            SequenceInputStream sistream = new SequenceInputStream(fistream1, fistream2);
            FileOutputStream fostream = new FileOutputStream(outputFile);
            byte[] temp = new byte[4096];
            while (true) {
                int count = sistream.read(temp);
                if (count != -1) {
                    fostream.write(temp, 0, count);
                } else {
                    fostream.close();
                    sistream.close();
                    fistream1.close();
                    fistream2.close();
                    return;
                }
            }
        } catch (FileNotFoundException e) {
            ThrowableExtension.printStackTrace(e);
        } catch (IOException e2) {
            ThrowableExtension.printStackTrace(e2);
        }
    }

    class LogConsumer implements Runnable {
        private static final long CONSUME_LOG_INTERVAL_MS = 1000;
        private final Queue<String> mQueue;

        LogConsumer(Queue<String> queue) {
            this.mQueue = queue;
        }

        /* JADX WARNING: Removed duplicated region for block: B:23:0x0053 A[SYNTHETIC, Splitter:B:23:0x0053] */
        /* Code decompiled incorrectly, please refer to instructions dump. */
        public void run() {
            /*
                r10 = this;
            L_0x0000:
                r8 = 1000(0x3e8, double:4.94E-321)
                java.lang.Thread.sleep(r8)     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                r2 = 0
                r3 = r2
            L_0x0007:
                java.util.Queue<java.lang.String> r5 = r10.mQueue     // Catch:{ all -> 0x004f }
                java.lang.Object r4 = r5.poll()     // Catch:{ all -> 0x004f }
                java.lang.String r4 = (java.lang.String) r4     // Catch:{ all -> 0x004f }
                if (r4 == 0) goto L_0x0025
                if (r3 != 0) goto L_0x005e
                java.io.FileWriter r2 = new java.io.FileWriter     // Catch:{ all -> 0x004f }
                com.frontier_silicon.loggerlib.FileLogger r5 = com.frontier_silicon.loggerlib.FileLogger.this     // Catch:{ all -> 0x004f }
                r8 = 0
                java.lang.String r5 = r5.getLogFileFullPath(r8)     // Catch:{ all -> 0x004f }
                r8 = 1
                r2.<init>(r5, r8)     // Catch:{ all -> 0x004f }
            L_0x0020:
                r2.append(r4)     // Catch:{ all -> 0x005c }
                r3 = r2
                goto L_0x0007
            L_0x0025:
                if (r3 == 0) goto L_0x002a
                r3.close()     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
            L_0x002a:
                java.io.File r1 = new java.io.File     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                com.frontier_silicon.loggerlib.FileLogger r5 = com.frontier_silicon.loggerlib.FileLogger.this     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                r8 = 0
                java.lang.String r5 = r5.getLogFileFullPath(r8)     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                r1.<init>(r5)     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                long r6 = r1.length()     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                com.frontier_silicon.loggerlib.FileLogger r5 = com.frontier_silicon.loggerlib.FileLogger.this     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                long r8 = r5.mMaxFileSize     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                int r5 = (r6 > r8 ? 1 : (r6 == r8 ? 0 : -1))
                if (r5 <= 0) goto L_0x0000
                com.frontier_silicon.loggerlib.FileLogger r5 = com.frontier_silicon.loggerlib.FileLogger.this     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                r5.rotateLogs()     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
                goto L_0x0000
            L_0x004a:
                r0 = move-exception
                com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r0)
            L_0x004e:
                return
            L_0x004f:
                r5 = move-exception
                r2 = r3
            L_0x0051:
                if (r2 == 0) goto L_0x0056
                r2.close()     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
            L_0x0056:
                throw r5     // Catch:{ IOException -> 0x004a, InterruptedException -> 0x0057 }
            L_0x0057:
                r0 = move-exception
                com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r0)
                goto L_0x004e
            L_0x005c:
                r5 = move-exception
                goto L_0x0051
            L_0x005e:
                r2 = r3
                goto L_0x0020
            */
            throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.loggerlib.FileLogger.LogConsumer.run():void");
        }
    }

    /* access modifiers changed from: package-private */
    public void rotateLogs() {
        File oldFile = new File(getLogFileFullPath(true));
        boolean delete = oldFile.delete();
        new File(getLogFileFullPath(false)).renameTo(oldFile);
    }
}
