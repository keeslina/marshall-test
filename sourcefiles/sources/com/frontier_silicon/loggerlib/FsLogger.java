package com.frontier_silicon.loggerlib;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import java.io.File;

public class FsLogger {
    private static boolean ENABLE_LOGS = true;
    private static final String LOG_FILE_HTML_SUFFIX = ".html";
    private static final String LOG_FILE_PREFIX = "netremotelib";
    private static final String LOG_FILE_TXT_SUFFIX = ".txt";
    private static final String LOG_TAG = "Multiroom";
    private static final int MAX_LOG_SIZE_IN_KILOBYTES = 2048;
    private static FileLogger mCachedFileLogger = null;
    private static FileLogger mFileLogger = null;
    private static String mRadioFriendlyName = "NONAME";
    private static String mRadioId = "UNKNOWN";
    private static String mRadioSoftwareVer = "UNKNOWN";

    public static void initNewLogFile(Context context) {
        initNewLogFile(context, (String) null, false);
    }

    public static void initNewLogFile(Context context, String fileName, boolean outputHTML) {
        if (mFileLogger == null) {
            String fileSuffix = LOG_FILE_TXT_SUFFIX;
            if (outputHTML) {
                fileSuffix = LOG_FILE_HTML_SUFFIX;
            }
            File externalDir = null;
            try {
                externalDir = context.getExternalFilesDir((String) null);
            } catch (Exception e) {
                log(e.toString(), LogLevel.Error);
            }
            if (externalDir != null) {
                String filePrefix = LOG_FILE_PREFIX;
                if (!TextUtils.isEmpty(fileName)) {
                    filePrefix = fileName;
                }
                mFileLogger = new FileLogger(externalDir + "/" + filePrefix, fileSuffix, outputHTML, 2097152);
                mCachedFileLogger = mFileLogger;
            }
        }
    }

    public static FileLogger getFileLogger() {
        return mFileLogger;
    }

    public static void startLogging() {
        mFileLogger = mCachedFileLogger;
    }

    public static void stopLogging() {
        mFileLogger = null;
    }

    public static String getFileStoragePath(Context context) {
        File filesDir = null;
        try {
            filesDir = context.getExternalFilesDir((String) null);
        } catch (Exception e) {
            log(e.toString(), LogLevel.Error);
        }
        if (filesDir != null) {
            return filesDir.getAbsolutePath();
        }
        return null;
    }

    public static void logToLogcat(String logMsg, LogLevel logLevel) {
        if (ENABLE_LOGS) {
            switch (logLevel) {
                case Warning:
                    Log.w(LOG_TAG, logMsg);
                    return;
                case Error:
                    Log.e(LOG_TAG, logMsg);
                    return;
                default:
                    Log.i(LOG_TAG, logMsg);
                    return;
            }
        }
    }

    public static void logToLogcat(String logMsg) {
        logToLogcat(logMsg, LogLevel.Info);
    }

    public static void logToFile(String logMsg, LogLevel logLevel) {
        if (ENABLE_LOGS && mFileLogger != null) {
            mFileLogger.logToFile(LOG_TAG, logMsg, logLevel);
        }
    }

    public static void logToFile(String logMsg) {
        logToFile(logMsg, LogLevel.Info);
    }

    public static void log(String logMsg, LogLevel logLevel) {
        logToLogcat(logMsg, logLevel);
        logToFile(logMsg, logLevel);
    }

    public static void log(String logMsg) {
        logToLogcat(logMsg, LogLevel.Info);
        logToFile(logMsg, LogLevel.Info);
    }

    public static void cleanupLogFiles(Context context) {
        String folderPath = getFileStoragePath(context);
        if (!TextUtils.isEmpty(folderPath)) {
            for (File logFile : new File(folderPath).listFiles()) {
                logToLogcat("Delete file " + logFile.getAbsolutePath() + " " + logFile.delete());
            }
        }
    }

