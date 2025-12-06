package org.slf4j.impl;

import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import com.spotify.sdk.android.authentication.AuthenticationResponse;
import io.fabric.sdk.android.services.network.HttpRequest;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import org.slf4j.event.LoggingEvent;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MarkerIgnoringBase;
import org.slf4j.helpers.MessageFormatter;
import org.slf4j.helpers.Util;

public class SimpleLogger extends MarkerIgnoringBase {
    private static final String CONFIGURATION_FILE = "simplelogger.properties";
    private static DateFormat DATE_FORMATTER = null;
    public static final String DATE_TIME_FORMAT_KEY = "org.slf4j.simpleLogger.dateTimeFormat";
    private static String DATE_TIME_FORMAT_STR = null;
    private static int DEFAULT_LOG_LEVEL = 20;
    public static final String DEFAULT_LOG_LEVEL_KEY = "org.slf4j.simpleLogger.defaultLogLevel";
    private static boolean INITIALIZED = false;
    private static boolean LEVEL_IN_BRACKETS = false;
    public static final String LEVEL_IN_BRACKETS_KEY = "org.slf4j.simpleLogger.levelInBrackets";
    private static String LOG_FILE = "System.err";
    public static final String LOG_FILE_KEY = "org.slf4j.simpleLogger.logFile";
    public static final String LOG_KEY_PREFIX = "org.slf4j.simpleLogger.log.";
    private static final int LOG_LEVEL_DEBUG = 10;
    private static final int LOG_LEVEL_ERROR = 40;
    private static final int LOG_LEVEL_INFO = 20;
    private static final int LOG_LEVEL_TRACE = 0;
    private static final int LOG_LEVEL_WARN = 30;
    private static boolean SHOW_DATE_TIME = false;
    public static final String SHOW_DATE_TIME_KEY = "org.slf4j.simpleLogger.showDateTime";
    private static boolean SHOW_LOG_NAME = true;
    public static final String SHOW_LOG_NAME_KEY = "org.slf4j.simpleLogger.showLogName";
    private static boolean SHOW_SHORT_LOG_NAME = false;
    public static final String SHOW_SHORT_LOG_NAME_KEY = "org.slf4j.simpleLogger.showShortLogName";
    private static boolean SHOW_THREAD_NAME = true;
    public static final String SHOW_THREAD_NAME_KEY = "org.slf4j.simpleLogger.showThreadName";
    private static final Properties SIMPLE_LOGGER_PROPS = new Properties();
    private static long START_TIME = System.currentTimeMillis();
    public static final String SYSTEM_PREFIX = "org.slf4j.simpleLogger.";
    private static PrintStream TARGET_STREAM = null;
    private static String WARN_LEVEL_STRING = "WARN";
    public static final String WARN_LEVEL_STRING_KEY = "org.slf4j.simpleLogger.warnLevelString";
    private static final long serialVersionUID = -632788891211436180L;
    protected int currentLogLevel = 20;
    private transient String shortLogName = null;

    private static String getStringProperty(String name) {
        String prop = null;
        try {
            prop = System.getProperty(name);
        } catch (SecurityException e) {
        }
        return prop == null ? SIMPLE_LOGGER_PROPS.getProperty(name) : prop;
    }

    private static String getStringProperty(String name, String defaultValue) {
        String prop = getStringProperty(name);
        return prop == null ? defaultValue : prop;
    }

    private static boolean getBooleanProperty(String name, boolean defaultValue) {
        String prop = getStringProperty(name);
        return prop == null ? defaultValue : "true".equalsIgnoreCase(prop);
    }

    static void init() {
        if (!INITIALIZED) {
            INITIALIZED = true;
            loadProperties();
            String defaultLogLevelString = getStringProperty(DEFAULT_LOG_LEVEL_KEY, (String) null);
            if (defaultLogLevelString != null) {
                DEFAULT_LOG_LEVEL = stringToLevel(defaultLogLevelString);
            }
            SHOW_LOG_NAME = getBooleanProperty(SHOW_LOG_NAME_KEY, SHOW_LOG_NAME);
            SHOW_SHORT_LOG_NAME = getBooleanProperty(SHOW_SHORT_LOG_NAME_KEY, SHOW_SHORT_LOG_NAME);
            SHOW_DATE_TIME = getBooleanProperty(SHOW_DATE_TIME_KEY, SHOW_DATE_TIME);
            SHOW_THREAD_NAME = getBooleanProperty(SHOW_THREAD_NAME_KEY, SHOW_THREAD_NAME);
            DATE_TIME_FORMAT_STR = getStringProperty(DATE_TIME_FORMAT_KEY, DATE_TIME_FORMAT_STR);
            LEVEL_IN_BRACKETS = getBooleanProperty(LEVEL_IN_BRACKETS_KEY, LEVEL_IN_BRACKETS);
            WARN_LEVEL_STRING = getStringProperty(WARN_LEVEL_STRING_KEY, WARN_LEVEL_STRING);
            LOG_FILE = getStringProperty(LOG_FILE_KEY, LOG_FILE);
            TARGET_STREAM = computeTargetStream(LOG_FILE);
            if (DATE_TIME_FORMAT_STR != null) {
                try {
                    DATE_FORMATTER = new SimpleDateFormat(DATE_TIME_FORMAT_STR);
                } catch (IllegalArgumentException e) {
                    Util.report("Bad date format in simplelogger.properties; will output relative time", e);
                }
            }
        }
    }

