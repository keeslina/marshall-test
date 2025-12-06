package javax.jmdns.impl;

import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import javax.jmdns.ServiceInfo;
import javax.jmdns.impl.DNSRecord;
import javax.jmdns.impl.DNSStatefulObject;
import javax.jmdns.impl.constants.DNSRecordClass;
import javax.jmdns.impl.constants.DNSRecordType;
import javax.jmdns.impl.constants.DNSState;
import javax.jmdns.impl.tasks.DNSTask;
import javax.jmdns.impl.util.ByteWrangler;
import org.apache.commons.io.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ServiceInfoImpl extends ServiceInfo implements DNSListener, DNSStatefulObject {
    private static Logger logger = LoggerFactory.getLogger(ServiceInfoImpl.class.getName());
    private String _application;
    private Delegate _delegate;
    private String _domain;
    private final Set<Inet4Address> _ipv4Addresses;
    private final Set<Inet6Address> _ipv6Addresses;
    private transient String _key;
    private String _name;
    private boolean _needTextAnnouncing;
    private boolean _persistent;
    private int _port;
    private int _priority;
    private Map<String, byte[]> _props;
    private String _protocol;
    private String _server;
    private final ServiceInfoState _state;
    private String _subtype;
    private byte[] _text;
    private int _weight;

    public interface Delegate {
        void textValueUpdated(ServiceInfo serviceInfo, byte[] bArr);
    }

    private static final class ServiceInfoState extends DNSStatefulObject.DefaultImplementation {
        private static final long serialVersionUID = 1104131034952196820L;
        private final ServiceInfoImpl _info;

        public ServiceInfoState(ServiceInfoImpl info) {
            this._info = info;
        }

        /* access modifiers changed from: protected */
        public void setTask(DNSTask task) {
            super.setTask(task);
            if (this._task == null && this._info.needTextAnnouncing()) {
                lock();
                try {
                    if (this._task == null && this._info.needTextAnnouncing()) {
                        if (this._state.isAnnounced()) {
                            setState(DNSState.ANNOUNCING_1);
                            if (getDns() != null) {
                                getDns().startAnnouncer();
                            }
                        }
                        this._info.setNeedTextAnnouncing(false);
                    }
                } finally {
                    unlock();
                }
            }
        }

        public void setDns(JmDNSImpl dns) {
            super.setDns(dns);
        }
    }

    public ServiceInfoImpl(String type, String name, String subtype, int port, int weight, int priority, boolean persistent, String text) {
        this(decodeQualifiedNameMap(type, name, subtype), port, weight, priority, persistent, (byte[]) null);
        try {
            this._text = ByteWrangler.encodeText(text);
            this._server = text;
        } catch (IOException e) {
            throw new RuntimeException("Unexpected exception: " + e);
        }
    }

    public ServiceInfoImpl(String type, String name, String subtype, int port, int weight, int priority, boolean persistent, Map<String, ?> props) {
        this(decodeQualifiedNameMap(type, name, subtype), port, weight, priority, persistent, ByteWrangler.textFromProperties(props));
    }

    public ServiceInfoImpl(String type, String name, String subtype, int port, int weight, int priority, boolean persistent, byte[] text) {
        this(decodeQualifiedNameMap(type, name, subtype), port, weight, priority, persistent, text);
    }

    public ServiceInfoImpl(Map<ServiceInfo.Fields, String> qualifiedNameMap, int port, int weight, int priority, boolean persistent, Map<String, ?> props) {
        this(qualifiedNameMap, port, weight, priority, persistent, ByteWrangler.textFromProperties(props));
    }

    ServiceInfoImpl(Map<ServiceInfo.Fields, String> qualifiedNameMap, int port, int weight, int priority, boolean persistent, String text) {
        this(qualifiedNameMap, port, weight, priority, persistent, (byte[]) null);
        try {
            this._text = ByteWrangler.encodeText(text);
            this._server = text;
        } catch (IOException e) {
            throw new RuntimeException("Unexpected exception: " + e);
        }
    }

    ServiceInfoImpl(Map<ServiceInfo.Fields, String> qualifiedNameMap, int port, int weight, int priority, boolean persistent, byte[] text) {
        Map<ServiceInfo.Fields, String> map = checkQualifiedNameMap(qualifiedNameMap);
        this._domain = map.get(ServiceInfo.Fields.Domain);
        this._protocol = map.get(ServiceInfo.Fields.Protocol);
        this._application = map.get(ServiceInfo.Fields.Application);
        this._name = map.get(ServiceInfo.Fields.Instance);
        this._subtype = map.get(ServiceInfo.Fields.Subtype);
        this._port = port;
        this._weight = weight;
        this._priority = priority;
        this._text = text;
        setNeedTextAnnouncing(false);
        this._state = new ServiceInfoState(this);
        this._persistent = persistent;
        this._ipv4Addresses = Collections.synchronizedSet(new LinkedHashSet());
        this._ipv6Addresses = Collections.synchronizedSet(new LinkedHashSet());
    }

    ServiceInfoImpl(ServiceInfo info) {
        this._ipv4Addresses = Collections.synchronizedSet(new LinkedHashSet());
        this._ipv6Addresses = Collections.synchronizedSet(new LinkedHashSet());
        if (info != null) {
            this._domain = info.getDomain();
            this._protocol = info.getProtocol();
            this._application = info.getApplication();
            this._name = info.getName();
            this._subtype = info.getSubtype();
            this._port = info.getPort();
            this._weight = info.getWeight();
            this._priority = info.getPriority();
            this._text = info.getTextBytes();
            this._persistent = info.isPersistent();
            for (Inet6Address address : info.getInet6Addresses()) {
                this._ipv6Addresses.add(address);
            }
            for (Inet4Address address2 : info.getInet4Addresses()) {
                this._ipv4Addresses.add(address2);
            }
        }
        this._state = new ServiceInfoState(this);
    }

    public static Map<ServiceInfo.Fields, String> decodeQualifiedNameMap(String type, String name, String subtype) {
        Map<ServiceInfo.Fields, String> qualifiedNameMap = decodeQualifiedNameMapForType(type);
        qualifiedNameMap.put(ServiceInfo.Fields.Instance, name);
        qualifiedNameMap.put(ServiceInfo.Fields.Subtype, subtype);
        return checkQualifiedNameMap(qualifiedNameMap);
    }

    public static Map<ServiceInfo.Fields, String> decodeQualifiedNameMapForType(String type) {
        int index;
        String casePreservedType = type;
        String aType = type.toLowerCase();
        String application = aType;
        String protocol = "";
        String subtype = "";
        String name = "";
        String domain = "";
        if (aType.contains("in-addr.arpa") || aType.contains("ip6.arpa")) {
            int index2 = aType.contains("in-addr.arpa") ? aType.indexOf("in-addr.arpa") : aType.indexOf("ip6.arpa");
            name = removeSeparators(casePreservedType.substring(0, index2));
            domain = casePreservedType.substring(index2);
            application = "";
        } else if (aType.contains(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR) || !aType.contains(".")) {
            if ((!aType.startsWith(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR) || aType.startsWith("_services") || nameHasUnderscoreAtTheBeginning(aType)) && (index = aType.indexOf("._")) > 0) {
                name = casePreservedType.substring(0, index);
                if (index + 1 < aType.length()) {
                    aType = aType.substring(index + 1);
                    casePreservedType = casePreservedType.substring(index + 1);
                }
            }
            int index3 = aType.lastIndexOf("._");
            if (index3 > 0) {
                int start = index3 + 2;
                protocol = casePreservedType.substring(start, aType.indexOf(46, start));
            }
            if (protocol.length() > 0) {
                int index4 = aType.indexOf(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + protocol.toLowerCase() + ".");
                int start2 = protocol.length() + index4 + 2;
                int end = aType.length() - (aType.endsWith(".") ? 1 : 0);
                if (end > start2) {
                    domain = casePreservedType.substring(start2, end);
                }
                if (index4 > 0) {
                    application = casePreservedType.substring(0, index4 - 1);
                } else {
                    application = "";
                }
            }
            int index5 = application.toLowerCase().indexOf("._sub");
            if (index5 > 0) {
                subtype = removeSeparators(application.substring(0, index5));
                application = application.substring(index5 + 5);
            }
        } else {
            int index6 = aType.indexOf(46);
            name = removeSeparators(casePreservedType.substring(0, index6));
            domain = removeSeparators(casePreservedType.substring(index6));
            application = "";
        }
        Map<ServiceInfo.Fields, String> qualifiedNameMap = new HashMap<>(5);
        qualifiedNameMap.put(ServiceInfo.Fields.Domain, removeSeparators(domain));
        qualifiedNameMap.put(ServiceInfo.Fields.Protocol, protocol);
        qualifiedNameMap.put(ServiceInfo.Fields.Application, removeSeparators(application));
        qualifiedNameMap.put(ServiceInfo.Fields.Instance, name);
        qualifiedNameMap.put(ServiceInfo.Fields.Subtype, subtype);
        return qualifiedNameMap;
    }

    private static boolean nameHasUnderscoreAtTheBeginning(String type) {
        return type.startsWith(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR) && type.indexOf("._") != type.lastIndexOf("._");
    }

    protected static Map<ServiceInfo.Fields, String> checkQualifiedNameMap(Map<ServiceInfo.Fields, String> qualifiedNameMap) {
        Map<ServiceInfo.Fields, String> checkedQualifiedNameMap = new HashMap<>(5);
        String domain = qualifiedNameMap.containsKey(ServiceInfo.Fields.Domain) ? qualifiedNameMap.get(ServiceInfo.Fields.Domain) : "local";
        if (domain == null || domain.length() == 0) {
            domain = "local";
        }
        checkedQualifiedNameMap.put(ServiceInfo.Fields.Domain, removeSeparators(domain));
        String protocol = qualifiedNameMap.containsKey(ServiceInfo.Fields.Protocol) ? qualifiedNameMap.get(ServiceInfo.Fields.Protocol) : "tcp";
        if (protocol == null || protocol.length() == 0) {
            protocol = "tcp";
        }
        checkedQualifiedNameMap.put(ServiceInfo.Fields.Protocol, removeSeparators(protocol));
        String application = qualifiedNameMap.containsKey(ServiceInfo.Fields.Application) ? qualifiedNameMap.get(ServiceInfo.Fields.Application) : "";
        if (application == null || application.length() == 0) {
            application = "";
        }
        checkedQualifiedNameMap.put(ServiceInfo.Fields.Application, removeSeparators(application));
        String instance = qualifiedNameMap.containsKey(ServiceInfo.Fields.Instance) ? qualifiedNameMap.get(ServiceInfo.Fields.Instance) : "";
        if (instance == null || instance.length() == 0) {
            instance = "";
        }
        checkedQualifiedNameMap.put(ServiceInfo.Fields.Instance, instance);
        String subtype = qualifiedNameMap.containsKey(ServiceInfo.Fields.Subtype) ? qualifiedNameMap.get(ServiceInfo.Fields.Subtype) : "";
        if (subtype == null || subtype.length() == 0) {
            subtype = "";
        }
        checkedQualifiedNameMap.put(ServiceInfo.Fields.Subtype, removeSeparators(subtype));
        return checkedQualifiedNameMap;
    }

    private static String removeSeparators(String name) {
        if (name == null) {
            return "";
        }
        String newName = name.trim();
        if (newName.startsWith(".")) {
            newName = newName.substring(1);
        }
        if (newName.startsWith(EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR)) {
            newName = newName.substring(1);
        }
        if (newName.endsWith(".")) {
            return newName.substring(0, newName.length() - 1);
        }
        return newName;
    }

    public String getType() {
        String domain = getDomain();
        String protocol = getProtocol();
        String application = getApplication();
        return (application.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + application + "." : "") + (protocol.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + protocol + "." : "") + domain + ".";
    }

    public String getTypeWithSubtype() {
        String subtype = getSubtype();
        return (subtype.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + subtype + "._sub." : "") + getType();
    }

    public String getName() {
        return this._name != null ? this._name : "";
    }

    public String getKey() {
        if (this._key == null) {
            this._key = getQualifiedName().toLowerCase();
        }
        return this._key;
    }

    /* access modifiers changed from: package-private */
    public void setName(String name) {
        this._name = name;
        this._key = null;
    }

    public String getQualifiedName() {
        String domain = getDomain();
        String protocol = getProtocol();
        String application = getApplication();
        String instance = getName();
        return (instance.length() > 0 ? instance + "." : "") + (application.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + application + "." : "") + (protocol.length() > 0 ? EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR + protocol + "." : "") + domain + ".";
    }

    public String getServer() {
        return this._server != null ? this._server : "";
    }

    /* access modifiers changed from: package-private */
    public void setServer(String server) {
        this._server = server;
    }

    @Deprecated
    public String getHostAddress() {
        String[] names = getHostAddresses();
        return names.length > 0 ? names[0] : "";
    }

    public String[] getHostAddresses() {
        Inet4Address[] ip4Aaddresses = getInet4Addresses();
        Inet6Address[] ip6Aaddresses = getInet6Addresses();
        String[] names = new String[(ip4Aaddresses.length + ip6Aaddresses.length)];
        for (int i = 0; i < ip4Aaddresses.length; i++) {
            names[i] = ip4Aaddresses[i].getHostAddress();
        }
        for (int i2 = 0; i2 < ip6Aaddresses.length; i2++) {
            names[ip4Aaddresses.length + i2] = "[" + ip6Aaddresses[i2].getHostAddress() + "]";
        }
        return names;
    }

    /* access modifiers changed from: package-private */
    public void addAddress(Inet4Address addr) {
        this._ipv4Addresses.add(addr);
    }

    /* access modifiers changed from: package-private */
    public void addAddress(Inet6Address addr) {
        this._ipv6Addresses.add(addr);
    }

    @Deprecated
    public InetAddress getAddress() {
        return getInetAddress();
    }

    @Deprecated
    public InetAddress getInetAddress() {
        InetAddress[] addresses = getInetAddresses();
        if (addresses.length > 0) {
            return addresses[0];
        }
        return null;
    }

    @Deprecated
    public Inet4Address getInet4Address() {
        Inet4Address[] addresses = getInet4Addresses();
        if (addresses.length > 0) {
            return addresses[0];
        }
        return null;
    }

    @Deprecated
    public Inet6Address getInet6Address() {
        Inet6Address[] addresses = getInet6Addresses();
        if (addresses.length > 0) {
            return addresses[0];
        }
        return null;
    }

    public InetAddress[] getInetAddresses() {
        List<InetAddress> aList = new ArrayList<>(this._ipv4Addresses.size() + this._ipv6Addresses.size());
        aList.addAll(this._ipv4Addresses);
        aList.addAll(this._ipv6Addresses);
        return (InetAddress[]) aList.toArray(new InetAddress[aList.size()]);
    }

    public Inet4Address[] getInet4Addresses() {
        return (Inet4Address[]) this._ipv4Addresses.toArray(new Inet4Address[this._ipv4Addresses.size()]);
    }

    public Inet6Address[] getInet6Addresses() {
        return (Inet6Address[]) this._ipv6Addresses.toArray(new Inet6Address[this._ipv6Addresses.size()]);
    }

    public int getPort() {
        return this._port;
    }

    public int getPriority() {
        return this._priority;
    }

    public int getWeight() {
        return this._weight;
    }

    public byte[] getTextBytes() {
        return (this._text == null || this._text.length <= 0) ? ByteWrangler.EMPTY_TXT : this._text;
    }

    @Deprecated
    public String getTextString() {
        Iterator<Map.Entry<String, byte[]>> it = getProperties().entrySet().iterator();
        if (!it.hasNext()) {
            return "";
        }
        Map.Entry<String, byte[]> entry = it.next();
        byte[] value = entry.getValue();
        if (value == null || value.length <= 0) {
            return entry.getKey();
        }
        return entry.getKey() + "=" + ByteWrangler.readUTF(value);
    }

    @Deprecated
    public String getURL() {
        return getURL("http");
    }

    public String[] getURLs() {
        return getURLs("http");
    }

    @Deprecated
    public String getURL(String protocol) {
        String[] urls = getURLs(protocol);
        return urls.length > 0 ? urls[0] : protocol + "://null:" + getPort();
    }

    public String[] getURLs(String protocol) {
        InetAddress[] addresses = getInetAddresses();
        List<String> urls = new ArrayList<>(addresses.length);
        for (InetAddress address : addresses) {
            String hostAddress = address.getHostAddress();
            if (address instanceof Inet6Address) {
                hostAddress = "[" + hostAddress + "]";
            }
            String url = protocol + "://" + hostAddress + ":" + getPort();
            String path = getPropertyString("path");
            if (path != null) {
                if (path.indexOf("://") >= 0) {
                    url = path;
                } else {
                    StringBuilder append = new StringBuilder().append(url);
                    if (!path.startsWith("/")) {
                        path = "/" + path;
                    }
                    url = append.append(path).toString();
                }
            }
            urls.add(url);
        }
        return (String[]) urls.toArray(new String[urls.size()]);
    }

    public synchronized byte[] getPropertyBytes(String name) {
        return getProperties().get(name);
    }

    public synchronized String getPropertyString(String name) {
        String readUTF;
        byte[] data = getProperties().get(name);
        if (data == null) {
            readUTF = null;
        } else if (data == ByteWrangler.NO_VALUE) {
            readUTF = "true";
        } else {
            readUTF = ByteWrangler.readUTF(data, 0, data.length);
        }
        return readUTF;
    }

    public Enumeration<String> getPropertyNames() {
        Map<String, byte[]> properties = getProperties();
        return new Vector(properties != null ? properties.keySet() : Collections.emptySet()).elements();
    }

    public String getApplication() {
        return this._application != null ? this._application : "";
    }

    public String getDomain() {
        return this._domain != null ? this._domain : "local";
    }

    public String getProtocol() {
        return this._protocol != null ? this._protocol : "tcp";
    }

    public String getSubtype() {
        return this._subtype != null ? this._subtype : "";
    }

    public Map<ServiceInfo.Fields, String> getQualifiedNameMap() {
        Map<ServiceInfo.Fields, String> map = new HashMap<>(5);
        map.put(ServiceInfo.Fields.Domain, getDomain());
        map.put(ServiceInfo.Fields.Protocol, getProtocol());
        map.put(ServiceInfo.Fields.Application, getApplication());
        map.put(ServiceInfo.Fields.Instance, getName());
        map.put(ServiceInfo.Fields.Subtype, getSubtype());
        return map;
    }

    /* access modifiers changed from: package-private */
    public synchronized Map<String, byte[]> getProperties() {
        Map<String, byte[]> emptyMap;
        if (this._props == null && getTextBytes() != null) {
            Map<String, byte[]> properties = new Hashtable<>();
            try {
                ByteWrangler.readProperties(properties, getTextBytes());
            } catch (Exception exception) {
                logger.warn("Malformed TXT Field ", (Throwable) exception);
            }
            this._props = properties;
        }
        if (this._props != null) {
            emptyMap = this._props;
        } else {
            emptyMap = Collections.emptyMap();
        }
        return emptyMap;
    }

    public void updateRecord(DNSCache dnsCache, long now, DNSEntry dnsEntry) {
        boolean serviceChanged;
        String simpleName;
        if (!(dnsEntry instanceof DNSRecord)) {
            Logger logger2 = logger;
            if (dnsEntry == null) {
                simpleName = "null";
            } else {
                simpleName = dnsEntry.getClass().getSimpleName();
            }
            logger2.trace("DNSEntry is not of type 'DNSRecord' but of type {}", (Object) simpleName);
            return;
        }
        DNSRecord record = (DNSRecord) dnsEntry;
        if (record.isExpired(now)) {
            serviceChanged = handleExpiredRecord(record);
        } else {
            serviceChanged = handleUpdateRecord(dnsCache, now, record);
        }
        if (serviceChanged) {
            JmDNSImpl dns = getDns();
            if (dns == null) {
                logger.debug("JmDNS not available.");
            } else if (hasData()) {
                dns.handleServiceResolved(new ServiceEventImpl(dns, getType(), getName(), this));
            }
        }
        synchronized (this) {
            notifyAll();
        }
    }

    private boolean handleExpiredRecord(DNSRecord record) {
        switch (record.getRecordType()) {
            case TYPE_A:
            case TYPE_AAAA:
                if (record.getName().equalsIgnoreCase(getServer())) {
                    DNSRecord.Address address = (DNSRecord.Address) record;
                    if (!DNSRecordType.TYPE_A.equals(record.getRecordType())) {
                        Inet6Address inet6Address = (Inet6Address) address.getAddress();
                        if (!this._ipv6Addresses.remove(inet6Address)) {
                            logger.debug("Expired IPv6 not in this service: {}", (Object) inet6Address);
                            break;
                        } else {
                            logger.debug("Removed expired IPv6: {}", (Object) inet6Address);
                            return true;
                        }
                    } else {
                        Inet4Address inet4Address = (Inet4Address) address.getAddress();
                        if (!this._ipv4Addresses.remove(inet4Address)) {
                            logger.debug("Expired IPv4 not in this service: {}", (Object) inet4Address);
                            break;
                        } else {
                            logger.debug("Removed expired IPv4: {}", (Object) inet4Address);
                            return true;
                        }
                    }
                }
                break;
            default:
                logger.trace("Unhandled expired record: {}", (Object) record);
                break;
        }
        return false;
    }

    private boolean handleUpdateRecord(DNSCache dnsCache, long now, DNSRecord record) {
        switch (record.getRecordType()) {
            case TYPE_A:
                if (!record.getName().equalsIgnoreCase(getServer())) {
                    return false;
                }
                DNSRecord.Address address = (DNSRecord.Address) record;
                if (!(address.getAddress() instanceof Inet4Address)) {
                    return false;
                }
                if (this._ipv4Addresses.add((Inet4Address) address.getAddress())) {
                    return true;
                }
                return false;
            case TYPE_AAAA:
                if (!record.getName().equalsIgnoreCase(getServer())) {
                    return false;
                }
                DNSRecord.Address address2 = (DNSRecord.Address) record;
                if (!(address2.getAddress() instanceof Inet6Address)) {
                    return false;
                }
                if (this._ipv6Addresses.add((Inet6Address) address2.getAddress())) {
                    return true;
                }
                return false;
            case TYPE_SRV:
                if (!record.getName().equalsIgnoreCase(getQualifiedName())) {
                    return false;
                }
                DNSRecord.Service srv = (DNSRecord.Service) record;
                boolean serverChanged = this._server == null || !this._server.equalsIgnoreCase(srv.getServer());
                this._server = srv.getServer();
                this._port = srv.getPort();
                this._weight = srv.getWeight();
                this._priority = srv.getPriority();
                if (!serverChanged) {
                    return true;
                }
                this._ipv4Addresses.clear();
                this._ipv6Addresses.clear();
                for (DNSEntry entry : dnsCache.getDNSEntryList(this._server, DNSRecordType.TYPE_A, DNSRecordClass.CLASS_IN)) {
                    updateRecord(dnsCache, now, entry);
                }
                for (DNSEntry entry2 : dnsCache.getDNSEntryList(this._server, DNSRecordType.TYPE_AAAA, DNSRecordClass.CLASS_IN)) {
                    updateRecord(dnsCache, now, entry2);
                }
                return false;
            case TYPE_TXT:
                if (!record.getName().equalsIgnoreCase(getQualifiedName())) {
                    return false;
                }
                this._text = ((DNSRecord.Text) record).getText();
                this._props = null;
                return true;
            case TYPE_PTR:
                if (getSubtype().length() != 0 || record.getSubtype().length() == 0) {
                    return false;
                }
                this._subtype = record.getSubtype();
                return true;
            default:
                return false;
        }
    }

    public synchronized boolean hasData() {
        return getServer() != null && hasInetAddress() && getTextBytes() != null && getTextBytes().length > 0;
    }

    private final boolean hasInetAddress() {
        return this._ipv4Addresses.size() > 0 || this._ipv6Addresses.size() > 0;
    }

    public boolean advanceState(DNSTask task) {
        return this._state.advanceState(task);
    }

    public boolean revertState() {
        return this._state.revertState();
    }

    public boolean cancelState() {
        return this._state.cancelState();
    }

    public boolean closeState() {
        return this._state.closeState();
    }

    public boolean recoverState() {
        return this._state.recoverState();
    }

    public void removeAssociationWithTask(DNSTask task) {
        this._state.removeAssociationWithTask(task);
    }

    public void associateWithTask(DNSTask task, DNSState state) {
        this._state.associateWithTask(task, state);
    }

    public boolean isAssociatedWithTask(DNSTask task, DNSState state) {
        return this._state.isAssociatedWithTask(task, state);
    }

    public boolean isProbing() {
        return this._state.isProbing();
    }

    public boolean isAnnouncing() {
        return this._state.isAnnouncing();
    }

    public boolean isAnnounced() {
        return this._state.isAnnounced();
    }

    public boolean isCanceling() {
        return this._state.isCanceling();
    }

    public boolean isCanceled() {
        return this._state.isCanceled();
    }

    public boolean isClosing() {
        return this._state.isClosing();
    }

    public boolean isClosed() {
        return this._state.isClosed();
    }

    public boolean waitForAnnounced(long timeout) {
        return this._state.waitForAnnounced(timeout);
    }

    public boolean waitForCanceled(long timeout) {
        return this._state.waitForCanceled(timeout);
    }

    public int hashCode() {
        return getQualifiedName().hashCode();
    }

    public boolean equals(Object obj) {
        return (obj instanceof ServiceInfoImpl) && getQualifiedName().equals(((ServiceInfoImpl) obj).getQualifiedName());
    }

    public String getNiceTextString() {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        int len = getTextBytes().length;
        while (true) {
            if (i >= len) {
                break;
            } else if (i >= 200) {
                sb.append("...");
                break;
            } else {
                int ch = getTextBytes()[i] & 255;
                if (ch < 32 || ch > 127) {
                    sb.append("\\0");
                    sb.append(Integer.toString(ch, 8));
                } else {
                    sb.append((char) ch);
                }
                i++;
            }
        }
        return sb.toString();
    }

    public ServiceInfoImpl clone() {
        ServiceInfoImpl serviceInfo = new ServiceInfoImpl(getQualifiedNameMap(), this._port, this._weight, this._priority, this._persistent, this._text);
        for (Inet6Address address : getInet6Addresses()) {
            serviceInfo._ipv6Addresses.add(address);
        }
        for (Inet4Address address2 : getInet4Addresses()) {
            serviceInfo._ipv4Addresses.add(address2);
        }
        return serviceInfo;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(getClass().getSimpleName()).append('@').append(System.identityHashCode(this));
        sb.append(" name: '");
        if (getName().length() > 0) {
            sb.append(getName()).append(FilenameUtils.EXTENSION_SEPARATOR);
        }
        sb.append(getTypeWithSubtype());
        sb.append("' address: '");
        InetAddress[] addresses = getInetAddresses();
        if (addresses.length > 0) {
            for (InetAddress address : addresses) {
                sb.append(address).append(':').append(getPort()).append(' ');
            }
        } else {
            sb.append("(null):").append(getPort());
        }
        sb.append("' status: '").append(this._state.toString());
        sb.append(isPersistent() ? "' is persistent," : "',");
        if (hasData()) {
            sb.append(" has data");
        } else {
            sb.append(" has NO data");
        }
        if (getTextBytes().length > 0) {
            Map<String, byte[]> properties = getProperties();
            if (!properties.isEmpty()) {
                for (Map.Entry<String, byte[]> entry : properties.entrySet()) {
                    sb.append("\n\t").append(entry.getKey()).append(": ").append(ByteWrangler.readUTF(entry.getValue()));
                }
            } else {
                sb.append(", empty");
            }
        }
        sb.append(']');
        return sb.toString();
    }

    public Collection<DNSRecord> answers(DNSRecordClass recordClass, boolean unique, int ttl, HostInfo localHost) {
        List<DNSRecord> list = new ArrayList<>();
        if (recordClass == DNSRecordClass.CLASS_ANY || recordClass == DNSRecordClass.CLASS_IN) {
            if (getSubtype().length() > 0) {
                list.add(new DNSRecord.Pointer(getTypeWithSubtype(), DNSRecordClass.CLASS_IN, false, ttl, getQualifiedName()));
            }
            list.add(new DNSRecord.Pointer(getType(), DNSRecordClass.CLASS_IN, false, ttl, getQualifiedName()));
            list.add(new DNSRecord.Service(getQualifiedName(), DNSRecordClass.CLASS_IN, unique, ttl, this._priority, this._weight, this._port, localHost.getName()));
            list.add(new DNSRecord.Text(getQualifiedName(), DNSRecordClass.CLASS_IN, unique, ttl, getTextBytes()));
        }
        return list;
    }

    public void setText(byte[] text) throws IllegalStateException {
        synchronized (this) {
            this._text = text;
            this._props = null;
            setNeedTextAnnouncing(true);
        }
    }

    public void setText(Map<String, ?> props) throws IllegalStateException {
        setText(ByteWrangler.textFromProperties(props));
    }

    /* access modifiers changed from: package-private */
    public void _setText(byte[] text) {
        this._text = text;
        this._props = null;
    }

    public void setDns(JmDNSImpl dns) {
        this._state.setDns(dns);
    }

    public JmDNSImpl getDns() {
        return this._state.getDns();
    }

    public boolean isPersistent() {
        return this._persistent;
    }

    public void setNeedTextAnnouncing(boolean needTextAnnouncing) {
        this._needTextAnnouncing = needTextAnnouncing;
        if (this._needTextAnnouncing) {
            this._state.setTask((DNSTask) null);
        }
    }

    public boolean needTextAnnouncing() {
        return this._needTextAnnouncing;
    }

    /* access modifiers changed from: package-private */
    public Delegate getDelegate() {
        return this._delegate;
    }

    /* access modifiers changed from: package-private */
    public void setDelegate(Delegate delegate) {
        this._delegate = delegate;
    }

    public boolean hasSameAddresses(ServiceInfo other) {
        if (other == null) {
            return false;
        }
        if (other instanceof ServiceInfoImpl) {
            ServiceInfoImpl otherImpl = (ServiceInfoImpl) other;
            if (this._ipv4Addresses.size() != otherImpl._ipv4Addresses.size() || this._ipv6Addresses.size() != otherImpl._ipv6Addresses.size() || !this._ipv4Addresses.equals(otherImpl._ipv4Addresses) || !this._ipv6Addresses.equals(otherImpl._ipv6Addresses)) {
                return false;
            }
            return true;
        }
        InetAddress[] addresses = getInetAddresses();
        InetAddress[] otherAddresses = other.getInetAddresses();
        if (addresses.length != otherAddresses.length || !new HashSet(Arrays.asList(addresses)).equals(new HashSet(Arrays.asList(otherAddresses)))) {
            return false;
        }
        return true;
    }
}