    /* JADX WARNING: Removed duplicated region for block: B:20:0x0051 A[SYNTHETIC, Splitter:B:20:0x0051] */
    /* JADX WARNING: Removed duplicated region for block: B:26:0x0066 A[SYNTHETIC, Splitter:B:26:0x0066] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private static java.lang.String getLogDetailsFromLogFile(java.lang.String r10) {
        /*
            java.lang.String r3 = ""
            r4 = 0
            java.io.FileReader r5 = new java.io.FileReader     // Catch:{ Exception -> 0x0042 }
            r5.<init>(r10)     // Catch:{ Exception -> 0x0042 }
            r0 = 32768(0x8000, float:4.5918E-41)
            char[] r1 = new char[r0]     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            r6 = 0
        L_0x000e:
            int r6 = r5.read(r1)     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            if (r6 < 0) goto L_0x002c
            java.lang.StringBuilder r7 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            r7.<init>()     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            java.lang.StringBuilder r7 = r7.append(r3)     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            java.lang.String r8 = new java.lang.String     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            r9 = 0
            r8.<init>(r1, r9, r6)     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            java.lang.StringBuilder r7 = r7.append(r8)     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            java.lang.String r3 = r7.toString()     // Catch:{ Exception -> 0x007b, all -> 0x0078 }
            goto L_0x000e
        L_0x002c:
            if (r5 == 0) goto L_0x007e
            r5.close()     // Catch:{ IOException -> 0x0033 }
            r4 = r5
        L_0x0032:
            return r3
        L_0x0033:
            r2 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)
            java.lang.String r7 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r8 = com.frontier_silicon.loggerlib.LogLevel.Error
            logToLogcat(r7, r8)
            r4 = r5
            goto L_0x0032
        L_0x0042:
            r2 = move-exception
        L_0x0043:
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)     // Catch:{ all -> 0x0063 }
            java.lang.String r7 = r2.toString()     // Catch:{ all -> 0x0063 }
            com.frontier_silicon.loggerlib.LogLevel r8 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x0063 }
            logToLogcat(r7, r8)     // Catch:{ all -> 0x0063 }
            if (r4 == 0) goto L_0x0032
            r4.close()     // Catch:{ IOException -> 0x0055 }
            goto L_0x0032
        L_0x0055:
            r2 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)
            java.lang.String r7 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r8 = com.frontier_silicon.loggerlib.LogLevel.Error
            logToLogcat(r7, r8)
            goto L_0x0032
        L_0x0063:
            r7 = move-exception
        L_0x0064:
            if (r4 == 0) goto L_0x0069
            r4.close()     // Catch:{ IOException -> 0x006a }
        L_0x0069:
            throw r7
        L_0x006a:
            r2 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)
            java.lang.String r8 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r9 = com.frontier_silicon.loggerlib.LogLevel.Error
            logToLogcat(r8, r9)
            goto L_0x0069
        L_0x0078:
            r7 = move-exception
            r4 = r5
            goto L_0x0064
        L_0x007b:
            r2 = move-exception
            r4 = r5
            goto L_0x0043
        L_0x007e:
            r4 = r5
            goto L_0x0032
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.loggerlib.FsLogger.getLogDetailsFromLogFile(java.lang.String):java.lang.String");
    }

    /* JADX WARNING: Removed duplicated region for block: B:24:0x0118 A[SYNTHETIC, Splitter:B:24:0x0118] */
    /* JADX WARNING: Removed duplicated region for block: B:40:0x0155 A[SYNTHETIC, Splitter:B:40:0x0155] */
    /* JADX WARNING: Removed duplicated region for block: B:57:? A[RETURN, SYNTHETIC] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public static void createHTMLReport(java.util.HashMap<java.lang.String, java.lang.Boolean> r16, java.lang.String r17) {
        /*
            com.frontier_silicon.loggerlib.FileLogger r13 = mFileLogger
            r14 = 0
            java.lang.String r6 = r13.getLogFileFullPath(r14)
            java.lang.String r3 = getLogDetailsFromLogFile(r6)
            r4 = 0
            java.io.FileWriter r5 = new java.io.FileWriter     // Catch:{ Exception -> 0x016a }
            r5.<init>(r6)     // Catch:{ Exception -> 0x016a }
            java.lang.String r13 = "<h1> Summary </h1><hr>\n"
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r8 = 0
            r7 = 0
            java.util.Set r11 = r16.keySet()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.util.Iterator r14 = r11.iterator()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
        L_0x0020:
            boolean r13 = r14.hasNext()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            if (r13 == 0) goto L_0x0040
            java.lang.Object r10 = r14.next()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r10 = (java.lang.String) r10     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r0 = r16
            java.lang.Object r13 = r0.get(r10)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.Boolean r13 = (java.lang.Boolean) r13     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            boolean r12 = r13.booleanValue()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            if (r12 == 0) goto L_0x003d
            int r8 = r8 + 1
            goto L_0x0020
        L_0x003d:
            int r7 = r7 + 1
            goto L_0x0020
        L_0x0040:
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r13.<init>()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r14 = "<h2 style=\"background-color:green;\">PASSED: "
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = r13.append(r8)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r14 = " </h2>\n"
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = r13.toString()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r13.<init>()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r14 = "<h2 style=\"background-color:red;\">FAILED: "
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = r13.append(r7)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r14 = " </h2><p><hr>\n"
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = r13.toString()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r13.<init>()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r0 = r17
            java.lang.StringBuilder r13 = r13.append(r0)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r14 = "<p><hr>"
            java.lang.StringBuilder r13 = r13.append(r14)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = r13.toString()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = "<table border=\"1\">\n"
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.util.Iterator r14 = r11.iterator()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
        L_0x0099:
            boolean r13 = r14.hasNext()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            if (r13 == 0) goto L_0x0121
            java.lang.Object r10 = r14.next()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r10 = (java.lang.String) r10     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r0 = r16
            java.lang.Object r13 = r0.get(r10)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.Boolean r13 = (java.lang.Boolean) r13     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            boolean r12 = r13.booleanValue()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r1 = ""
            java.lang.String r9 = ""
            if (r12 == 0) goto L_0x011c
            java.lang.String r1 = "green"
            java.lang.String r9 = "PASSED"
        L_0x00bb:
            java.lang.String r13 = "<tr>\n"
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r13.<init>()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r15 = "<td><h2>"
            java.lang.StringBuilder r13 = r13.append(r15)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = r13.append(r10)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r15 = "</h2></td>"
            java.lang.StringBuilder r13 = r13.append(r15)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = r13.toString()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = new java.lang.StringBuilder     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r13.<init>()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r15 = "<td><h2 style=\"background-color:"
            java.lang.StringBuilder r13 = r13.append(r15)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = r13.append(r1)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r15 = ";\">"
            java.lang.StringBuilder r13 = r13.append(r15)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.StringBuilder r13 = r13.append(r9)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r15 = "</h2></td>\n"
            java.lang.StringBuilder r13 = r13.append(r15)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = r13.toString()     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = "</tr>\n"
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            goto L_0x0099
        L_0x0108:
            r2 = move-exception
            r4 = r5
        L_0x010a:
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)     // Catch:{ all -> 0x0152 }
            java.lang.String r13 = r2.toString()     // Catch:{ all -> 0x0152 }
            com.frontier_silicon.loggerlib.LogLevel r14 = com.frontier_silicon.loggerlib.LogLevel.Error     // Catch:{ all -> 0x0152 }
            logToLogcat(r13, r14)     // Catch:{ all -> 0x0152 }
            if (r4 == 0) goto L_0x011b
            r4.close()     // Catch:{ IOException -> 0x0144 }
        L_0x011b:
            return
        L_0x011c:
            java.lang.String r1 = "red"
            java.lang.String r9 = "FAILED"
            goto L_0x00bb
        L_0x0121:
            java.lang.String r13 = "</table>\n"
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            java.lang.String r13 = "<p><hr>"
            r5.write(r13)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            r5.write(r3)     // Catch:{ Exception -> 0x0108, all -> 0x0167 }
            if (r5 == 0) goto L_0x016c
            r5.close()     // Catch:{ IOException -> 0x0135 }
            r4 = r5
            goto L_0x011b
        L_0x0135:
            r2 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)
            java.lang.String r13 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r14 = com.frontier_silicon.loggerlib.LogLevel.Error
            logToLogcat(r13, r14)
            r4 = r5
            goto L_0x011b
        L_0x0144:
            r2 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)
            java.lang.String r13 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r14 = com.frontier_silicon.loggerlib.LogLevel.Error
            logToLogcat(r13, r14)
            goto L_0x011b
        L_0x0152:
            r13 = move-exception
        L_0x0153:
            if (r4 == 0) goto L_0x0158
            r4.close()     // Catch:{ IOException -> 0x0159 }
        L_0x0158:
            throw r13
        L_0x0159:
            r2 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r2)
            java.lang.String r14 = r2.toString()
            com.frontier_silicon.loggerlib.LogLevel r15 = com.frontier_silicon.loggerlib.LogLevel.Error
            logToLogcat(r14, r15)
            goto L_0x0158
        L_0x0167:
            r13 = move-exception
            r4 = r5
            goto L_0x0153
        L_0x016a:
            r2 = move-exception
            goto L_0x010a
        L_0x016c:
            r4 = r5
            goto L_0x011b
        */
        throw new UnsupportedOperationException("Method not decompiled: com.frontier_silicon.loggerlib.FsLogger.createHTMLReport(java.util.HashMap, java.lang.String):void");
    }

    public static void setRadioSoftwareVer(String radioVer) {
        mRadioSoftwareVer = radioVer;
    }

    public static String getRadioSoftwareVer() {
        return mRadioSoftwareVer;
    }

    public static void setRadioId(String radioId) {
        mRadioId = radioId;
    }

    public static String getRadioId() {
        return mRadioId;
    }

    public static void setRadioFriendlyName(String radioName) {
        mRadioFriendlyName = radioName;
    }

    public static String getRadioFriendlyName() {
        return mRadioFriendlyName;
    }

    public static String mergeFilesAndReturnPath() {
        if (mCachedFileLogger == null) {
            return "";
        }
        String currentLogFilename = mCachedFileLogger.getLogFileFullPath(false);
        String oldLogFilename = mCachedFileLogger.getLogFileFullPath(true);
        if (!new File(oldLogFilename).exists()) {
            return currentLogFilename;
        }
        String mergedLogFilename = mCachedFileLogger.getCombinedLogFileFullPath();
        FileLogger.mergeFiles(new File(oldLogFilename), new File(currentLogFilename), new File(mergedLogFilename));
        return mergedLogFilename;
    }
}