    private static PrintStream computeTargetStream(String logFile) {
        if ("System.err".equalsIgnoreCase(logFile)) {
            return System.err;
        }
        if ("System.out".equalsIgnoreCase(logFile)) {
            return System.out;
        }
        try {
            return new PrintStream(new FileOutputStream(logFile));
        } catch (FileNotFoundException e) {
            Util.report("Could not open [" + logFile + "]. Defaulting to System.err", e);
            return System.err;
        }
    }

    private static void loadProperties() {
        InputStream in = (InputStream) AccessController.doPrivileged(new PrivilegedAction<InputStream>() {
            public InputStream run() {
                ClassLoader threadCL = Thread.currentThread().getContextClassLoader();
                if (threadCL != null) {
                    return threadCL.getResourceAsStream(SimpleLogger.CONFIGURATION_FILE);
                }
                return ClassLoader.getSystemResourceAsStream(SimpleLogger.CONFIGURATION_FILE);
            }
        });
        if (in != null) {
            try {
                SIMPLE_LOGGER_PROPS.load(in);
                in.close();
            } catch (IOException e) {
            }
        }
    }

    SimpleLogger(String name) {
        this.name = name;
        String levelString = recursivelyComputeLevelString();
        if (levelString != null) {
            this.currentLogLevel = stringToLevel(levelString);
        } else {
            this.currentLogLevel = DEFAULT_LOG_LEVEL;
        }
    }

    /* access modifiers changed from: package-private */
    public String recursivelyComputeLevelString() {
        String tempName = this.name;
        String levelString = null;
        int indexOfLastDot = tempName.length();
        while (levelString == null && indexOfLastDot > -1) {
            tempName = tempName.substring(0, indexOfLastDot);
            levelString = getStringProperty(LOG_KEY_PREFIX + tempName, (String) null);
            indexOfLastDot = String.valueOf(tempName).lastIndexOf(".");
        }
        return levelString;
    }

    private static int stringToLevel(String levelStr) {
        if ("trace".equalsIgnoreCase(levelStr)) {
            return 0;
        }
        if ("debug".equalsIgnoreCase(levelStr)) {
            return 10;
        }
        if ("info".equalsIgnoreCase(levelStr)) {
            return 20;
        }
        if ("warn".equalsIgnoreCase(levelStr)) {
            return 30;
        }
        if (AuthenticationResponse.QueryParams.ERROR.equalsIgnoreCase(levelStr)) {
            return 40;
        }
        return 20;
    }

    private void log(int level, String message, Throwable t) {
        if (isLevelEnabled(level)) {
            StringBuilder buf = new StringBuilder(32);
            if (SHOW_DATE_TIME) {
                if (DATE_FORMATTER != null) {
                    buf.append(getFormattedDate());
                    buf.append(' ');
                } else {
                    buf.append(System.currentTimeMillis() - START_TIME);
                    buf.append(' ');
                }
            }
            if (SHOW_THREAD_NAME) {
                buf.append('[');
                buf.append(Thread.currentThread().getName());
                buf.append("] ");
            }
            if (LEVEL_IN_BRACKETS) {
                buf.append('[');
            }
            switch (level) {
                case 0:
                    buf.append(HttpRequest.METHOD_TRACE);
                    break;
                case 10:
                    buf.append("DEBUG");
                    break;
                case 20:
                    buf.append("INFO");
                    break;
                case 30:
                    buf.append(WARN_LEVEL_STRING);
                    break;
                case 40:
                    buf.append("ERROR");
                    break;
            }
            if (LEVEL_IN_BRACKETS) {
                buf.append(']');
            }
            buf.append(' ');
            if (SHOW_SHORT_LOG_NAME) {
                if (this.shortLogName == null) {
                    this.shortLogName = computeShortName();
                }
                buf.append(String.valueOf(this.shortLogName)).append(" - ");
            } else if (SHOW_LOG_NAME) {
                buf.append(String.valueOf(this.name)).append(" - ");
            }
            buf.append(message);
            write(buf, t);
        }
    }

