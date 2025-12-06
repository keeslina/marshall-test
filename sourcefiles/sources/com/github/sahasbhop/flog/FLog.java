package com.github.sahasbhop.flog;

import android.os.Process;
import android.util.Log;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.io.IOUtils;

public class FLog {
    private static final int STACKTRACE_LIMIT = 50;
    private static boolean sEnableFileLog = false;
    private static boolean sEnableLogcat = true;
    private static boolean sEnableSystemOut = false;
    public static final DateFormat sFileLogDateFormat = new SimpleDateFormat("yyyy-dd-MM HH:mm:ss.SSS", Locale.ENGLISH);
    private static String sLogFileName;
    private static String sLogFilePath;

    public enum LogType {
        ERROR,
        WARNING,
        DEBUG,
        INFO,
        VERBOSE
    }

    public static void setEnableLogCat(boolean enable) {
        sEnableLogcat = enable;
    }

    public static void setEnableSystemOut(boolean enable) {
        sEnableSystemOut = enable;
    }

    public static void setEnableFileLog(boolean enable, String path, String fileName) {
        sEnableFileLog = enable;
        if (enable && path != null && fileName != null) {
            sLogFilePath = path.trim();
            sLogFileName = fileName.trim();
            if (!sLogFilePath.endsWith("/")) {
                sLogFilePath += "/";
            }
        }
    }

    public static String getLogFilePaht() {
        return sLogFilePath;
    }

    public static String getLogFileName() {
        return sLogFileName;
    }

    public static synchronized void v(String format, Object... args) {
        synchronized (FLog.class) {
            String msg = String.format(format, args);
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.v(tag, msg);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.VERBOSE, tag, msg);
            }
        }
    }

    public static synchronized void v(String msg, Throwable e) {
        synchronized (FLog.class) {
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.v(tag, msg, e);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
                ThrowableExtension.printStackTrace(e);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.VERBOSE, tag, msg, e);
            }
        }
    }

    public static synchronized void d(String format, Object... args) {
        synchronized (FLog.class) {
            String msg = String.format(format, args);
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.d(tag, msg);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.DEBUG, tag, msg);
            }
        }
    }

    public static synchronized void d(String msg, Throwable e) {
        synchronized (FLog.class) {
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.d(tag, msg, e);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
                ThrowableExtension.printStackTrace(e);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.DEBUG, tag, msg, e);
            }
        }
    }

    public static synchronized void i(String format, Object... args) {
        synchronized (FLog.class) {
            String msg = String.format(format, args);
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.i(tag, msg);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.INFO, tag, msg);
            }
        }
    }

    public static synchronized void i(String msg, Throwable e) {
        synchronized (FLog.class) {
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.i(tag, msg, e);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
                ThrowableExtension.printStackTrace(e);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.INFO, tag, msg, e);
            }
        }
    }

    public static synchronized void w(String format, Object... args) {
        synchronized (FLog.class) {
            String msg = String.format(format, args);
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.w(tag, msg);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.WARNING, tag, msg);
            }
        }
    }

    public static synchronized void w(String msg, Throwable e) {
        synchronized (FLog.class) {
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.w(tag, msg, e);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
                ThrowableExtension.printStackTrace(e);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.WARNING, tag, msg, e);
            }
        }
    }

    public static synchronized void e(String format, Object... args) {
        synchronized (FLog.class) {
            String msg = String.format(format, args);
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.e(tag, msg);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.ERROR, tag, msg);
            }
        }
    }

    public static synchronized void e(String msg, Throwable e) {
        synchronized (FLog.class) {
            String tag = null;
            StackTraceElement element = getStackTraceElement();
            if (element != null) {
                tag = getTag(element);
                msg = getPrettyLog(element, msg);
            }
            if (sEnableLogcat) {
                Log.e(tag, msg, e);
            }
            if (sEnableSystemOut) {
                System.out.println(msg);
                ThrowableExtension.printStackTrace(e);
            }
            if (sEnableFileLog) {
                writeLogToFile(LogType.ERROR, tag, msg, e);
            }
        }
    }

    private static synchronized void writeLogToFile(LogType level, String tag, String msg, Throwable e) {
        synchronized (FLog.class) {
            writeLogToFile(level, tag, getStackTraceLog(msg, e));
        }
    }

    private static synchronized void writeLogToFile(LogType level, String tag, String msg) {
        synchronized (FLog.class) {
            if (sLogFilePath != null && !sLogFilePath.equals("") && sLogFileName != null && !sLogFileName.equals("")) {
                File f = new File(sLogFilePath);
                if (!f.exists()) {
                    try {
                        f.mkdirs();
                    } catch (SecurityException e) {
                    }
                }
                if (f.canWrite()) {
                    String log = getLogDisplay(level, tag, msg);
                    File f2 = new File(sLogFilePath + sLogFileName);
                    try {
                        BufferedReader reader = new BufferedReader(new StringReader(log), 256);
                        BufferedWriter writer = new BufferedWriter(new FileWriter(f2, true), 256);
                        while (true) {
                            String line = reader.readLine();
                            if (line == null) {
                                break;
                            }
                            writer.append(line);
                            writer.append(IOUtils.LINE_SEPARATOR_WINDOWS);
                        }
                        writer.flush();
                        writer.close();
                    } catch (IOException e2) {
                    }
                }
            }
        }
    }

    public static String getStackTraceLog(String msg, Throwable e) {
        StringBuilder b = new StringBuilder();
        b.append(msg).append(IOUtils.LINE_SEPARATOR_UNIX);
        if (e != null) {
            b.append(e.toString()).append(IOUtils.LINE_SEPARATOR_UNIX);
            StackTraceElement[] elements = e.getStackTrace();
            if (elements != null) {
                int i = 0;
                while (i < elements.length && i < 50) {
                    StackTraceElement element = elements[i];
                    if (element != null) {
                        b.append("\tat ").append(element.toString()).append(IOUtils.LINE_SEPARATOR_UNIX);
                    }
                    i++;
                }
                int more = elements.length - 50;
                if (more > 0) {
                    b.append("\t... ").append(more).append(" more").append(IOUtils.LINE_SEPARATOR_UNIX);
                }
            }
        }
        return b.toString();
    }

    public static String getLogDisplay(LogType level, String tag, String msg) {
        StringBuilder builder = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(new StringReader(msg), 256);
            Date date = new Date();
            date.setTime(System.currentTimeMillis());
            String time = sFileLogDateFormat.format(date);
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                builder.append(String.format("%s: ", new Object[]{time}));
                builder.append(String.format("%s/%s(%d): ", new Object[]{level, tag, Integer.valueOf(Process.myPid())}));
                builder.append(line);
                builder.append(IOUtils.LINE_SEPARATOR_WINDOWS);
            }
        } catch (IOException e) {
        }
        return builder.toString();
    }

    private static StackTraceElement getStackTraceElement() {
        StackTraceElement[] elements = Thread.currentThread().getStackTrace();
        if (elements == null || elements.length < 5) {
            return null;
        }
        return elements[4];
    }

    private static String getTag(StackTraceElement element) {
        if (element == null) {
            return null;
        }
        String className = element.getClassName();
        if (className == null) {
            return className;
        }
        String[] paths = className.split("\\.");
        if (paths.length > 0) {
            return paths[paths.length - 1];
        }
        return className;
    }

    private static String getPrettyLog(StackTraceElement element, String msg) {
        if (element == null) {
            return msg;
        }
        return String.format("%s # %s", new Object[]{element.getMethodName(), msg});
    }
}
