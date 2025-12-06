package javax.jmdns;

import java.io.Closeable;
import java.io.IOException;
import java.net.InetAddress;
import java.util.Collection;
import java.util.Map;
import javax.jmdns.impl.JmDNSImpl;

public abstract class JmDNS implements Closeable {
    public static String VERSION;

    public interface Delegate {
        void cannotRecoverFromIOError(JmDNS jmDNS, Collection<ServiceInfo> collection);
    }

    public abstract void addServiceListener(String str, ServiceListener serviceListener);

    public abstract void addServiceTypeListener(ServiceTypeListener serviceTypeListener) throws IOException;

    public abstract Delegate getDelegate();

    public abstract String getHostName();

    public abstract InetAddress getInetAddress() throws IOException;

    @Deprecated
    public abstract InetAddress getInterface() throws IOException;

    public abstract String getName();

    public abstract ServiceInfo getServiceInfo(String str, String str2);

    public abstract ServiceInfo getServiceInfo(String str, String str2, long j);

    public abstract ServiceInfo getServiceInfo(String str, String str2, boolean z);

    public abstract ServiceInfo getServiceInfo(String str, String str2, boolean z, long j);

    public abstract ServiceInfo[] list(String str);

    public abstract ServiceInfo[] list(String str, long j);

    public abstract Map<String, ServiceInfo[]> listBySubtype(String str);

    public abstract Map<String, ServiceInfo[]> listBySubtype(String str, long j);

    @Deprecated
    public abstract void printServices();

    public abstract void registerService(ServiceInfo serviceInfo) throws IOException;

    public abstract boolean registerServiceType(String str);

    public abstract void removeServiceListener(String str, ServiceListener serviceListener);

    public abstract void removeServiceTypeListener(ServiceTypeListener serviceTypeListener);

    public abstract void requestServiceInfo(String str, String str2);

    public abstract void requestServiceInfo(String str, String str2, long j);

    public abstract void requestServiceInfo(String str, String str2, boolean z);

    public abstract void requestServiceInfo(String str, String str2, boolean z, long j);

    public abstract Delegate setDelegate(Delegate delegate);

    public abstract void unregisterAllServices();

    public abstract void unregisterService(ServiceInfo serviceInfo);

    /* JADX WARNING: No exception handlers in catch block: Catch:{  } */
    static {
        /*
            java.lang.Class<javax.jmdns.JmDNS> r3 = javax.jmdns.JmDNS.class
            java.lang.ClassLoader r3 = r3.getClassLoader()     // Catch:{ Exception -> 0x0025 }
            java.lang.String r4 = "version.properties"
            java.io.InputStream r1 = r3.getResourceAsStream(r4)     // Catch:{ Exception -> 0x0025 }
            java.util.Properties r2 = new java.util.Properties     // Catch:{ all -> 0x0020 }
            r2.<init>()     // Catch:{ all -> 0x0020 }
            r2.load(r1)     // Catch:{ all -> 0x0020 }
            java.lang.String r3 = "jmdns.version"
            java.lang.String r3 = r2.getProperty(r3)     // Catch:{ all -> 0x0020 }
            VERSION = r3     // Catch:{ all -> 0x0020 }
            r1.close()     // Catch:{ Exception -> 0x0025 }
        L_0x001f:
            return
        L_0x0020:
            r3 = move-exception
            r1.close()     // Catch:{ Exception -> 0x0025 }
            throw r3     // Catch:{ Exception -> 0x0025 }
        L_0x0025:
            r0 = move-exception
            java.lang.String r3 = "VERSION MISSING"
            VERSION = r3
            goto L_0x001f
        */
        throw new UnsupportedOperationException("Method not decompiled: javax.jmdns.JmDNS.<clinit>():void");
    }

    public static JmDNS create() throws IOException {
        return new JmDNSImpl((InetAddress) null, (String) null);
    }

    public static JmDNS create(InetAddress addr) throws IOException {
        return new JmDNSImpl(addr, (String) null);
    }

    public static JmDNS create(String name) throws IOException {
        return new JmDNSImpl((InetAddress) null, name);
    }

    public static JmDNS create(InetAddress addr, String name) throws IOException {
        return new JmDNSImpl(addr, name);
    }
}
