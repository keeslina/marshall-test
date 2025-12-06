package javax.jmdns.impl;

import java.util.EventListener;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import javax.jmdns.ServiceEvent;
import javax.jmdns.ServiceInfo;
import javax.jmdns.ServiceListener;
import javax.jmdns.ServiceTypeListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ListenerStatus<T extends EventListener> {
    public static final boolean ASYNCHRONOUS = false;
    public static final boolean SYNCHRONOUS = true;
    private final T _listener;
    private final boolean _synch;

    public static class ServiceListenerStatus extends ListenerStatus<ServiceListener> {
        private static Logger logger = LoggerFactory.getLogger(ServiceListenerStatus.class.getName());
        private final ConcurrentMap<String, ServiceInfo> _addedServices = new ConcurrentHashMap(32);

        public ServiceListenerStatus(ServiceListener listener, boolean synch) {
            super(listener, synch);
        }

        /* access modifiers changed from: package-private */
        public void serviceAdded(ServiceEvent event) {
            if (this._addedServices.putIfAbsent(event.getName() + "." + event.getType(), event.getInfo().clone()) == null) {
                ((ServiceListener) getListener()).serviceAdded(event);
                ServiceInfo info = event.getInfo();
                if (info != null && info.hasData()) {
                    ((ServiceListener) getListener()).serviceResolved(event);
                    return;
                }
                return;
            }
            logger.debug("Service Added called for a service already added: {}", (Object) event);
        }

        /* access modifiers changed from: package-private */
        public void serviceRemoved(ServiceEvent event) {
            String qualifiedName = event.getName() + "." + event.getType();
            if (this._addedServices.remove(qualifiedName, this._addedServices.get(qualifiedName))) {
                ((ServiceListener) getListener()).serviceRemoved(event);
            } else {
                logger.debug("Service Removed called for a service already removed: {}", (Object) event);
            }
        }

        /* access modifiers changed from: package-private */
        public synchronized void serviceResolved(ServiceEvent event) {
            ServiceInfo info = event.getInfo();
            if (info == null || !info.hasData()) {
                logger.warn("Service Resolved called for an unresolved event: {}", (Object) event);
            } else {
                String qualifiedName = event.getName() + "." + event.getType();
                ServiceInfo previousServiceInfo = (ServiceInfo) this._addedServices.get(qualifiedName);
                if (_sameInfo(info, previousServiceInfo)) {
                    logger.debug("Service Resolved called for a service already resolved: {}", (Object) event);
                } else if (previousServiceInfo == null) {
                    if (this._addedServices.putIfAbsent(qualifiedName, info.clone()) == null) {
                        ((ServiceListener) getListener()).serviceResolved(event);
                    }
                } else if (this._addedServices.replace(qualifiedName, previousServiceInfo, info.clone())) {
                    ((ServiceListener) getListener()).serviceResolved(event);
                }
            }
        }

        private static final boolean _sameInfo(ServiceInfo info, ServiceInfo lastInfo) {
            if (info == null || lastInfo == null || !info.equals(lastInfo)) {
                return false;
            }
            byte[] text = info.getTextBytes();
            byte[] lastText = lastInfo.getTextBytes();
            if (text.length != lastText.length) {
                return false;
            }
            for (int i = 0; i < text.length; i++) {
                if (text[i] != lastText[i]) {
                    return false;
                }
            }
            if (info.hasSameAddresses(lastInfo)) {
                return true;
            }
            return false;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder(2048);
            sb.append("[Status for ");
            sb.append(((ServiceListener) getListener()).toString());
            if (this._addedServices.isEmpty()) {
                sb.append(" no type event ");
            } else {
                sb.append(" (");
                for (String service : this._addedServices.keySet()) {
                    sb.append(service + ", ");
                }
                sb.append(") ");
            }
            sb.append("]");
            return sb.toString();
        }
    }

    public static class ServiceTypeListenerStatus extends ListenerStatus<ServiceTypeListener> {
        private static Logger logger = LoggerFactory.getLogger(ServiceTypeListenerStatus.class.getName());
        private final ConcurrentMap<String, String> _addedTypes = new ConcurrentHashMap(32);

        public ServiceTypeListenerStatus(ServiceTypeListener listener, boolean synch) {
            super(listener, synch);
        }

        /* access modifiers changed from: package-private */
        public void serviceTypeAdded(ServiceEvent event) {
            if (this._addedTypes.putIfAbsent(event.getType(), event.getType()) == null) {
                ((ServiceTypeListener) getListener()).serviceTypeAdded(event);
            } else {
                logger.trace("Service Type Added called for a service type already added: {}", (Object) event);
            }
        }

        /* access modifiers changed from: package-private */
        public void subTypeForServiceTypeAdded(ServiceEvent event) {
            if (this._addedTypes.putIfAbsent(event.getType(), event.getType()) == null) {
                ((ServiceTypeListener) getListener()).subTypeForServiceTypeAdded(event);
            } else {
                logger.trace("Service Sub Type Added called for a service sub type already added: {}", (Object) event);
            }
        }

        public String toString() {
            StringBuilder sb = new StringBuilder(2048);
            sb.append("[Status for ");
            sb.append(((ServiceTypeListener) getListener()).toString());
            if (this._addedTypes.isEmpty()) {
                sb.append(" no type event ");
            } else {
                sb.append(" (");
                for (String type : this._addedTypes.keySet()) {
                    sb.append(type + ", ");
                }
                sb.append(") ");
            }
            sb.append("]");
            return sb.toString();
        }
    }

    public ListenerStatus(T listener, boolean synch) {
        this._listener = listener;
        this._synch = synch;
    }

    public T getListener() {
        return this._listener;
    }

    public boolean isSynchronous() {
        return this._synch;
    }

    public int hashCode() {
        return getListener().hashCode();
    }

    public boolean equals(Object obj) {
        return (obj instanceof ListenerStatus) && getListener().equals(((ListenerStatus) obj).getListener());
    }

    public String toString() {
        return "[Status for " + getListener().toString() + "]";
    }
}
