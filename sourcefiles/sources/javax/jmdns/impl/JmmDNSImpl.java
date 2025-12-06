package javax.jmdns.impl;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.jmdns.JmDNS;
import javax.jmdns.JmmDNS;
import javax.jmdns.NetworkTopologyDiscovery;
import javax.jmdns.NetworkTopologyEvent;
import javax.jmdns.NetworkTopologyListener;
import javax.jmdns.ServiceInfo;
import javax.jmdns.ServiceListener;
import javax.jmdns.ServiceTypeListener;
import javax.jmdns.impl.ServiceInfoImpl;
import javax.jmdns.impl.constants.DNSConstants;
import javax.jmdns.impl.util.NamedThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JmmDNSImpl implements JmmDNS, NetworkTopologyListener, ServiceInfoImpl.Delegate {
    private static Logger logger = LoggerFactory.getLogger(JmmDNSImpl.class.getName());
    private final AtomicBoolean _closed;
    private final AtomicBoolean _isClosing;
    private final ExecutorService _jmDNSExecutor = Executors.newCachedThreadPool(new NamedThreadFactory("JmmDNS"));
    private final ConcurrentMap<InetAddress, JmDNS> _knownMDNS = new ConcurrentHashMap();
    private final ExecutorService _listenerExecutor = Executors.newSingleThreadExecutor(new NamedThreadFactory("JmmDNS Listeners"));
    private final Set<NetworkTopologyListener> _networkListeners = Collections.synchronizedSet(new HashSet());
    private final ConcurrentMap<String, List<ServiceListener>> _serviceListeners = new ConcurrentHashMap();
    private final Set<String> _serviceTypes = Collections.synchronizedSet(new HashSet());
    private final ConcurrentMap<String, ServiceInfo> _services = new ConcurrentHashMap(20);
    private final Timer _timer = new Timer("Multihomed mDNS.Timer", true);
    private final Set<ServiceTypeListener> _typeListeners = Collections.synchronizedSet(new HashSet());

    public JmmDNSImpl() {
        new NetworkChecker(this, NetworkTopologyDiscovery.Factory.getInstance()).start(this._timer);
        this._isClosing = new AtomicBoolean(false);
        this._closed = new AtomicBoolean(false);
    }

    /* JADX INFO: finally extract failed */
    public void close() throws IOException {
        if (this._isClosing.compareAndSet(false, true)) {
            logger.debug("Cancelling JmmDNS: {}", (Object) this);
            this._timer.cancel();
            this._listenerExecutor.shutdown();
            this._jmDNSExecutor.shutdown();
            ExecutorService executor = Executors.newCachedThreadPool(new NamedThreadFactory("JmmDNS.close"));
            try {
                for (final JmDNS mDNS : getDNS()) {
                    executor.submit(new Runnable() {
                        public void run() {
                            try {
                                mDNS.close();
                            } catch (IOException e) {
                            }
                        }
                    });
                }
                executor.shutdown();
                try {
                    executor.awaitTermination(DNSConstants.CLOSE_TIMEOUT, TimeUnit.MILLISECONDS);
                } catch (InterruptedException exception) {
                    logger.warn("Exception ", (Throwable) exception);
                }
                this._knownMDNS.clear();
                this._services.clear();
                this._serviceListeners.clear();
                this._typeListeners.clear();
                this._serviceTypes.clear();
                this._closed.set(true);
                JmmDNS.Factory.close();
            } catch (Throwable th) {
                executor.shutdown();
                throw th;
            }
        }
    }

    public String[] getNames() {
        Set<String> result = new HashSet<>();
        for (JmDNS mDNS : getDNS()) {
            result.add(mDNS.getName());
        }
        return (String[]) result.toArray(new String[result.size()]);
    }

    public String[] getHostNames() {
        Set<String> result = new HashSet<>();
        for (JmDNS mDNS : getDNS()) {
            result.add(mDNS.getHostName());
        }
        return (String[]) result.toArray(new String[result.size()]);
    }

    public InetAddress[] getInetAddresses() throws IOException {
        Set<InetAddress> result = new HashSet<>();
        for (JmDNS mDNS : getDNS()) {
            result.add(mDNS.getInetAddress());
        }
        return (InetAddress[]) result.toArray(new InetAddress[result.size()]);
    }

    public JmDNS[] getDNS() {
        JmDNS[] jmDNSArr;
        synchronized (this._knownMDNS) {
            jmDNSArr = (JmDNS[]) this._knownMDNS.values().toArray(new JmDNS[this._knownMDNS.size()]);
        }
        return jmDNSArr;
    }

    @Deprecated
    public InetAddress[] getInterfaces() throws IOException {
        Set<InetAddress> result = new HashSet<>();
        for (JmDNS mDNS : getDNS()) {
            result.add(mDNS.getInterface());
        }
        return (InetAddress[]) result.toArray(new InetAddress[result.size()]);
    }

    public ServiceInfo[] getServiceInfos(String type, String name) {
        return getServiceInfos(type, name, false, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public ServiceInfo[] getServiceInfos(String type, String name, long timeout) {
        return getServiceInfos(type, name, false, timeout);
    }

    public ServiceInfo[] getServiceInfos(String type, String name, boolean persistent) {
        return getServiceInfos(type, name, persistent, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public ServiceInfo[] getServiceInfos(String type, String name, boolean persistent, long timeout) {
        List<Future<ServiceInfo>> results;
        JmDNS[] dnsArray = getDNS();
        Set<ServiceInfo> result = new HashSet<>(dnsArray.length);
        if (dnsArray.length > 0) {
            ArrayList arrayList = new ArrayList(dnsArray.length);
            int length = dnsArray.length;
            int i = 0;
            while (true) {
                int i2 = i;
                if (i2 >= length) {
                    break;
                }
                final JmDNS mDNS = dnsArray[i2];
                final String str = type;
                final String str2 = name;
                final boolean z = persistent;
                final long j = timeout;
                arrayList.add(new Callable<ServiceInfo>() {
                    public ServiceInfo call() throws Exception {
                        return mDNS.getServiceInfo(str, str2, z, j);
                    }
                });
                i = i2 + 1;
            }
            ExecutorService executor = Executors.newFixedThreadPool(arrayList.size(), new NamedThreadFactory("JmmDNS.getServiceInfos"));
            try {
                List emptyList = Collections.emptyList();
                try {
                    results = executor.invokeAll(arrayList, 100 + timeout, TimeUnit.MILLISECONDS);
                } catch (InterruptedException exception) {
                    logger.debug("Interrupted ", (Throwable) exception);
                    Thread.currentThread().interrupt();
                }
                for (Future<ServiceInfo> future : results) {
                    if (!future.isCancelled()) {
                        ServiceInfo info = future.get();
                        if (info != null) {
                            result.add(info);
                        }
                    }
                }
                executor.shutdown();
            } catch (InterruptedException exception2) {
                logger.debug("Interrupted ", (Throwable) exception2);
                Thread.currentThread().interrupt();
            } catch (ExecutionException exception3) {
                logger.warn("Exception ", (Throwable) exception3);
            } catch (Throwable th) {
                executor.shutdown();
                throw th;
            }
        }
        return (ServiceInfo[]) result.toArray(new ServiceInfo[result.size()]);
    }

    public void requestServiceInfo(String type, String name) {
        requestServiceInfo(type, name, false, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public void requestServiceInfo(String type, String name, boolean persistent) {
        requestServiceInfo(type, name, persistent, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public void requestServiceInfo(String type, String name, long timeout) {
        requestServiceInfo(type, name, false, timeout);
    }

    public void requestServiceInfo(String type, String name, boolean persistent, long timeout) {
        for (final JmDNS mDNS : getDNS()) {
            final String str = type;
            final String str2 = name;
            final boolean z = persistent;
            final long j = timeout;
            this._jmDNSExecutor.submit(new Runnable() {
                public void run() {
                    mDNS.requestServiceInfo(str, str2, z, j);
                }
            });
        }
    }

    public void addServiceTypeListener(ServiceTypeListener listener) throws IOException {
        this._typeListeners.add(listener);
        for (JmDNS mDNS : getDNS()) {
            mDNS.addServiceTypeListener(listener);
        }
    }

    public void removeServiceTypeListener(ServiceTypeListener listener) {
        this._typeListeners.remove(listener);
        for (JmDNS mDNS : getDNS()) {
            mDNS.removeServiceTypeListener(listener);
        }
    }

    public void addServiceListener(String type, ServiceListener listener) {
        String loType = type.toLowerCase();
        List<ServiceListener> list = (List) this._serviceListeners.get(loType);
        if (list == null) {
            this._serviceListeners.putIfAbsent(loType, new LinkedList());
            list = (List) this._serviceListeners.get(loType);
        }
        if (list != null) {
            synchronized (list) {
                if (!list.contains(listener)) {
                    list.add(listener);
                }
            }
        }
        for (JmDNS mDNS : getDNS()) {
            mDNS.addServiceListener(type, listener);
        }
    }

    public void removeServiceListener(String type, ServiceListener listener) {
        String loType = type.toLowerCase();
        List<ServiceListener> list = (List) this._serviceListeners.get(loType);
        if (list != null) {
            synchronized (list) {
                list.remove(listener);
                if (list.isEmpty()) {
                    this._serviceListeners.remove(loType, list);
                }
            }
        }
        for (JmDNS mDNS : getDNS()) {
            mDNS.removeServiceListener(type, listener);
        }
    }

    public void textValueUpdated(ServiceInfo target, byte[] value) {
        JmDNS[] dnsArray = getDNS();
        synchronized (this._services) {
            for (JmDNS mDNS : dnsArray) {
                ServiceInfo info = ((JmDNSImpl) mDNS).getServices().get(target.getQualifiedName());
                if (info != null) {
                    info.setText(value);
                } else {
                    logger.warn("We have a mDNS that does not know about the service info being updated.");
                }
            }
        }
    }

    public void registerService(ServiceInfo info) throws IOException {
        JmDNS[] dnsArray = getDNS();
        synchronized (this._services) {
            for (JmDNS mDNS : dnsArray) {
                mDNS.registerService(info.clone());
            }
            ((ServiceInfoImpl) info).setDelegate(this);
            this._services.put(info.getQualifiedName(), info);
        }
    }

    public void unregisterService(ServiceInfo info) {
        JmDNS[] dnsArray = getDNS();
        synchronized (this._services) {
            this._services.remove(info.getQualifiedName());
            for (JmDNS mDNS : dnsArray) {
                mDNS.unregisterService(info);
            }
            ((ServiceInfoImpl) info).setDelegate((ServiceInfoImpl.Delegate) null);
        }
    }

    public void unregisterAllServices() {
        JmDNS[] dnsArray = getDNS();
        synchronized (this._services) {
            this._services.clear();
            for (JmDNS mDNS : dnsArray) {
                mDNS.unregisterAllServices();
            }
        }
    }

    public void registerServiceType(String type) {
        this._serviceTypes.add(type);
        for (JmDNS mDNS : getDNS()) {
            mDNS.registerServiceType(type);
        }
    }

    public ServiceInfo[] list(String type) {
        return list(type, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public ServiceInfo[] list(String type, long timeout) {
        List<Future<List<ServiceInfo>>> results;
        JmDNS[] dnsArray = getDNS();
        Set<ServiceInfo> result = new HashSet<>(dnsArray.length * 5);
        if (dnsArray.length > 0) {
            List<Callable<List<ServiceInfo>>> tasks = new ArrayList<>(dnsArray.length);
            for (final JmDNS mDNS : dnsArray) {
                final String str = type;
                final long j = timeout;
                tasks.add(new Callable<List<ServiceInfo>>() {
                    public List<ServiceInfo> call() throws Exception {
                        return Arrays.asList(mDNS.list(str, j));
                    }
                });
            }
            ExecutorService executor = Executors.newFixedThreadPool(tasks.size(), new NamedThreadFactory("JmmDNS.list"));
            try {
                List emptyList = Collections.emptyList();
                try {
                    results = executor.invokeAll(tasks, 100 + timeout, TimeUnit.MILLISECONDS);
                } catch (InterruptedException exception) {
                    logger.debug("Interrupted ", (Throwable) exception);
                    Thread.currentThread().interrupt();
                }
                for (Future<List<ServiceInfo>> future : results) {
                    if (!future.isCancelled()) {
                        result.addAll(future.get());
                    }
                }
                executor.shutdown();
            } catch (InterruptedException exception2) {
                logger.debug("Interrupted ", (Throwable) exception2);
                Thread.currentThread().interrupt();
            } catch (ExecutionException exception3) {
                logger.warn("Exception ", (Throwable) exception3);
            } catch (Throwable th) {
                executor.shutdown();
                throw th;
            }
        }
        return (ServiceInfo[]) result.toArray(new ServiceInfo[result.size()]);
    }

    public Map<String, ServiceInfo[]> listBySubtype(String type) {
        return listBySubtype(type, DNSConstants.SERVICE_INFO_TIMEOUT);
    }

    public Map<String, ServiceInfo[]> listBySubtype(String type, long timeout) {
        Map<String, List<ServiceInfo>> map = new HashMap<>(5);
        for (ServiceInfo info : list(type, timeout)) {
            String subtype = info.getSubtype();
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

    public void addNetworkTopologyListener(NetworkTopologyListener listener) {
        this._networkListeners.add(listener);
    }

    public void removeNetworkTopologyListener(NetworkTopologyListener listener) {
        this._networkListeners.remove(listener);
    }

    public NetworkTopologyListener[] networkListeners() {
        return (NetworkTopologyListener[]) this._networkListeners.toArray(new NetworkTopologyListener[this._networkListeners.size()]);
    }

    public void inetAddressAdded(NetworkTopologyEvent event) {
        InetAddress address = event.getInetAddress();
        try {
            if (!this._knownMDNS.containsKey(address)) {
                synchronized (this._knownMDNS) {
                    if (!this._knownMDNS.containsKey(address)) {
                        final JmDNS dns = JmDNS.create(address);
                        if (this._knownMDNS.putIfAbsent(address, dns) == null) {
                            final Collection<String> types = this._serviceTypes;
                            final Collection<ServiceInfo> infos = this._services.values();
                            final Collection<ServiceTypeListener> typeListeners = this._typeListeners;
                            final Map<String, List<ServiceListener>> serviceListeners = this._serviceListeners;
                            this._jmDNSExecutor.submit(new Runnable() {
                                public void run() {
                                    for (String type : types) {
                                        dns.registerServiceType(type);
                                    }
                                    for (ServiceInfo info : infos) {
                                        try {
                                            dns.registerService(info.clone());
                                        } catch (IOException e) {
                                        }
                                    }
                                    for (ServiceTypeListener listener : typeListeners) {
                                        try {
                                            dns.addServiceTypeListener(listener);
                                        } catch (IOException e2) {
                                        }
                                    }
                                    for (Map.Entry<String, List<ServiceListener>> entry : serviceListeners.entrySet()) {
                                        String type2 = entry.getKey();
                                        List<ServiceListener> listeners = entry.getValue();
                                        synchronized (listeners) {
                                            for (ServiceListener listener2 : listeners) {
                                                dns.addServiceListener(type2, listener2);
                                            }
                                        }
                                    }
                                }
                            });
                            final NetworkTopologyEvent jmdnsEvent = new NetworkTopologyEventImpl(dns, address);
                            for (final NetworkTopologyListener listener : networkListeners()) {
                                this._listenerExecutor.submit(new Runnable() {
                                    public void run() {
                                        listener.inetAddressAdded(jmdnsEvent);
                                    }
                                });
                            }
                        } else {
                            dns.close();
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Unexpected unhandled exception: " + e);
        }
    }

    public void inetAddressRemoved(NetworkTopologyEvent event) {
        InetAddress address = event.getInetAddress();
        try {
            if (this._knownMDNS.containsKey(address)) {
                synchronized (this._knownMDNS) {
                    if (this._knownMDNS.containsKey(address)) {
                        JmDNS mDNS = (JmDNS) this._knownMDNS.remove(address);
                        mDNS.close();
                        final NetworkTopologyEvent jmdnsEvent = new NetworkTopologyEventImpl(mDNS, address);
                        for (final NetworkTopologyListener listener : networkListeners()) {
                            this._listenerExecutor.submit(new Runnable() {
                                public void run() {
                                    listener.inetAddressRemoved(jmdnsEvent);
                                }
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Unexpected unhandled exception: " + e);
        }
    }

    static class NetworkChecker extends TimerTask {
        private static Logger logger1 = LoggerFactory.getLogger(NetworkChecker.class.getName());
        private Set<InetAddress> _knownAddresses = Collections.synchronizedSet(new HashSet());
        private final NetworkTopologyListener _mmDNS;
        private final NetworkTopologyDiscovery _topology;

        public NetworkChecker(NetworkTopologyListener mmDNS, NetworkTopologyDiscovery topology) {
            this._mmDNS = mmDNS;
            this._topology = topology;
        }

        public void start(Timer timer) {
            run();
            timer.schedule(this, 10000, 10000);
        }

        public void run() {
            try {
                InetAddress[] curentAddresses = this._topology.getInetAddresses();
                Set<InetAddress> current = new HashSet<>(curentAddresses.length);
                for (InetAddress address : curentAddresses) {
                    current.add(address);
                    if (!this._knownAddresses.contains(address)) {
                        this._mmDNS.inetAddressAdded(new NetworkTopologyEventImpl(this._mmDNS, address));
                    }
                }
                for (InetAddress address2 : this._knownAddresses) {
                    if (!current.contains(address2)) {
                        this._mmDNS.inetAddressRemoved(new NetworkTopologyEventImpl(this._mmDNS, address2));
                    }
                }
                this._knownAddresses = current;
            } catch (Exception e) {
                logger1.warn("Unexpected unhandled exception: " + e);
            }
        }
    }
}
