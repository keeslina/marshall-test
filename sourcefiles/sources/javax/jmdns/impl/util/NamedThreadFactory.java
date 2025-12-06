package javax.jmdns.impl.util;

import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class NamedThreadFactory implements ThreadFactory {
    private final ThreadFactory _delegate = Executors.defaultThreadFactory();
    private final String _namePrefix;

    public NamedThreadFactory(String namePrefix) {
        this._namePrefix = namePrefix;
    }

    public Thread newThread(Runnable runnable) {
        Thread thread = this._delegate.newThread(runnable);
        thread.setName(this._namePrefix + ' ' + thread.getName());
        return thread;
    }
}
