package android.databinding;

import java.util.ArrayList;
import java.util.List;

public class CallbackRegistry<C, T, A> implements Cloneable {
    private static final String TAG = "CallbackRegistry";
    private List<C> mCallbacks = new ArrayList();
    private long mFirst64Removed = 0;
    private int mNotificationLevel;
    private final NotifierCallback<C, T, A> mNotifier;
    private long[] mRemainderRemoved;

    public static abstract class NotifierCallback<C, T, A> {
        public abstract void onNotifyCallback(C c, T t, int i, A a);
    }

    public CallbackRegistry(NotifierCallback<C, T, A> notifier) {
        this.mNotifier = notifier;
    }

    public synchronized void notifyCallbacks(T sender, int arg, A arg2) {
        this.mNotificationLevel++;
        notifyRecurse(sender, arg, arg2);
        this.mNotificationLevel--;
        if (this.mNotificationLevel == 0) {
            if (this.mRemainderRemoved != null) {
                for (int i = this.mRemainderRemoved.length - 1; i >= 0; i--) {
                    long removedBits = this.mRemainderRemoved[i];
                    if (removedBits != 0) {
                        removeRemovedCallbacks((i + 1) * 64, removedBits);
                        this.mRemainderRemoved[i] = 0;
                    }
                }
            }
            if (this.mFirst64Removed != 0) {
                removeRemovedCallbacks(0, this.mFirst64Removed);
                this.mFirst64Removed = 0;
            }
        }
    }

    private void notifyFirst64(T sender, int arg, A arg2) {
        notifyCallbacks(sender, arg, arg2, 0, Math.min(64, this.mCallbacks.size()), this.mFirst64Removed);
    }

    private void notifyRecurse(T sender, int arg, A arg2) {
        int callbackCount = this.mCallbacks.size();
        int remainderIndex = this.mRemainderRemoved == null ? -1 : this.mRemainderRemoved.length - 1;
        notifyRemainder(sender, arg, arg2, remainderIndex);
        notifyCallbacks(sender, arg, arg2, (remainderIndex + 2) * 64, callbackCount, 0);
    }

    private void notifyRemainder(T sender, int arg, A arg2, int remainderIndex) {
        if (remainderIndex < 0) {
            notifyFirst64(sender, arg, arg2);
            return;
        }
        long bits = this.mRemainderRemoved[remainderIndex];
        int startIndex = (remainderIndex + 1) * 64;
        int endIndex = Math.min(this.mCallbacks.size(), startIndex + 64);
        notifyRemainder(sender, arg, arg2, remainderIndex - 1);
        notifyCallbacks(sender, arg, arg2, startIndex, endIndex, bits);
    }

    private void notifyCallbacks(T sender, int arg, A arg2, int startIndex, int endIndex, long bits) {
        long bitMask = 1;
        for (int i = startIndex; i < endIndex; i++) {
            if ((bits & bitMask) == 0) {
                this.mNotifier.onNotifyCallback(this.mCallbacks.get(i), sender, arg, arg2);
            }
            bitMask <<= 1;
        }
    }

    public synchronized void add(C callback) {
        if (callback == null) {
            throw new IllegalArgumentException("callback cannot be null");
        }
        int index = this.mCallbacks.lastIndexOf(callback);
        if (index < 0 || isRemoved(index)) {
            this.mCallbacks.add(callback);
        }
    }

    private boolean isRemoved(int index) {
        if (index < 64) {
            if ((this.mFirst64Removed & (1 << index)) != 0) {
                return true;
            }
            return false;
        } else if (this.mRemainderRemoved == null) {
            return false;
        } else {
            int maskIndex = (index / 64) - 1;
            if (maskIndex >= this.mRemainderRemoved.length) {
                return false;
            }
            if ((this.mRemainderRemoved[maskIndex] & (1 << (index % 64))) == 0) {
                return false;
            }
            return true;
        }
    }

    private void removeRemovedCallbacks(int startIndex, long removed) {
        long bitMask = Long.MIN_VALUE;
        for (int i = (startIndex + 64) - 1; i >= startIndex; i--) {
            if ((removed & bitMask) != 0) {
                this.mCallbacks.remove(i);
            }
            bitMask >>>= 1;
        }
    }

    public synchronized void remove(C callback) {
        if (this.mNotificationLevel == 0) {
            this.mCallbacks.remove(callback);
        } else {
            int index = this.mCallbacks.lastIndexOf(callback);
            if (index >= 0) {
                setRemovalBit(index);
            }
        }
    }

