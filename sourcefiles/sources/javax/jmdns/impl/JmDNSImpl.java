package javax.jmdns.impl;

import android.support.v7.widget.helper.ItemTouchHelper;
import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.io.IOException;
import java.io.Serializable;
import java.net.DatagramPacket;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import javax.jmdns.JmDNS;
import javax.jmdns.ServiceEvent;
import javax.jmdns.ServiceInfo;
import javax.jmdns.ServiceListener;
import javax.jmdns.ServiceTypeListener;
import javax.jmdns.impl.DNSRecord;
import javax.jmdns.impl.DNSTaskStarter;
import javax.jmdns.impl.ListenerStatus;
import javax.jmdns.impl.NameRegister;
import javax.jmdns.impl.constants.DNSConstants;
import javax.jmdns.impl.constants.DNSRecordClass;
import javax.jmdns.impl.constants.DNSRecordType;
import javax.jmdns.impl.constants.DNSState;
import javax.jmdns.impl.tasks.DNSTask;
import javax.jmdns.impl.util.NamedThreadFactory;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JmDNSImpl extends JmDNS implements DNSStatefulObject, DNSTaskStarter {
    private static final Random _random = new Random();
    private static Logger logger = LoggerFactory.getLogger(JmDNSImpl.class.getName());
    private final DNSCache _cache;
    private volatile JmDNS.Delegate _delegate;
    private final ExecutorService _executor = Executors.newSingleThreadExecutor(new NamedThreadFactory("JmDNS"));
    private volatile InetAddress _group;
    private Thread _incomingListener;
    private final ReentrantLock _ioLock = new ReentrantLock();
    private long _lastThrottleIncrement;
    private final List<DNSListener> _listeners;
    private HostInfo _localHost;
    private final String _name;
    private DNSIncoming _plannedAnswer;
    private final Object _recoverLock = new Object();
    private final ConcurrentMap<String, ServiceCollector> _serviceCollectors;
    final ConcurrentMap<String, List<ListenerStatus.ServiceListenerStatus>> _serviceListeners;
    private final ConcurrentMap<String, ServiceTypeEntry> _serviceTypes;
    private final ConcurrentMap<String, ServiceInfo> _services;
    protected Thread _shutdown;
    private volatile MulticastSocket _socket;
    private int _throttle;
    private final Set<ListenerStatus.ServiceTypeListenerStatus> _typeListeners;

    public enum Operation {
        Remove,
        Update,
        Add,
        RegisterServiceType,
        Noop
    }

    public static class ServiceTypeEntry extends AbstractMap<String, String> implements Cloneable {
        private final Set<Map.Entry<String, String>> _entrySet = new HashSet();
        private final String _type;

        private static class SubTypeEntry implements Map.Entry<String, String>, Serializable, Cloneable {
            private static final long serialVersionUID = 9188503522395855322L;
            private final String _key;
            private final String _value;

            public SubTypeEntry(String subtype) {
                this._value = subtype == null ? "" : subtype;
                this._key = this._value.toLowerCase();
            }

            public String getKey() {
                return this._key;
            }

            public String getValue() {
                return this._value;
            }

            public String setValue(String value) {
                throw new UnsupportedOperationException();
            }

            public boolean equals(Object entry) {
                if (!(entry instanceof Map.Entry)) {
                    return false;
                }
                return getKey().equals(((Map.Entry) entry).getKey()) && getValue().equals(((Map.Entry) entry).getValue());
            }

            public int hashCode() {
                int i = 0;
                int hashCode = this._key == null ? 0 : this._key.hashCode();
                if (this._value != null) {
                    i = this._value.hashCode();
                }
                return hashCode ^ i;
            }

            public SubTypeEntry clone() {
                return this;
            }

            public String toString() {
                return this._key + "=" + this._value;
            }
        }

        public ServiceTypeEntry(String type) {
            this._type = type;
        }

        public String getType() {
            return this._type;
        }

        public Set<Map.Entry<String, String>> entrySet() {
            return this._entrySet;
        }

        public boolean contains(String subtype) {
            return subtype != null && containsKey(subtype.toLowerCase());
        }

        public boolean add(String subtype) {
            if (subtype == null || contains(subtype)) {
                return false;
            }
            this._entrySet.add(new SubTypeEntry(subtype));
            return true;
        }

        public Iterator<String> iterator() {
            return keySet().iterator();
        }

        public ServiceTypeEntry clone() {
            ServiceTypeEntry entry = new ServiceTypeEntry(getType());
            for (Map.Entry<String, String> subTypeEntry : entrySet()) {
                entry.add(subTypeEntry.getValue());
            }
            return entry;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder(ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION);
            if (isEmpty()) {
                sb.append("empty");
            } else {
                for (String value : values()) {
                    sb.append(value);
                    sb.append(", ");
                }
                sb.setLength(sb.length() - 2);
            }
            return sb.toString();
        }
    }

    public static void main(String[] argv) {
        String version;
        try {
            Properties pomProperties = new Properties();
            pomProperties.load(JmDNSImpl.class.getResourceAsStream("/META-INF/maven/javax.jmdns/jmdns/pom.properties"));
            version = pomProperties.getProperty("version");
        } catch (Exception e) {
            version = "RUNNING.IN.IDE.FULL";
        }
        System.out.println("JmDNS version \"" + version + "\"");
        System.out.println(" ");
        System.out.println("Running on java version \"" + System.getProperty("java.version") + "\" (build " + System.getProperty("java.runtime.version") + ") from " + System.getProperty("java.vendor"));
        System.out.println("Operating environment \"" + System.getProperty("os.name") + "\" version " + System.getProperty("os.version") + " on " + System.getProperty("os.arch"));
        System.out.println("For more information on JmDNS please visit http://jmdns.org");
    }

    public JmDNSImpl(InetAddress address, String name) throws IOException {
        logger.debug("JmDNS instance created");
        this._cache = new DNSCache(100);
        this._listeners = Collections.synchronizedList(new ArrayList());
        this._serviceListeners = new ConcurrentHashMap();
        this._typeListeners = Collections.synchronizedSet(new HashSet());
        this._serviceCollectors = new ConcurrentHashMap();
        this._services = new ConcurrentHashMap(20);
        this._serviceTypes = new ConcurrentHashMap(20);
        this._localHost = HostInfo.newHostInfo(address, this, name);
        this._name = name == null ? this._localHost.getName() : name;
        openMulticastSocket(getLocalHost());
        start(getServices().values());
        startReaper();
    }

    private void start(Collection<? extends ServiceInfo> serviceInfos) {
        if (this._incomingListener == null) {
            this._incomingListener = new SocketListener(this);
            this._incomingListener.start();
        }
        startProber();
        for (ServiceInfo info : serviceInfos) {
            try {
                registerService(new ServiceInfoImpl(info));
            } catch (Exception exception) {
                logger.warn("start() Registration exception ", (Throwable) exception);
            }
        }
    }

    private void openMulticastSocket(HostInfo hostInfo) throws IOException {
        if (this._group == null) {
            if (hostInfo.getInetAddress() instanceof Inet6Address) {
                this._group = InetAddress.getByName(DNSConstants.MDNS_GROUP_IPV6);
            } else {
                this._group = InetAddress.getByName(DNSConstants.MDNS_GROUP);
            }
        }
        if (this._socket != null) {
            closeMulticastSocket();
        }
        this._socket = new MulticastSocket(DNSConstants.MDNS_PORT);
        if (hostInfo == null || hostInfo.getInterface() == null) {
            logger.trace("Trying to joinGroup({})", (Object) this._group);
            this._socket.joinGroup(this._group);
        } else {
            SocketAddress multicastAddr = new InetSocketAddress(this._group, DNSConstants.MDNS_PORT);
            logger.trace("Trying to joinGroup({}, {})", (Object) multicastAddr, (Object) hostInfo.getInterface());
            this._socket.joinGroup(multicastAddr, hostInfo.getInterface());
        }
        this._socket.setTimeToLive(255);
    }

    private void closeMulticastSocket() {
        logger.debug("closeMulticastSocket()");
        if (this._socket != null) {
            try {
                this._socket.leaveGroup(this._group);
            } catch (SocketException e) {
            }
            try {
                this._socket.close();
                while (this._incomingListener != null && this._incomingListener.isAlive()) {
                    synchronized (this) {
                        try {
                            if (this._incomingListener != null && this._incomingListener.isAlive()) {
                                logger.debug("closeMulticastSocket(): waiting for jmDNS monitor");
                                wait(1000);
                            }
                        } catch (InterruptedException e2) {
                        }
                    }
                }
                this._incomingListener = null;
            } catch (Exception exception) {
                logger.warn("closeMulticastSocket() Close socket exception ", (Throwable) exception);
            }
            this._socket = null;
        }
    }

    public boolean advanceState(DNSTask task) {
        return this._localHost.advanceState(task);
    }

    public boolean revertState() {
        return this._localHost.revertState();
    }

    public boolean cancelState() {
        return this._localHost.cancelState();
    }

    public boolean closeState() {
        return this._localHost.closeState();
    }

    public boolean recoverState() {
        return this._localHost.recoverState();
    }

    public JmDNSImpl getDns() {
        return this;
    }

    public void associateWithTask(DNSTask task, DNSState state) {
        this._localHost.associateWithTask(task, state);
    }

    public void removeAssociationWithTask(DNSTask task) {
        this._localHost.removeAssociationWithTask(task);
    }

    public boolean isAssociatedWithTask(DNSTask task, DNSState state) {
        return this._localHost.isAssociatedWithTask(task, state);
    }

    public boolean isProbing() {
        return this._localHost.isProbing();
    }

    public boolean isAnnouncing() {
        return this._localHost.isAnnouncing();
    }

    public boolean isAnnounced() {
        return this._localHost.isAnnounced();
    }

    public boolean isCanceling() {
        return this._localHost.isCanceling();
    }

    public boolean isCanceled() {
        return this._localHost.isCanceled();
    }

    public boolean isClosing() {
        return this._localHost.isClosing();
    }

    public boolean isClosed() {
        return this._localHost.isClosed();
    }

    public boolean waitForAnnounced(long timeout) {
        return this._localHost.waitForAnnounced(timeout);
    }

    public boolean waitForCanceled(long timeout) {
        return this._localHost.waitForCanceled(timeout);
    }

    public DNSCache getCache() {
        return this._cache;
    }

    public String getName() {
        return this._name;
    }

    public String getHostName() {
        return this._localHost.getName();
    }

    public HostInfo getLocalHost() {
        return this._localHost;
    }

    public InetAddress getInetAddress() throws IOException {
        return this._localHost.getInetAddress();
    }

    @Deprecated
    public InetAddress getInterface() throws IOException {
        return this._socket.getInterface();
    }

    public ServiceInfo getServiceInfo(String type, String name) {
        return getServiceInfo(type, name, false, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public ServiceInfo getServiceInfo(String type, String name, long timeout) {
        return getServiceInfo(type, name, false, timeout);
    }

    public ServiceInfo getServiceInfo(String type, String name, boolean persistent) {
        return getServiceInfo(type, name, persistent, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public ServiceInfo getServiceInfo(String type, String name, boolean persistent, long timeout) {
        ServiceInfoImpl info = resolveServiceInfo(type, name, "", persistent);
        waitForInfoData(info, timeout);
        if (info.hasData()) {
            return info;
        }
        return null;
    }

    /* access modifiers changed from: package-private */
    public ServiceInfoImpl resolveServiceInfo(String type, String name, String subtype, boolean persistent) {
        cleanCache();
        String loType = type.toLowerCase();
        registerServiceType(type);
        if (this._serviceCollectors.putIfAbsent(loType, new ServiceCollector(type)) == null) {
            addServiceListener(loType, (ServiceListener) this._serviceCollectors.get(loType), true);
        }
        ServiceInfoImpl info = getServiceInfoFromCache(type, name, subtype, persistent);
        startServiceInfoResolver(info);
        return info;
    }

    /* access modifiers changed from: package-private */
    public ServiceInfoImpl getServiceInfoFromCache(String type, String name, String subtype, boolean persistent) {
        ServiceInfoImpl cachedInfo;
        ServiceInfo cachedTextInfo;
        ServiceInfo cachedAddressInfo;
        ServiceInfo cachedAddressInfo2;
        ServiceInfo cachedServiceEntryInfo;
        ServiceInfoImpl info = new ServiceInfoImpl(type, name, subtype, 0, 0, 0, persistent, (byte[]) null);
        DNSEntry pointerEntry = getCache().getDNSEntry(new DNSRecord.Pointer(type, DNSRecordClass.CLASS_ANY, false, 0, info.getQualifiedName()));
        if (!(pointerEntry instanceof DNSRecord) || (cachedInfo = (ServiceInfoImpl) ((DNSRecord) pointerEntry).getServiceInfo(persistent)) == null) {
            return info;
        }
        Map<ServiceInfo.Fields, String> map = cachedInfo.getQualifiedNameMap();
        byte[] srvBytes = null;
        String server = "";
        DNSEntry serviceEntry = getCache().getDNSEntry(info.getQualifiedName(), DNSRecordType.TYPE_SRV, DNSRecordClass.CLASS_ANY);
        if ((serviceEntry instanceof DNSRecord) && (cachedServiceEntryInfo = ((DNSRecord) serviceEntry).getServiceInfo(persistent)) != null) {
            cachedInfo = new ServiceInfoImpl(map, cachedServiceEntryInfo.getPort(), cachedServiceEntryInfo.getWeight(), cachedServiceEntryInfo.getPriority(), persistent, (byte[]) null);
            srvBytes = cachedServiceEntryInfo.getTextBytes();
            server = cachedServiceEntryInfo.getServer();
        }
        for (DNSEntry addressEntry : getCache().getDNSEntryList(server, DNSRecordType.TYPE_A, DNSRecordClass.CLASS_ANY)) {
            if ((addressEntry instanceof DNSRecord) && (cachedAddressInfo2 = ((DNSRecord) addressEntry).getServiceInfo(persistent)) != null) {
                for (Inet4Address address : cachedAddressInfo2.getInet4Addresses()) {
                    cachedInfo.addAddress(address);
                }
                cachedInfo._setText(cachedAddressInfo2.getTextBytes());
            }
        }
        for (DNSEntry addressEntry2 : getCache().getDNSEntryList(server, DNSRecordType.TYPE_AAAA, DNSRecordClass.CLASS_ANY)) {
            if ((addressEntry2 instanceof DNSRecord) && (cachedAddressInfo = ((DNSRecord) addressEntry2).getServiceInfo(persistent)) != null) {
                for (Inet6Address address2 : cachedAddressInfo.getInet6Addresses()) {
                    cachedInfo.addAddress(address2);
                }
                cachedInfo._setText(cachedAddressInfo.getTextBytes());
            }
        }
        DNSEntry textEntry = getCache().getDNSEntry(cachedInfo.getQualifiedName(), DNSRecordType.TYPE_TXT, DNSRecordClass.CLASS_ANY);
        if ((textEntry instanceof DNSRecord) && (cachedTextInfo = ((DNSRecord) textEntry).getServiceInfo(persistent)) != null) {
            cachedInfo._setText(cachedTextInfo.getTextBytes());
        }
        if (cachedInfo.getTextBytes().length == 0) {
            cachedInfo._setText(srvBytes);
        }
        if (cachedInfo.hasData()) {
            return cachedInfo;
        }
        return info;
    }

    private void waitForInfoData(ServiceInfo info, long timeout) {
        synchronized (info) {
            long loops = timeout / 200;
            if (loops < 1) {
                loops = 1;
            }
            for (int i = 0; ((long) i) < loops && !info.hasData(); i++) {
                try {
                    info.wait(200);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    public void requestServiceInfo(String type, String name) {
        requestServiceInfo(type, name, false, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public void requestServiceInfo(String type, String name, boolean persistent) {
        requestServiceInfo(type, name, persistent, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public void requestServiceInfo(String type, String name, long timeout) {
        requestServiceInfo(type, name, false, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public void requestServiceInfo(String type, String name, boolean persistent, long timeout) {
        waitForInfoData(resolveServiceInfo(type, name, "", persistent), timeout);
    }

    /* access modifiers changed from: package-private */
    public void handleServiceResolved(ServiceEvent event) {
        List<ListenerStatus.ServiceListenerStatus> listCopy;
        List<ListenerStatus.ServiceListenerStatus> list = (List) this._serviceListeners.get(event.getType().toLowerCase());
        if (list != null && !list.isEmpty() && event.getInfo() != null && event.getInfo().hasData()) {
            final ServiceEvent localEvent = event;
            synchronized (list) {
                listCopy = new ArrayList<>(list);
            }
            for (final ListenerStatus.ServiceListenerStatus listener : listCopy) {
                this._executor.submit(new Runnable() {
                    public void run() {
                        listener.serviceResolved(localEvent);
                    }
                });
            }
        }
    }

    public void addServiceTypeListener(ServiceTypeListener listener) throws IOException {
        ListenerStatus.ServiceTypeListenerStatus status = new ListenerStatus.ServiceTypeListenerStatus(listener, false);
        this._typeListeners.add(status);
        for (String type : this._serviceTypes.keySet()) {
            status.serviceTypeAdded(new ServiceEventImpl(this, type, "", (ServiceInfo) null));
        }
        startTypeResolver();
    }

    public void removeServiceTypeListener(ServiceTypeListener listener) {
        this._typeListeners.remove(new ListenerStatus.ServiceTypeListenerStatus(listener, false));
    }

    public void addServiceListener(String type, ServiceListener listener) {
        addServiceListener(type, listener, false);
    }

    private void addServiceListener(String type, ServiceListener listener, boolean synch) {
        ListenerStatus.ServiceListenerStatus status = new ListenerStatus.ServiceListenerStatus(listener, synch);
        String loType = type.toLowerCase();
        List<ListenerStatus.ServiceListenerStatus> list = (List) this._serviceListeners.get(loType);
        if (list == null) {
            if (this._serviceListeners.putIfAbsent(loType, new LinkedList()) == null && this._serviceCollectors.putIfAbsent(loType, new ServiceCollector(type)) == null) {
                addServiceListener(loType, (ServiceListener) this._serviceCollectors.get(loType), true);
            }
            list = (List) this._serviceListeners.get(loType);
        }
        if (list != null) {
            synchronized (list) {
                if (!list.contains(status)) {
                    list.add(status);
                }
            }
        }
        List<ServiceEvent> serviceEvents = new ArrayList<>();
        Iterator<DNSEntry> it = getCache().allValues().iterator();
        while (it.hasNext()) {
            DNSRecord record = (DNSRecord) it.next();
            if (record != null && record.getRecordType() == DNSRecordType.TYPE_SRV && record.getKey().endsWith(loType)) {
                serviceEvents.add(new ServiceEventImpl(this, record.getType(), toUnqualifiedName(record.getType(), record.getName()), record.getServiceInfo()));
            }
        }
        for (ServiceEvent serviceEvent : serviceEvents) {
            status.serviceAdded(serviceEvent);
        }
        startServiceResolver(type);
    }

    public void removeServiceListener(String type, ServiceListener listener) {
        String loType = type.toLowerCase();
        List<ListenerStatus.ServiceListenerStatus> list = (List) this._serviceListeners.get(loType);
        if (list != null) {
            synchronized (list) {
                list.remove(new ListenerStatus.ServiceListenerStatus(listener, false));
                if (list.isEmpty()) {
                    this._serviceListeners.remove(loType, list);
                }
            }
        }
    }

    public void registerService(ServiceInfo infoAbstract) throws IOException {
        if (isClosing() || isClosed()) {
            throw new IllegalStateException("This DNS is closed.");
        }
        ServiceInfoImpl info = (ServiceInfoImpl) infoAbstract;
        if (info.getDns() != null) {
            if (info.getDns() != this) {
                throw new IllegalStateException("A service information can only be registered with a single instamce of JmDNS.");
            } else if (this._services.get(info.getKey()) != null) {
                throw new IllegalStateException("A service information can only be registered once.");
            }
        }
        info.setDns(this);
        registerServiceType(info.getTypeWithSubtype());
        info.recoverState();
        info.setServer(this._localHost.getName());
        info.addAddress(this._localHost.getInet4Address());
        info.addAddress(this._localHost.getInet6Address());
        waitForAnnounced(DNSConstants.SERVICE_INFO_TIMEOUT);
        makeServiceNameUnique(info);
        while (this._services.putIfAbsent(info.getKey(), info) != null) {
            makeServiceNameUnique(info);
        }
        startProber();
        info.waitForAnnounced(DNSConstants.SERVICE_INFO_TIMEOUT);
        logger.debug("registerService() JmDNS registered service as {}", (Object) info);
    }

    public void unregisterService(ServiceInfo infoAbstract) {
        ServiceInfoImpl info = (ServiceInfoImpl) this._services.get(infoAbstract.getKey());
        if (info != null) {
            info.cancelState();
            startCanceler();
            info.waitForCanceled(DNSConstants.CLOSE_TIMEOUT);
            this._services.remove(info.getKey(), info);
            logger.debug("unregisterService() JmDNS {} unregistered service as {}", (Object) getName(), (Object) info);
            return;
        }
        logger.warn("{} removing unregistered service info: {}", (Object) getName(), (Object) infoAbstract.getKey());
    }

    public void unregisterAllServices() {
        logger.debug("unregisterAllServices()");
        for (ServiceInfo info : this._services.values()) {
            if (info != null) {
                logger.debug("Cancelling service info: {}", (Object) info);
                ((ServiceInfoImpl) info).cancelState();
            }
        }
        startCanceler();
        for (Map.Entry<String, ServiceInfo> entry : this._services.entrySet()) {
            ServiceInfo info2 = entry.getValue();
            if (info2 != null) {
                logger.debug("Wait for service info cancel: {}", (Object) info2);
                ((ServiceInfoImpl) info2).waitForCanceled(DNSConstants.CLOSE_TIMEOUT);
                this._services.remove(entry.getKey(), info2);
            }
        }
    }

    public boolean registerServiceType(String type) {
        String str;
        ServiceTypeEntry subtypes;
        boolean typeAdded = false;
        Map<ServiceInfo.Fields, String> map = ServiceInfoImpl.decodeQualifiedNameMapForType(type);
        String domain = map.get(ServiceInfo.Fields.Domain);
        String protocol = map.get(ServiceInfo.Fields.Protocol);
        String application = map.get(ServiceInfo.Fields.Application);
        String subtype = map.get(ServiceInfo.Fields.Subtype);
        String name = (application.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + application + "." : "") + (protocol.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + protocol + "." : "") + domain + ".";
        String loname = name.toLowerCase();
        Logger logger2 = logger;
        Object[] objArr = new Object[5];
        objArr[0] = getName();
        objArr[1] = type;
        objArr[2] = name;
        objArr[3] = subtype.length() > 0 ? " subtype: " : "";
        if (subtype.length() > 0) {
            str = subtype;
        } else {
            str = "";
        }
        objArr[4] = str;
        logger2.debug("{} registering service type: {} as: {}{}{}", objArr);
        if (!this._serviceTypes.containsKey(loname) && !application.toLowerCase().equals("dns-sd") && !domain.toLowerCase().endsWith("in-addr.arpa") && !domain.toLowerCase().endsWith("ip6.arpa")) {
            typeAdded = this._serviceTypes.putIfAbsent(loname, new ServiceTypeEntry(name)) == null;
            if (typeAdded) {
                ListenerStatus.ServiceTypeListenerStatus[] list = (ListenerStatus.ServiceTypeListenerStatus[]) this._typeListeners.toArray(new ListenerStatus.ServiceTypeListenerStatus[this._typeListeners.size()]);
                final ServiceEvent event = new ServiceEventImpl(this, name, "", (ServiceInfo) null);
                for (final ListenerStatus.ServiceTypeListenerStatus status : list) {
                    this._executor.submit(new Runnable() {
                        public void run() {
                            status.serviceTypeAdded(event);
                        }
                    });
                }
            }
        }
        if (subtype.length() > 0 && (subtypes = (ServiceTypeEntry) this._serviceTypes.get(loname)) != null && !subtypes.contains(subtype)) {
            synchronized (subtypes) {
                if (!subtypes.contains(subtype)) {
                    typeAdded = true;
                    subtypes.add(subtype);
                    ListenerStatus.ServiceTypeListenerStatus[] list2 = (ListenerStatus.ServiceTypeListenerStatus[]) this._typeListeners.toArray(new ListenerStatus.ServiceTypeListenerStatus[this._typeListeners.size()]);
                    final ServiceEvent event2 = new ServiceEventImpl(this, EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + subtype + "._sub." + name, "", (ServiceInfo) null);
                    for (final ListenerStatus.ServiceTypeListenerStatus status2 : list2) {
                        this._executor.submit(new Runnable() {
                            public void run() {
                                status2.subTypeForServiceTypeAdded(event2);
                            }
                        });
                    }
                }
            }
        }
        return typeAdded;
    }

    private boolean makeServiceNameUnique(ServiceInfoImpl info) {
        boolean collision;
        String originalQualifiedName = info.getKey();
        long now = System.currentTimeMillis();
        do {
            collision = false;
            Iterator<? extends DNSEntry> it = getCache().getDNSEntryList(info.getKey()).iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                DNSEntry dnsEntry = (DNSEntry) it.next();
                if (DNSRecordType.TYPE_SRV.equals(dnsEntry.getRecordType()) && !dnsEntry.isExpired(now)) {
                    DNSRecord.Service s = (DNSRecord.Service) dnsEntry;
                    if (s.getPort() != info.getPort() || !s.getServer().equals(this._localHost.getName())) {
                        logger.debug("makeServiceNameUnique() JmDNS.makeServiceNameUnique srv collision:{} s.server={} {} equals:{}", dnsEntry, s.getServer(), this._localHost.getName(), Boolean.valueOf(s.getServer().equals(this._localHost.getName())));
                        info.setName(NameRegister.Factory.getRegistry().incrementName(this._localHost.getInetAddress(), info.getName(), NameRegister.NameType.SERVICE));
                        collision = true;
                    }
                }
            }
            ServiceInfo selfService = (ServiceInfo) this._services.get(info.getKey());
            if (!(selfService == null || selfService == info)) {
                info.setName(NameRegister.Factory.getRegistry().incrementName(this._localHost.getInetAddress(), info.getName(), NameRegister.NameType.SERVICE));
                collision = true;
                continue;
            }
        } while (collision);
        return !originalQualifiedName.equals(info.getKey());
    }

    public void addListener(DNSListener listener, DNSQuestion question) {
        long now = System.currentTimeMillis();
        this._listeners.add(listener);
        if (question != null) {
            for (DNSEntry dnsEntry : getCache().getDNSEntryList(question.getName().toLowerCase())) {
                if (question.answeredBy(dnsEntry) && !dnsEntry.isExpired(now)) {
                    listener.updateRecord(getCache(), now, dnsEntry);
                }
            }
        }
    }

    public void removeListener(DNSListener listener) {
        this._listeners.remove(listener);
    }

    public void renewServiceCollector(String type) {
        if (this._serviceCollectors.containsKey(type.toLowerCase())) {
            startServiceResolver(type);
        }
    }

    /* JADX WARNING: Code restructure failed: missing block: B:15:0x0039, code lost:
        if (javax.jmdns.impl.constants.DNSRecordType.TYPE_PTR.equals(r20.getRecordType()) != false) goto L_0x0051;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:17:0x0045, code lost:
        if (javax.jmdns.impl.constants.DNSRecordType.TYPE_SRV.equals(r20.getRecordType()) == false) goto L_?;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:19:0x004f, code lost:
        if (javax.jmdns.impl.JmDNSImpl.Operation.Remove.equals(r21) == false) goto L_?;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:20:0x0051, code lost:
        r3 = r20.getServiceEvent(r17);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:21:0x005d, code lost:
        if (r3.getInfo() == null) goto L_0x0069;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:23:0x0067, code lost:
        if (r3.getInfo().hasData() != false) goto L_0x0090;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:24:0x0069, code lost:
        r5 = getServiceInfoFromCache(r3.getType(), r3.getName(), "", false);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:25:0x007e, code lost:
        if (r5.hasData() == false) goto L_0x0090;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:26:0x0080, code lost:
        r3 = new javax.jmdns.impl.ServiceEventImpl(r17, r3.getType(), r3.getName(), r5);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:27:0x0090, code lost:
        r6 = (java.util.List) r17._serviceListeners.get(r3.getType().toLowerCase());
     */
    /* JADX WARNING: Code restructure failed: missing block: B:28:0x00a2, code lost:
        if (r6 == null) goto L_0x00db;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:29:0x00a4, code lost:
        monitor-enter(r6);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:31:?, code lost:
        r11 = new java.util.ArrayList<>(r6);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:32:0x00aa, code lost:
        monitor-exit(r6);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:33:0x00ab, code lost:
        logger.trace("{}.updating record for event: {} list {} operation: {}", getName(), r3, r11, r21);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:34:0x00c9, code lost:
        if (r11.isEmpty() != false) goto L_?;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:35:0x00cb, code lost:
        r10 = r3;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:36:0x00d4, code lost:
        switch(r21) {
            case javax.jmdns.impl.JmDNSImpl.Operation.Add :javax.jmdns.impl.JmDNSImpl$Operation: goto L_0x00e0;
            case javax.jmdns.impl.JmDNSImpl.Operation.Remove :javax.jmdns.impl.JmDNSImpl$Operation: goto L_0x0109;
            default: goto L_0x00d7;
        };
     */
    /* JADX WARNING: Code restructure failed: missing block: B:41:0x00db, code lost:
        r11 = java.util.Collections.emptyList();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:42:0x00e0, code lost:
        r12 = r11.iterator();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:44:0x00e8, code lost:
        if (r12.hasNext() == false) goto L_0x00d7;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:45:0x00ea, code lost:
        r7 = r12.next();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:46:0x00f4, code lost:
        if (r7.isSynchronous() == false) goto L_0x00fa;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:47:0x00f6, code lost:
        r7.serviceAdded(r10);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:48:0x00fa, code lost:
        r17._executor.submit(new javax.jmdns.impl.JmDNSImpl.AnonymousClass4(r17));
     */
    /* JADX WARNING: Code restructure failed: missing block: B:49:0x0109, code lost:
        r12 = r11.iterator();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:51:0x0111, code lost:
        if (r12.hasNext() == false) goto L_0x00d7;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:52:0x0113, code lost:
        r7 = r12.next();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:53:0x011d, code lost:
        if (r7.isSynchronous() == false) goto L_0x0123;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:54:0x011f, code lost:
        r7.serviceRemoved(r10);
     */
    /* JADX WARNING: Code restructure failed: missing block: B:55:0x0123, code lost:
        r17._executor.submit(new javax.jmdns.impl.JmDNSImpl.AnonymousClass5(r17));
     */
    /* JADX WARNING: Code restructure failed: missing block: B:6:0x0010, code lost:
        r12 = r9.iterator();
     */
    /* JADX WARNING: Code restructure failed: missing block: B:70:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:71:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:72:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:73:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:74:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:75:?, code lost:
        return;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:8:0x0018, code lost:
        if (r12.hasNext() == false) goto L_0x002f;
     */
    /* JADX WARNING: Code restructure failed: missing block: B:9:0x001a, code lost:
        ((javax.jmdns.impl.DNSListener) r12.next()).updateRecord(getCache(), r18, r20);
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void updateRecord(long r18, javax.jmdns.impl.DNSRecord r20, javax.jmdns.impl.JmDNSImpl.Operation r21) {
        /*
            r17 = this;
            r8 = 0
            r0 = r17
            java.util.List<javax.jmdns.impl.DNSListener> r13 = r0._listeners
            monitor-enter(r13)
            java.util.ArrayList r9 = new java.util.ArrayList     // Catch:{ all -> 0x002c }
            r0 = r17
            java.util.List<javax.jmdns.impl.DNSListener> r12 = r0._listeners     // Catch:{ all -> 0x002c }
            r9.<init>(r12)     // Catch:{ all -> 0x002c }
            monitor-exit(r13)     // Catch:{ all -> 0x0132 }
            java.util.Iterator r12 = r9.iterator()
        L_0x0014:
            boolean r13 = r12.hasNext()
            if (r13 == 0) goto L_0x002f
            java.lang.Object r7 = r12.next()
            javax.jmdns.impl.DNSListener r7 = (javax.jmdns.impl.DNSListener) r7
            javax.jmdns.impl.DNSCache r13 = r17.getCache()
            r0 = r18
            r2 = r20
            r7.updateRecord(r13, r0, r2)
            goto L_0x0014
        L_0x002c:
            r12 = move-exception
        L_0x002d:
            monitor-exit(r13)     // Catch:{ all -> 0x002c }
            throw r12
        L_0x002f:
            javax.jmdns.impl.constants.DNSRecordType r12 = javax.jmdns.impl.constants.DNSRecordType.TYPE_PTR
            javax.jmdns.impl.constants.DNSRecordType r13 = r20.getRecordType()
            boolean r12 = r12.equals(r13)
            if (r12 != 0) goto L_0x0051
            javax.jmdns.impl.constants.DNSRecordType r12 = javax.jmdns.impl.constants.DNSRecordType.TYPE_SRV
            javax.jmdns.impl.constants.DNSRecordType r13 = r20.getRecordType()
            boolean r12 = r12.equals(r13)
            if (r12 == 0) goto L_0x00d7
            javax.jmdns.impl.JmDNSImpl$Operation r12 = javax.jmdns.impl.JmDNSImpl.Operation.Remove
            r0 = r21
            boolean r12 = r12.equals(r0)
            if (r12 == 0) goto L_0x00d7
        L_0x0051:
            r0 = r20
            r1 = r17
            javax.jmdns.ServiceEvent r3 = r0.getServiceEvent(r1)
            javax.jmdns.ServiceInfo r12 = r3.getInfo()
            if (r12 == 0) goto L_0x0069
            javax.jmdns.ServiceInfo r12 = r3.getInfo()
            boolean r12 = r12.hasData()
            if (r12 != 0) goto L_0x0090
        L_0x0069:
            java.lang.String r12 = r3.getType()
            java.lang.String r13 = r3.getName()
            java.lang.String r14 = ""
            r15 = 0
            r0 = r17
            javax.jmdns.impl.ServiceInfoImpl r5 = r0.getServiceInfoFromCache(r12, r13, r14, r15)
            boolean r12 = r5.hasData()
            if (r12 == 0) goto L_0x0090
            javax.jmdns.impl.ServiceEventImpl r4 = new javax.jmdns.impl.ServiceEventImpl
            java.lang.String r12 = r3.getType()
            java.lang.String r13 = r3.getName()
            r0 = r17
            r4.<init>(r0, r12, r13, r5)
            r3 = r4
        L_0x0090:
            r0 = r17
            java.util.concurrent.ConcurrentMap<java.lang.String, java.util.List<javax.jmdns.impl.ListenerStatus$ServiceListenerStatus>> r12 = r0._serviceListeners
            java.lang.String r13 = r3.getType()
            java.lang.String r13 = r13.toLowerCase()
            java.lang.Object r6 = r12.get(r13)
            java.util.List r6 = (java.util.List) r6
            if (r6 == 0) goto L_0x00db
            monitor-enter(r6)
            java.util.ArrayList r11 = new java.util.ArrayList     // Catch:{ all -> 0x00d8 }
            r11.<init>(r6)     // Catch:{ all -> 0x00d8 }
            monitor-exit(r6)     // Catch:{ all -> 0x00d8 }
        L_0x00ab:
            org.slf4j.Logger r12 = logger
            java.lang.String r13 = "{}.updating record for event: {} list {} operation: {}"
            r14 = 4
            java.lang.Object[] r14 = new java.lang.Object[r14]
            r15 = 0
            java.lang.String r16 = r17.getName()
            r14[r15] = r16
            r15 = 1
            r14[r15] = r3
            r15 = 2
            r14[r15] = r11
            r15 = 3
            r14[r15] = r21
            r12.trace((java.lang.String) r13, (java.lang.Object[]) r14)
            boolean r12 = r11.isEmpty()
            if (r12 != 0) goto L_0x00d7
            r10 = r3
            int[] r12 = javax.jmdns.impl.JmDNSImpl.AnonymousClass7.$SwitchMap$javax$jmdns$impl$JmDNSImpl$Operation
            int r13 = r21.ordinal()
            r12 = r12[r13]
            switch(r12) {
                case 1: goto L_0x00e0;
                case 2: goto L_0x0109;
                default: goto L_0x00d7;
            }
        L_0x00d7:
            return
        L_0x00d8:
            r12 = move-exception
            monitor-exit(r6)     // Catch:{ all -> 0x00d8 }
            throw r12
        L_0x00db:
            java.util.List r11 = java.util.Collections.emptyList()
            goto L_0x00ab
        L_0x00e0:
            java.util.Iterator r12 = r11.iterator()
        L_0x00e4:
            boolean r13 = r12.hasNext()
            if (r13 == 0) goto L_0x00d7
            java.lang.Object r7 = r12.next()
            javax.jmdns.impl.ListenerStatus$ServiceListenerStatus r7 = (javax.jmdns.impl.ListenerStatus.ServiceListenerStatus) r7
            boolean r13 = r7.isSynchronous()
            if (r13 == 0) goto L_0x00fa
            r7.serviceAdded(r10)
            goto L_0x00e4
        L_0x00fa:
            r0 = r17
            java.util.concurrent.ExecutorService r13 = r0._executor
            javax.jmdns.impl.JmDNSImpl$4 r14 = new javax.jmdns.impl.JmDNSImpl$4
            r0 = r17
            r14.<init>(r7, r10)
            r13.submit(r14)
            goto L_0x00e4
        L_0x0109:
            java.util.Iterator r12 = r11.iterator()
        L_0x010d:
            boolean r13 = r12.hasNext()
            if (r13 == 0) goto L_0x00d7
            java.lang.Object r7 = r12.next()
            javax.jmdns.impl.ListenerStatus$ServiceListenerStatus r7 = (javax.jmdns.impl.ListenerStatus.ServiceListenerStatus) r7
            boolean r13 = r7.isSynchronous()
            if (r13 == 0) goto L_0x0123
            r7.serviceRemoved(r10)
            goto L_0x010d
        L_0x0123:
            r0 = r17
            java.util.concurrent.ExecutorService r13 = r0._executor
            javax.jmdns.impl.JmDNSImpl$5 r14 = new javax.jmdns.impl.JmDNSImpl$5
            r0 = r17
            r14.<init>(r7, r10)
            r13.submit(r14)
            goto L_0x010d
        L_0x0132:
            r12 = move-exception
            r8 = r9
            goto L_0x002d
        */
        throw new UnsupportedOperationException("Method not decompiled: javax.jmdns.impl.JmDNSImpl.updateRecord(long, javax.jmdns.impl.DNSRecord, javax.jmdns.impl.JmDNSImpl$Operation):void");
    }

    /* access modifiers changed from: package-private */
    public void handleRecord(DNSRecord record, long now) {
        DNSRecord newRecord = record;
        Operation cacheOperation = Operation.Noop;
        boolean expired = newRecord.isExpired(now);
        logger.debug("{} handle response: {}", (Object) getName(), (Object) newRecord);
        if (!newRecord.isServicesDiscoveryMetaQuery() && !newRecord.isDomainDiscoveryQuery()) {
            boolean unique = newRecord.isUnique();
            DNSRecord cachedRecord = (DNSRecord) getCache().getDNSEntry(newRecord);
            logger.debug("{} handle response cached record: {}", (Object) getName(), (Object) cachedRecord);
            if (unique) {
                for (DNSEntry entry : getCache().getDNSEntryList(newRecord.getKey())) {
                    if (newRecord.getRecordType().equals(entry.getRecordType()) && newRecord.getRecordClass().equals(entry.getRecordClass()) && entry != cachedRecord) {
                        logger.trace("setWillExpireSoon() on: {}", (Object) entry);
                        ((DNSRecord) entry).setWillExpireSoon(now);
                    }
                }
            }
            if (cachedRecord != null) {
                if (expired) {
                    if (newRecord.getTTL() == 0) {
                        cacheOperation = Operation.Noop;
                        logger.trace("Record is expired - setWillExpireSoon() on:\n\t{}", (Object) cachedRecord);
                        cachedRecord.setWillExpireSoon(now);
                    } else {
                        cacheOperation = Operation.Remove;
                        logger.trace("Record is expired - removeDNSEntry() on:\n\t{}", (Object) cachedRecord);
                        getCache().removeDNSEntry(cachedRecord);
                    }
                } else if (newRecord.sameValue(cachedRecord) && (newRecord.sameSubtype(cachedRecord) || newRecord.getSubtype().length() <= 0)) {
                    cachedRecord.resetTTL(newRecord);
                    newRecord = cachedRecord;
                } else if (newRecord.isSingleValued()) {
                    cacheOperation = Operation.Update;
                    logger.trace("Record (singleValued) has changed - replaceDNSEntry() on:\n\t{}\n\t{}", (Object) newRecord, (Object) cachedRecord);
                    getCache().replaceDNSEntry(newRecord, cachedRecord);
                } else {
                    cacheOperation = Operation.Add;
                    logger.trace("Record (multiValue) has changed - addDNSEntry on:\n\t{}", (Object) newRecord);
                    getCache().addDNSEntry(newRecord);
                }
            } else if (!expired) {
                cacheOperation = Operation.Add;
                logger.trace("Record not cached - addDNSEntry on:\n\t{}", (Object) newRecord);
                getCache().addDNSEntry(newRecord);
            }
        }
        if (newRecord.getRecordType() == DNSRecordType.TYPE_PTR) {
            if (newRecord.isServicesDiscoveryMetaQuery()) {
                if (!expired) {
                    boolean typeAdded = registerServiceType(((DNSRecord.Pointer) newRecord).getAlias());
                    return;
                }
                return;
            } else if ((false || registerServiceType(newRecord.getName())) && cacheOperation == Operation.Noop) {
                cacheOperation = Operation.RegisterServiceType;
            }
        }
        if (cacheOperation != Operation.Noop) {
            updateRecord(now, newRecord, cacheOperation);
        }
    }

    /* access modifiers changed from: package-private */
    public void handleResponse(DNSIncoming msg) throws IOException {
        long now = System.currentTimeMillis();
        boolean hostConflictDetected = false;
        boolean serviceConflictDetected = false;
        for (DNSRecord newRecord : aRecordsLast(msg.getAllAnswers())) {
            handleRecord(newRecord, now);
            if (DNSRecordType.TYPE_A.equals(newRecord.getRecordType()) || DNSRecordType.TYPE_AAAA.equals(newRecord.getRecordType())) {
                hostConflictDetected |= newRecord.handleResponse(this);
            } else {
                serviceConflictDetected |= newRecord.handleResponse(this);
            }
        }
        if (hostConflictDetected || serviceConflictDetected) {
            startProber();
        }
    }

    private List<DNSRecord> aRecordsLast(List<DNSRecord> allAnswers) {
        ArrayList<DNSRecord> ret = new ArrayList<>(allAnswers.size());
        ArrayList<DNSRecord> arecords = new ArrayList<>();
        for (DNSRecord answer : allAnswers) {
            if (answer.getRecordType().equals(DNSRecordType.TYPE_A) || answer.getRecordType().equals(DNSRecordType.TYPE_AAAA)) {
                arecords.add(answer);
            } else {
                ret.add(answer);
            }
        }
        ret.addAll(arecords);
        return ret;
    }

    /* JADX INFO: finally extract failed */
    /* access modifiers changed from: package-private */
    public void handleQuery(DNSIncoming in, InetAddress addr, int port) throws IOException {
        logger.debug("{} handle query: {}", (Object) getName(), (Object) in);
        boolean conflictDetected = false;
        long expirationTime = System.currentTimeMillis() + 120;
        for (DNSRecord answer : in.getAllAnswers()) {
            conflictDetected |= answer.handleQuery(this, expirationTime);
        }
        ioLock();
        try {
            if (this._plannedAnswer != null) {
                this._plannedAnswer.append(in);
            } else {
                DNSIncoming plannedAnswer = in.clone();
                if (in.isTruncated()) {
                    this._plannedAnswer = plannedAnswer;
                }
                startResponder(plannedAnswer, addr, port);
            }
            ioUnlock();
            long now = System.currentTimeMillis();
            for (DNSRecord answer2 : in.getAnswers()) {
                handleRecord(answer2, now);
            }
            if (conflictDetected) {
                startProber();
            }
        } catch (Throwable th) {
            ioUnlock();
            throw th;
        }
    }

    public void respondToQuery(DNSIncoming in) {
        ioLock();
        try {
            if (this._plannedAnswer == in) {
                this._plannedAnswer = null;
            }
        } finally {
            ioUnlock();
        }
    }

    public DNSOutgoing addAnswer(DNSIncoming in, InetAddress addr, int port, DNSOutgoing out, DNSRecord rec) throws IOException {
        DNSOutgoing newOut = out;
        if (newOut == null) {
            newOut = new DNSOutgoing(33792, false, in.getSenderUDPPayload());
        }
        try {
            newOut.addAnswer(in, rec);
            return newOut;
        } catch (IOException e) {
            newOut.setFlags(newOut.getFlags() | 512);
            newOut.setId(in.getId());
            send(newOut);
            DNSOutgoing newOut2 = new DNSOutgoing(33792, false, in.getSenderUDPPayload());
            newOut2.addAnswer(in, rec);
            return newOut2;
        }
    }

    public void send(DNSOutgoing out) throws IOException {
        InetAddress addr;
        int port;
        if (!out.isEmpty()) {
            if (out.getDestination() != null) {
                addr = out.getDestination().getAddress();
                port = out.getDestination().getPort();
            } else {
                addr = this._group;
                port = DNSConstants.MDNS_PORT;
            }
            byte[] message = out.data();
            DatagramPacket packet = new DatagramPacket(message, message.length, addr, port);
            if (logger.isTraceEnabled()) {
                try {
                    DNSIncoming msg = new DNSIncoming(packet);
                    if (logger.isTraceEnabled()) {
                        logger.trace("send({}) JmDNS out:{}", (Object) getName(), (Object) msg.print(true));
                    }
                } catch (IOException e) {
                    logger.debug(getClass().toString(), (Object) ".send(" + getName() + ") - JmDNS can not parse what it sends!!!", (Object) e);
                }
            }
            MulticastSocket ms = this._socket;
            if (ms != null && !ms.isClosed()) {
                ms.send(packet);
            }
        }
    }

    public void purgeTimer() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).purgeTimer();
    }

    public void purgeStateTimer() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).purgeStateTimer();
    }

    public void cancelTimer() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).cancelTimer();
    }

    public void cancelStateTimer() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).cancelStateTimer();
    }

    public void startProber() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startProber();
    }

    public void startAnnouncer() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startAnnouncer();
    }

    public void startRenewer() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startRenewer();
    }

    public void startCanceler() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startCanceler();
    }

    public void startReaper() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startReaper();
    }

    public void startServiceInfoResolver(ServiceInfoImpl info) {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startServiceInfoResolver(info);
    }

    public void startTypeResolver() {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startTypeResolver();
    }

    public void startServiceResolver(String type) {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startServiceResolver(type);
    }

    public void startResponder(DNSIncoming in, InetAddress addr, int port) {
        DNSTaskStarter.Factory.getInstance().getStarter(getDns()).startResponder(in, addr, port);
    }

    protected class Shutdown implements Runnable {
        protected Shutdown() {
        }

        public void run() {
            try {
                JmDNSImpl.this._shutdown = null;
                JmDNSImpl.this.close();
            } catch (Throwable exception) {
                System.err.println("Error while shuting down. " + exception);
            }
        }
    }

    public void recover() {
        logger.debug("{}.recover()", (Object) getName());
        if (!isClosing() && !isClosed() && !isCanceling() && !isCanceled()) {
            synchronized (this._recoverLock) {
                if (cancelState()) {
                    String newThreadName = getName() + ".recover()";
                    logger.debug("{} thread {}", (Object) newThreadName, (Object) Thread.currentThread().getName());
                    new Thread(newThreadName) {
                        public void run() {
                            JmDNSImpl.this.__recover();
                        }
                    }.start();
                }
            }
        }
    }

    /* access modifiers changed from: package-private */
    public void __recover() {
        logger.debug("{}.recover() Cleanning up", (Object) getName());
        logger.warn("RECOVERING");
        purgeTimer();
        Collection<ServiceInfo> oldServiceInfos = new ArrayList<>(getServices().values());
        unregisterAllServices();
        disposeServiceCollectors();
        waitForCanceled(DNSConstants.CLOSE_TIMEOUT);
        purgeStateTimer();
        closeMulticastSocket();
        getCache().clear();
        logger.debug("{}.recover() All is clean", (Object) getName());
        if (isCanceled()) {
            Iterator<ServiceInfo> it = oldServiceInfos.iterator();
            while (it.hasNext()) {
                ((ServiceInfoImpl) it.next()).recoverState();
            }
            recoverState();
            try {
                openMulticastSocket(getLocalHost());
                start(oldServiceInfos);
            } catch (Exception exception) {
                logger.warn(getName() + ".recover() Start services exception ", (Throwable) exception);
            }
            logger.warn("{}.recover() We are back!", (Object) getName());
            return;
        }
        logger.warn("{}.recover() Could not recover we are Down!", (Object) getName());
        if (getDelegate() != null) {
            getDelegate().cannotRecoverFromIOError(getDns(), oldServiceInfos);
        }
    }

    public void cleanCache() {
        getCache().logCachedContent();
        long now = System.currentTimeMillis();
        Set<String> staleServiceTypesForRefresh = new HashSet<>();
        for (DNSEntry entry : getCache().allValues()) {
            try {
                DNSRecord record = (DNSRecord) entry;
                if (record.isExpired(now)) {
                    updateRecord(now, record, Operation.Remove);
                    logger.trace("Removing DNSEntry from cache: {}", (Object) entry);
                    getCache().removeDNSEntry(record);
                } else if (record.isStaleAndShouldBeRefreshed(now)) {
                    record.incrementRefreshPercentage();
                    String type = record.getServiceInfo().getType().toLowerCase();
                    if (staleServiceTypesForRefresh.add(type)) {
                        renewServiceCollector(type);
                    }
                }
            } catch (Exception exception) {
                logger.warn(getName() + ".Error while reaping records: " + entry, (Throwable) exception);
                logger.warn(toString());
            }
        }
    }

    public void close() {
        if (!isClosing()) {
            logger.debug("Cancelling JmDNS: {}", (Object) this);
            if (cancelState()) {
                logger.debug("Canceling the timer");
                cancelTimer();
                unregisterAllServices();
                disposeServiceCollectors();
                if (logger.isDebugEnabled()) {
                    logger.debug("Wait for JmDNS cancel: " + this);
                }
                waitForCanceled(1000);
                logger.debug("Canceling the state timer");
                cancelStateTimer();
                this._executor.shutdown();
                closeMulticastSocket();
                if (this._shutdown != null) {
                    Runtime.getRuntime().removeShutdownHook(this._shutdown);
                }
                DNSTaskStarter.Factory.getInstance().disposeStarter(getDns());
                logger.debug("JmDNS closed.");
            }
            advanceState((DNSTask) null);
        }
    }

    @Deprecated
    public void printServices() {
        System.err.println(toString());
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(2048);
        sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        sb.append("\t---- Local Host -----");
        sb.append("\n\t");
        sb.append(this._localHost);
        sb.append("\n\t---- Services -----");
        for (Map.Entry<String, ServiceInfo> entry : this._services.entrySet()) {
            sb.append("\n\t\tService: ");
            sb.append(entry.getKey());
            sb.append(": ");
            sb.append(entry.getValue());
        }
        sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        sb.append("\t---- Types ----");
        for (ServiceTypeEntry subtypes : this._serviceTypes.values()) {
            sb.append("\n\t\tType: ");
            sb.append(subtypes.getType());
            sb.append(": ");
            sb.append(subtypes.isEmpty() ? "no subtypes" : subtypes);
        }
        sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        sb.append(this._cache.toString());
        sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        sb.append("\t---- Service Collectors ----");
        for (Map.Entry<String, ServiceCollector> entry2 : this._serviceCollectors.entrySet()) {
            sb.append("\n\t\tService Collector: ");
            sb.append(entry2.getKey());
            sb.append(": ");
            sb.append(entry2.getValue());
        }
        sb.append(IOUtils.LINE_SEPARATOR_UNIX);
        sb.append("\t---- Service Listeners ----");
        for (Map.Entry<String, List<ListenerStatus.ServiceListenerStatus>> entry3 : this._serviceListeners.entrySet()) {
            sb.append("\n\t\tService Listener: ");
            sb.append(entry3.getKey());
            sb.append(": ");
            sb.append(entry3.getValue());
        }
        return sb.toString();
    }

    public ServiceInfo[] list(String type) {
        return list(type, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public ServiceInfo[] list(String type, long timeout) {
        cleanCache();
        String loType = type.toLowerCase();
        if (isCanceling() || isCanceled()) {
            return new ServiceInfo[0];
        }
        ServiceCollector collector = (ServiceCollector) this._serviceCollectors.get(loType);
        if (collector == null) {
            boolean newCollectorCreated = this._serviceCollectors.putIfAbsent(loType, new ServiceCollector(type)) == null;
            collector = (ServiceCollector) this._serviceCollectors.get(loType);
            if (newCollectorCreated) {
                addServiceListener(type, collector, true);
            }
        }
        logger.debug("{}-collector: {}", (Object) getName(), (Object) collector);
        if (collector != null) {
            return collector.list(timeout);
        }
        return new ServiceInfo[0];
    }

    public Map<String, ServiceInfo[]> listBySubtype(String type) {
        return listBySubtype(type, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public Map<String, ServiceInfo[]> listBySubtype(String type, long timeout) {
        Map<String, List<ServiceInfo>> map = new HashMap<>(5);
        for (ServiceInfo info : list(type, timeout)) {
            String subtype = info.getSubtype().toLowerCase();
            if (!map.containsKey(subtype)) {
                map.put(subtype, new ArrayList(10));
            }
            map.get(subtype).add(info);
        }
        Map<String, ServiceInfo[]> result = new HashMap<>(map.size());
        for (Map.Entry<String, List<ServiceInfo>> entry : map.entrySet()) {
            List<ServiceInfo> infoForSubType = entry.getValue();
            result.put(entry.getKey(), infoForSubType.toArray(new ServiceInfo[infoForSubType.size()]));
        }
        return result;
    }

    private void disposeServiceCollectors() {
        logger.debug("disposeServiceCollectors()");
        for (Map.Entry<String, ServiceCollector> entry : this._serviceCollectors.entrySet()) {
            ServiceCollector collector = entry.getValue();
            if (collector != null) {
                String type = entry.getKey();
                removeServiceListener(type, collector);
                this._serviceCollectors.remove(type, collector);
            }
        }
    }

    private static class ServiceCollector implements ServiceListener {
        private final ConcurrentMap<String, ServiceEvent> _events = new ConcurrentHashMap();
        private final ConcurrentMap<String, ServiceInfo> _infos = new ConcurrentHashMap();
        private volatile boolean _needToWaitForInfos;
        private final String _type;

        public ServiceCollector(String type) {
            this._type = type;
            this._needToWaitForInfos = true;
        }

        public void serviceAdded(ServiceEvent event) {
            synchronized (this) {
                ServiceInfo info = event.getInfo();
                if (info == null || !info.hasData()) {
                    ServiceInfo info2 = ((JmDNSImpl) event.getDNS()).resolveServiceInfo(event.getType(), event.getName(), info != null ? info.getSubtype() : "", true);
                    if (info2 != null) {
                        this._infos.put(event.getName(), info2);
                    } else {
                        this._events.put(event.getName(), event);
                    }
                } else {
                    this._infos.put(event.getName(), info);
                }
            }
        }

        public void serviceRemoved(ServiceEvent event) {
            synchronized (this) {
                this._infos.remove(event.getName());
                this._events.remove(event.getName());
            }
        }

        public void serviceResolved(ServiceEvent event) {
            synchronized (this) {
                this._infos.put(event.getName(), event.getInfo());
                this._events.remove(event.getName());
            }
        }

        public ServiceInfo[] list(long timeout) {
            if (this._infos.isEmpty() || !this._events.isEmpty() || this._needToWaitForInfos) {
                long loops = timeout / 200;
                if (loops < 1) {
                    loops = 1;
                }
                for (int i = 0; ((long) i) < loops; i++) {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                    }
                    if (this._events.isEmpty() && !this._infos.isEmpty() && !this._needToWaitForInfos) {
                        break;
                    }
                }
            }
            this._needToWaitForInfos = false;
            return (ServiceInfo[]) this._infos.values().toArray(new ServiceInfo[this._infos.size()]);
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("\n\tType: ");
            sb.append(this._type);
            if (this._infos.isEmpty()) {
                sb.append("\n\tNo services collected.");
            } else {
                sb.append("\n\tServices");
                for (Map.Entry<String, ServiceInfo> entry : this._infos.entrySet()) {
                    sb.append("\n\t\tService: ");
                    sb.append(entry.getKey());
                    sb.append(": ");
                    sb.append(entry.getValue());
                }
            }
            if (this._events.isEmpty()) {
                sb.append("\n\tNo event queued.");
            } else {
                sb.append("\n\tEvents");
                for (Map.Entry<String, ServiceEvent> entry2 : this._events.entrySet()) {
                    sb.append("\n\t\tEvent: ");
                    sb.append(entry2.getKey());
                    sb.append(": ");
                    sb.append(entry2.getValue());
                }
            }
            return sb.toString();
        }
    }

    static String toUnqualifiedName(String type, String qualifiedName) {
        String loType = type.toLowerCase();
        String loQualifiedName = qualifiedName.toLowerCase();
        if (!loQualifiedName.endsWith(loType) || loQualifiedName.equals(loType)) {
            return qualifiedName;
        }
        return qualifiedName.substring(0, (qualifiedName.length() - type.length()) - 1);
    }

    public Map<String, ServiceInfo> getServices() {
        return this._services;
    }

    public void setLastThrottleIncrement(long lastThrottleIncrement) {
        this._lastThrottleIncrement = lastThrottleIncrement;
    }

    public long getLastThrottleIncrement() {
        return this._lastThrottleIncrement;
    }

    public void setThrottle(int throttle) {
        this._throttle = throttle;
    }

    public int getThrottle() {
        return this._throttle;
    }

    public static Random getRandom() {
        return _random;
    }

    public void ioLock() {
        this._ioLock.lock();
    }

    public void ioUnlock() {
        this._ioLock.unlock();
    }

    public void setPlannedAnswer(DNSIncoming plannedAnswer) {
        this._plannedAnswer = plannedAnswer;
    }

    public DNSIncoming getPlannedAnswer() {
        return this._plannedAnswer;
    }

    /* access modifiers changed from: package-private */
    public void setLocalHost(HostInfo localHost) {
        this._localHost = localHost;
    }

    public Map<String, ServiceTypeEntry> getServiceTypes() {
        return this._serviceTypes;
    }

    public MulticastSocket getSocket() {
        return this._socket;
    }

    public InetAddress getGroup() {
        return this._group;
    }

    public JmDNS.Delegate getDelegate() {
        return this._delegate;
    }

    public JmDNS.Delegate setDelegate(JmDNS.Delegate delegate) {
        JmDNS.Delegate previous = this._delegate;
        this._delegate = delegate;
        return previous;
    }
}
