package org.slf4j.impl;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;

public class SimpleLoggerFactory implements ILoggerFactory {
    ConcurrentMap<String, Logger> loggerMap = new ConcurrentHashMap();

    public SimpleLoggerFactory() {
        SimpleLogger.init();
    }

    public Logger getLogger(String name) {
        Logger simpleLogger = (Logger) this.loggerMap.get(name);
        if (simpleLogger != null) {
            return simpleLogger;
        }
        Logger newInstance = new SimpleLogger(name);
        Logger oldInstance = this.loggerMap.putIfAbsent(name, newInstance);
        if (oldInstance != null) {
            newInstance = oldInstance;
        }
        return newInstance;
    }

    /* access modifiers changed from: package-private */
    public void reset() {
        this.loggerMap.clear();
    }
}