    private void setRemovalBit(int index) {
        if (index < 64) {
            this.mFirst64Removed |= 1 << index;
            return;
        }
        int remainderIndex = (index / 64) - 1;
        if (this.mRemainderRemoved == null) {
            this.mRemainderRemoved = new long[(this.mCallbacks.size() / 64)];
        } else if (this.mRemainderRemoved.length <= remainderIndex) {
            long[] newRemainders = new long[(this.mCallbacks.size() / 64)];
            System.arraycopy(this.mRemainderRemoved, 0, newRemainders, 0, this.mRemainderRemoved.length);
            this.mRemainderRemoved = newRemainders;
        }
        long[] jArr = this.mRemainderRemoved;
        jArr[remainderIndex] = jArr[remainderIndex] | (1 << (index % 64));
    }

    public synchronized ArrayList<C> copyCallbacks() {
        ArrayList<C> callbacks;
        callbacks = new ArrayList<>(this.mCallbacks.size());
        int numListeners = this.mCallbacks.size();
        for (int i = 0; i < numListeners; i++) {
            if (!isRemoved(i)) {
                callbacks.add(this.mCallbacks.get(i));
            }
        }
        return callbacks;
    }

    public synchronized void copyCallbacks(List<C> callbacks) {
        callbacks.clear();
        int numListeners = this.mCallbacks.size();
        for (int i = 0; i < numListeners; i++) {
            if (!isRemoved(i)) {
                callbacks.add(this.mCallbacks.get(i));
            }
        }
    }

    public synchronized boolean isEmpty() {
        boolean z = true;
        synchronized (this) {
            if (!this.mCallbacks.isEmpty()) {
                if (this.mNotificationLevel == 0) {
                    z = false;
                } else {
                    int numListeners = this.mCallbacks.size();
                    int i = 0;
                    while (true) {
                        if (i >= numListeners) {
                            break;
                        } else if (!isRemoved(i)) {
                            z = false;
                            break;
                        } else {
                            i++;
                        }
                    }
                }
            }
        }
        return z;
    }

    public synchronized void clear() {
        if (this.mNotificationLevel == 0) {
            this.mCallbacks.clear();
        } else if (!this.mCallbacks.isEmpty()) {
            for (int i = this.mCallbacks.size() - 1; i >= 0; i--) {
                setRemovalBit(i);
            }
        }
    }

    /* JADX DEBUG: Multi-variable search result rejected for TypeSearchVarInfo{r6v1, resolved type: java.lang.Object} */
    /* JADX DEBUG: Multi-variable search result rejected for TypeSearchVarInfo{r0v0, resolved type: android.databinding.CallbackRegistry<C, T, A>} */
    /* JADX WARNING: Multi-variable type inference failed */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public synchronized android.databinding.CallbackRegistry<C, T, A> clone() {
        /*
            r8 = this;
            monitor-enter(r8)
            r2 = 0
            java.lang.Object r6 = super.clone()     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r0 = r6
            android.databinding.CallbackRegistry r0 = (android.databinding.CallbackRegistry) r0     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r2 = r0
            r6 = 0
            r2.mFirst64Removed = r6     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r6 = 0
            r2.mRemainderRemoved = r6     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r6 = 0
            r2.mNotificationLevel = r6     // Catch:{ CloneNotSupportedException -> 0x0038 }
            java.util.ArrayList r6 = new java.util.ArrayList     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r6.<init>()     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r2.mCallbacks = r6     // Catch:{ CloneNotSupportedException -> 0x0038 }
            java.util.List<C> r6 = r8.mCallbacks     // Catch:{ CloneNotSupportedException -> 0x0038 }
            int r5 = r6.size()     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r4 = 0
        L_0x0022:
            if (r4 >= r5) goto L_0x003c
            boolean r6 = r8.isRemoved(r4)     // Catch:{ CloneNotSupportedException -> 0x0038 }
            if (r6 != 0) goto L_0x0035
            java.util.List<C> r6 = r2.mCallbacks     // Catch:{ CloneNotSupportedException -> 0x0038 }
            java.util.List<C> r7 = r8.mCallbacks     // Catch:{ CloneNotSupportedException -> 0x0038 }
            java.lang.Object r7 = r7.get(r4)     // Catch:{ CloneNotSupportedException -> 0x0038 }
            r6.add(r7)     // Catch:{ CloneNotSupportedException -> 0x0038 }
        L_0x0035:
            int r4 = r4 + 1
            goto L_0x0022
        L_0x0038:
            r3 = move-exception
            com.google.devtools.build.android.desugar.runtime.ThrowableExtension.printStackTrace(r3)     // Catch:{ all -> 0x003e }
        L_0x003c:
            monitor-exit(r8)
            return r2
        L_0x003e:
            r6 = move-exception
            monitor-exit(r8)
            throw r6
        */
        throw new UnsupportedOperationException("Method not decompiled: android.databinding.CallbackRegistry.clone():android.databinding.CallbackRegistry");
    }
}