    /* access modifiers changed from: package-private */
    public void write(StringBuilder buf, Throwable t) {
        TARGET_STREAM.println(buf.toString());
        if (t != null) {
            ThrowableExtension.printStackTrace(t, TARGET_STREAM);
        }
        TARGET_STREAM.flush();
    }

    private String getFormattedDate() {
        String dateText;
        Date now = new Date();
        synchronized (DATE_FORMATTER) {
            dateText = DATE_FORMATTER.format(now);
        }
        return dateText;
    }

    private String computeShortName() {
        return this.name.substring(this.name.lastIndexOf(".") + 1);
    }

    private void formatAndLog(int level, String format, Object arg1, Object arg2) {
        if (isLevelEnabled(level)) {
            FormattingTuple tp = MessageFormatter.format(format, arg1, arg2);
            log(level, tp.getMessage(), tp.getThrowable());
        }
    }

    private void formatAndLog(int level, String format, Object... arguments) {
        if (isLevelEnabled(level)) {
            FormattingTuple tp = MessageFormatter.arrayFormat(format, arguments);
            log(level, tp.getMessage(), tp.getThrowable());
        }
    }

    /* access modifiers changed from: protected */
    public boolean isLevelEnabled(int logLevel) {
        return logLevel >= this.currentLogLevel;
    }

    public boolean isTraceEnabled() {
        return isLevelEnabled(0);
    }

    public void trace(String msg) {
        log(0, msg, (Throwable) null);
    }

    public void trace(String format, Object param1) {
        formatAndLog(0, format, param1, (Object) null);
    }

    public void trace(String format, Object param1, Object param2) {
        formatAndLog(0, format, param1, param2);
    }

    public void trace(String format, Object... argArray) {
        formatAndLog(0, format, argArray);
    }

    public void trace(String msg, Throwable t) {
        log(0, msg, t);
    }

    public boolean isDebugEnabled() {
        return isLevelEnabled(10);
    }

    public void debug(String msg) {
        log(10, msg, (Throwable) null);
    }

    public void debug(String format, Object param1) {
        formatAndLog(10, format, param1, (Object) null);
    }

    public void debug(String format, Object param1, Object param2) {
        formatAndLog(10, format, param1, param2);
    }

    public void debug(String format, Object... argArray) {
        formatAndLog(10, format, argArray);
    }

    public void debug(String msg, Throwable t) {
        log(10, msg, t);
    }

    public boolean isInfoEnabled() {
        return isLevelEnabled(20);
    }

    public void info(String msg) {
        log(20, msg, (Throwable) null);
    }

    public void info(String format, Object arg) {
        formatAndLog(20, format, arg, (Object) null);
    }

    public void info(String format, Object arg1, Object arg2) {
        formatAndLog(20, format, arg1, arg2);
    }

    public void info(String format, Object... argArray) {
        formatAndLog(20, format, argArray);
    }

    public void info(String msg, Throwable t) {
        log(20, msg, t);
    }

    public boolean isWarnEnabled() {
        return isLevelEnabled(30);
    }

    public void warn(String msg) {
        log(30, msg, (Throwable) null);
    }

    public void warn(String format, Object arg) {
        formatAndLog(30, format, arg, (Object) null);
    }

    public void warn(String format, Object arg1, Object arg2) {
        formatAndLog(30, format, arg1, arg2);
    }

    public void warn(String format, Object... argArray) {
        formatAndLog(30, format, argArray);
    }

    public void warn(String msg, Throwable t) {
        log(30, msg, t);
    }

    public boolean isErrorEnabled() {
        return isLevelEnabled(40);
    }

    public void error(String msg) {
        log(40, msg, (Throwable) null);
    }

    public void error(String format, Object arg) {
        formatAndLog(40, format, arg, (Object) null);
    }

    public void error(String format, Object arg1, Object arg2) {
        formatAndLog(40, format, arg1, arg2);
    }

    public void error(String format, Object... argArray) {
        formatAndLog(40, format, argArray);
    }

    public void error(String msg, Throwable t) {
        log(40, msg, t);
    }

    public void log(LoggingEvent event) {
        int levelInt = event.getLevel().toInt();
        if (isLevelEnabled(levelInt)) {
            log(levelInt, MessageFormatter.arrayFormat(event.getMessage(), event.getArgumentArray(), event.getThrowable()).getMessage(), event.getThrowable());
        }
    }
}
