package okhttp3.internal.connection;

import android.support.v7.widget.ActivityChooserView;
import android.support.v7.widget.helper.ItemTouchHelper;
import java.io.IOException;
import java.lang.ref.Reference;
import java.net.ConnectException;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import javax.net.ssl.SSLPeerUnverifiedException;
import okhttp3.Address;
import okhttp3.Call;
import okhttp3.Connection;
import okhttp3.ConnectionPool;
import okhttp3.EventListener;
import okhttp3.Handshake;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Route;
import okhttp3.internal.Internal;
import okhttp3.internal.Util;
import okhttp3.internal.Version;
import okhttp3.internal.http.HttpCodec;
import okhttp3.internal.http.HttpHeaders;
import okhttp3.internal.http1.Http1Codec;
import okhttp3.internal.http2.ErrorCode;
import okhttp3.internal.http2.Http2Codec;
import okhttp3.internal.http2.Http2Connection;
import okhttp3.internal.http2.Http2Stream;
import okhttp3.internal.platform.Platform;
import okhttp3.internal.tls.OkHostnameVerifier;
import okhttp3.internal.ws.RealWebSocket;
import okio.BufferedSink;
import okio.BufferedSource;
import okio.Okio;
import okio.Source;

public final class RealConnection extends Http2Connection.Listener implements Connection {
    private static final int MAX_TUNNEL_ATTEMPTS = 21;
    private static final String NPE_THROW_WITH_NULL = "throw with null exception";
    public int allocationLimit = 1;
    public final List<Reference<StreamAllocation>> allocations = new ArrayList();
    private final ConnectionPool connectionPool;
    private Handshake handshake;
    private Http2Connection http2Connection;
    public long idleAtNanos = Long.MAX_VALUE;
    public boolean noNewStreams;
    private Protocol protocol;
    private Socket rawSocket;
    private final Route route;
    private BufferedSink sink;
    private Socket socket;
    private BufferedSource source;
    public int successCount;

    public RealConnection(ConnectionPool connectionPool2, Route route2) {
        this.connectionPool = connectionPool2;
        this.route = route2;
    }

    public static RealConnection testConnection(ConnectionPool connectionPool2, Route route2, Socket socket2, long idleAtNanos2) {
        RealConnection result = new RealConnection(connectionPool2, route2);
        result.socket = socket2;
        result.idleAtNanos = idleAtNanos2;
        return result;
    }

    /* JADX WARNING: Code restructure failed: missing block: B:18:0x008f, code lost:
        if (r13.rawSocket == null) goto L_0x0091;
     */
    /* JADX WARNING: Removed duplicated region for block: B:23:0x009d  */
    /* JADX WARNING: Removed duplicated region for block: B:25:0x00aa  */
    /* JADX WARNING: Removed duplicated region for block: B:38:0x0116  */
    /* JADX WARNING: Removed duplicated region for block: B:50:0x0081 A[SYNTHETIC] */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    public void connect(int r14, int r15, int r16, boolean r17, okhttp3.Call r18, okhttp3.EventListener r19) {
        /*
            r13 = this;
            okhttp3.Protocol r2 = r13.protocol
            if (r2 == 0) goto L_0x000c
            java.lang.IllegalStateException r2 = new java.lang.IllegalStateException
            java.lang.String r3 = "already connected"
            r2.<init>(r3)
            throw r2
        L_0x000c:
            r12 = 0
            okhttp3.Route r2 = r13.route
            okhttp3.Address r2 = r2.address()
            java.util.List r9 = r2.connectionSpecs()
            okhttp3.internal.connection.ConnectionSpecSelector r8 = new okhttp3.internal.connection.ConnectionSpecSelector
            r8.<init>(r9)
            okhttp3.Route r2 = r13.route
            okhttp3.Address r2 = r2.address()
            javax.net.ssl.SSLSocketFactory r2 = r2.sslSocketFactory()
            if (r2 != 0) goto L_0x0079
            okhttp3.ConnectionSpec r2 = okhttp3.ConnectionSpec.CLEARTEXT
            boolean r2 = r9.contains(r2)
            if (r2 != 0) goto L_0x003d
            okhttp3.internal.connection.RouteException r2 = new okhttp3.internal.connection.RouteException
            java.net.UnknownServiceException r3 = new java.net.UnknownServiceException
            java.lang.String r4 = "CLEARTEXT communication not enabled for client"
            r3.<init>(r4)
            r2.<init>(r3)
            throw r2
        L_0x003d:
            okhttp3.Route r2 = r13.route
            okhttp3.Address r2 = r2.address()
            okhttp3.HttpUrl r2 = r2.url()
            java.lang.String r11 = r2.host()
            okhttp3.internal.platform.Platform r2 = okhttp3.internal.platform.Platform.get()
            boolean r2 = r2.isCleartextTrafficPermitted(r11)
            if (r2 != 0) goto L_0x0079
            okhttp3.internal.connection.RouteException r2 = new okhttp3.internal.connection.RouteException
            java.net.UnknownServiceException r3 = new java.net.UnknownServiceException
            java.lang.StringBuilder r4 = new java.lang.StringBuilder
            r4.<init>()
            java.lang.String r5 = "CLEARTEXT communication to "
            java.lang.StringBuilder r4 = r4.append(r5)
            java.lang.StringBuilder r4 = r4.append(r11)
            java.lang.String r5 = " not permitted by network security policy"
            java.lang.StringBuilder r4 = r4.append(r5)
            java.lang.String r4 = r4.toString()
            r3.<init>(r4)
            r2.<init>(r3)
            throw r2
        L_0x0079:
            okhttp3.Route r2 = r13.route     // Catch:{ IOException -> 0x00ce }
            boolean r2 = r2.requiresTunnel()     // Catch:{ IOException -> 0x00ce }
            if (r2 == 0) goto L_0x00aa
            r2 = r13
            r3 = r14
            r4 = r15
            r5 = r16
            r6 = r18
            r7 = r19
            r2.connectTunnel(r3, r4, r5, r6, r7)     // Catch:{ IOException -> 0x00ce }
            java.net.Socket r2 = r13.rawSocket     // Catch:{ IOException -> 0x00ce }
            if (r2 != 0) goto L_0x00b1
        L_0x0091:
            okhttp3.Route r2 = r13.route
            boolean r2 = r2.requiresTunnel()
            if (r2 == 0) goto L_0x0116
            java.net.Socket r2 = r13.rawSocket
            if (r2 != 0) goto L_0x0116
            java.net.ProtocolException r10 = new java.net.ProtocolException
            java.lang.String r2 = "Too many tunnel connections attempted: 21"
            r10.<init>(r2)
            okhttp3.internal.connection.RouteException r2 = new okhttp3.internal.connection.RouteException
            r2.<init>(r10)
            throw r2
        L_0x00aa:
            r0 = r18
            r1 = r19
            r13.connectSocket(r14, r15, r0, r1)     // Catch:{ IOException -> 0x00ce }
        L_0x00b1:
            r0 = r18
            r1 = r19
            r13.establishProtocol(r8, r0, r1)     // Catch:{ IOException -> 0x00ce }
            okhttp3.Route r2 = r13.route     // Catch:{ IOException -> 0x00ce }
            java.net.InetSocketAddress r2 = r2.socketAddress()     // Catch:{ IOException -> 0x00ce }
            okhttp3.Route r3 = r13.route     // Catch:{ IOException -> 0x00ce }
            java.net.Proxy r3 = r3.proxy()     // Catch:{ IOException -> 0x00ce }
            okhttp3.Protocol r4 = r13.protocol     // Catch:{ IOException -> 0x00ce }
            r0 = r19
            r1 = r18
            r0.connectEnd(r1, r2, r3, r4)     // Catch:{ IOException -> 0x00ce }
            goto L_0x0091
        L_0x00ce:
            r7 = move-exception
            java.net.Socket r2 = r13.socket
            okhttp3.internal.Util.closeQuietly((java.net.Socket) r2)
            java.net.Socket r2 = r13.rawSocket
            okhttp3.internal.Util.closeQuietly((java.net.Socket) r2)
            r2 = 0
            r13.socket = r2
            r2 = 0
            r13.rawSocket = r2
            r2 = 0
            r13.source = r2
            r2 = 0
            r13.sink = r2
            r2 = 0
            r13.handshake = r2
            r2 = 0
            r13.protocol = r2
            r2 = 0
            r13.http2Connection = r2
            okhttp3.Route r2 = r13.route
            java.net.InetSocketAddress r4 = r2.socketAddress()
            okhttp3.Route r2 = r13.route
            java.net.Proxy r5 = r2.proxy()
            r6 = 0
            r2 = r19
            r3 = r18
            r2.connectFailed(r3, r4, r5, r6, r7)
            if (r12 != 0) goto L_0x0112
            okhttp3.internal.connection.RouteException r12 = new okhttp3.internal.connection.RouteException
            r12.<init>(r7)
        L_0x0109:
            if (r17 == 0) goto L_0x0111
            boolean r2 = r8.connectionFailed(r7)
            if (r2 != 0) goto L_0x0079
        L_0x0111:
            throw r12
        L_0x0112:
            r12.addConnectException(r7)
            goto L_0x0109
        L_0x0116:
            okhttp3.internal.http2.Http2Connection r2 = r13.http2Connection
            if (r2 == 0) goto L_0x0126
            okhttp3.ConnectionPool r3 = r13.connectionPool
            monitor-enter(r3)
            okhttp3.internal.http2.Http2Connection r2 = r13.http2Connection     // Catch:{ all -> 0x0127 }
            int r2 = r2.maxConcurrentStreams()     // Catch:{ all -> 0x0127 }
            r13.allocationLimit = r2     // Catch:{ all -> 0x0127 }
            monitor-exit(r3)     // Catch:{ all -> 0x0127 }
        L_0x0126:
            return
        L_0x0127:
            r2 = move-exception
            monitor-exit(r3)     // Catch:{ all -> 0x0127 }
            throw r2
        */
        throw new UnsupportedOperationException("Method not decompiled: okhttp3.internal.connection.RealConnection.connect(int, int, int, boolean, okhttp3.Call, okhttp3.EventListener):void");
    }

    private void connectTunnel(int connectTimeout, int readTimeout, int writeTimeout, Call call, EventListener eventListener) throws IOException {
        Request tunnelRequest = createTunnelRequest();
        HttpUrl url = tunnelRequest.url();
        int i = 0;
        while (i < 21) {
            connectSocket(connectTimeout, readTimeout, call, eventListener);
            tunnelRequest = createTunnel(readTimeout, writeTimeout, tunnelRequest, url);
            if (tunnelRequest != null) {
                Util.closeQuietly(this.rawSocket);
                this.rawSocket = null;
                this.sink = null;
                this.source = null;
                eventListener.connectEnd(call, this.route.socketAddress(), this.route.proxy(), (Protocol) null);
                i++;
            } else {
                return;
            }
        }
    }

    private void connectSocket(int connectTimeout, int readTimeout, Call call, EventListener eventListener) throws IOException {
        Socket socket2;
        Proxy proxy = this.route.proxy();
        Address address = this.route.address();
        if (proxy.type() == Proxy.Type.DIRECT || proxy.type() == Proxy.Type.HTTP) {
            socket2 = address.socketFactory().createSocket();
        } else {
            socket2 = new Socket(proxy);
        }
        this.rawSocket = socket2;
        eventListener.connectStart(call, this.route.socketAddress(), proxy);
        this.rawSocket.setSoTimeout(readTimeout);
        try {
            Platform.get().connectSocket(this.rawSocket, this.route.socketAddress(), connectTimeout);
            try {
                this.source = Okio.buffer(Okio.source(this.rawSocket));
                this.sink = Okio.buffer(Okio.sink(this.rawSocket));
            } catch (NullPointerException npe) {
                if (NPE_THROW_WITH_NULL.equals(npe.getMessage())) {
                    throw new IOException(npe);
                }
            }
        } catch (ConnectException e) {
            ConnectException ce = new ConnectException("Failed to connect to " + this.route.socketAddress());
            ce.initCause(e);
            throw ce;
        }
    }

    private void establishProtocol(ConnectionSpecSelector connectionSpecSelector, Call call, EventListener eventListener) throws IOException {
        if (this.route.address().sslSocketFactory() == null) {
            this.protocol = Protocol.HTTP_1_1;
            this.socket = this.rawSocket;
            return;
        }
        eventListener.secureConnectStart(call);
        connectTls(connectionSpecSelector);
        eventListener.secureConnectEnd(call, this.handshake);
        if (this.protocol == Protocol.HTTP_2) {
            this.socket.setSoTimeout(0);
            this.http2Connection = new Http2Connection.Builder(true).socket(this.socket, this.route.address().url().host(), this.source, this.sink).listener(this).build();
            this.http2Connection.start();
        }
    }

    /* JADX WARNING: type inference failed for: r10v5, types: [java.net.Socket] */
    /* JADX WARNING: Multi-variable type inference failed */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private void connectTls(okhttp3.internal.connection.ConnectionSpecSelector r15) throws java.io.IOException {
        /*
            r14 = this;
            okhttp3.Route r10 = r14.route
            okhttp3.Address r1 = r10.address()
            javax.net.ssl.SSLSocketFactory r7 = r1.sslSocketFactory()
            r8 = 0
            r6 = 0
            java.net.Socket r10 = r14.rawSocket     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.HttpUrl r11 = r1.url()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r11 = r11.host()     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.HttpUrl r12 = r1.url()     // Catch:{ AssertionError -> 0x00bf }
            int r12 = r12.port()     // Catch:{ AssertionError -> 0x00bf }
            r13 = 1
            java.net.Socket r10 = r7.createSocket(r10, r11, r12, r13)     // Catch:{ AssertionError -> 0x00bf }
            r0 = r10
            javax.net.ssl.SSLSocket r0 = (javax.net.ssl.SSLSocket) r0     // Catch:{ AssertionError -> 0x00bf }
            r6 = r0
            okhttp3.ConnectionSpec r3 = r15.configureSecureSocket(r6)     // Catch:{ AssertionError -> 0x00bf }
            boolean r10 = r3.supportsTlsExtensions()     // Catch:{ AssertionError -> 0x00bf }
            if (r10 == 0) goto L_0x0044
            okhttp3.internal.platform.Platform r10 = okhttp3.internal.platform.Platform.get()     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.HttpUrl r11 = r1.url()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r11 = r11.host()     // Catch:{ AssertionError -> 0x00bf }
            java.util.List r12 = r1.protocols()     // Catch:{ AssertionError -> 0x00bf }
            r10.configureTlsExtensions(r6, r11, r12)     // Catch:{ AssertionError -> 0x00bf }
        L_0x0044:
            r6.startHandshake()     // Catch:{ AssertionError -> 0x00bf }
            javax.net.ssl.SSLSession r10 = r6.getSession()     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.Handshake r9 = okhttp3.Handshake.get(r10)     // Catch:{ AssertionError -> 0x00bf }
            javax.net.ssl.HostnameVerifier r10 = r1.hostnameVerifier()     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.HttpUrl r11 = r1.url()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r11 = r11.host()     // Catch:{ AssertionError -> 0x00bf }
            javax.net.ssl.SSLSession r12 = r6.getSession()     // Catch:{ AssertionError -> 0x00bf }
            boolean r10 = r10.verify(r11, r12)     // Catch:{ AssertionError -> 0x00bf }
            if (r10 != 0) goto L_0x00dc
            java.util.List r10 = r9.peerCertificates()     // Catch:{ AssertionError -> 0x00bf }
            r11 = 0
            java.lang.Object r2 = r10.get(r11)     // Catch:{ AssertionError -> 0x00bf }
            java.security.cert.X509Certificate r2 = (java.security.cert.X509Certificate) r2     // Catch:{ AssertionError -> 0x00bf }
            javax.net.ssl.SSLPeerUnverifiedException r10 = new javax.net.ssl.SSLPeerUnverifiedException     // Catch:{ AssertionError -> 0x00bf }
            java.lang.StringBuilder r11 = new java.lang.StringBuilder     // Catch:{ AssertionError -> 0x00bf }
            r11.<init>()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = "Hostname "
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.HttpUrl r12 = r1.url()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = r12.host()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = " not verified:\n    certificate: "
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = okhttp3.CertificatePinner.pin(r2)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = "\n    DN: "
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.security.Principal r12 = r2.getSubjectDN()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = r12.getName()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r12 = "\n    subjectAltNames: "
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.util.List r12 = okhttp3.internal.tls.OkHostnameVerifier.allSubjectAltNames(r2)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.StringBuilder r11 = r11.append(r12)     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r11 = r11.toString()     // Catch:{ AssertionError -> 0x00bf }
            r10.<init>(r11)     // Catch:{ AssertionError -> 0x00bf }
            throw r10     // Catch:{ AssertionError -> 0x00bf }
        L_0x00bf:
            r4 = move-exception
            boolean r10 = okhttp3.internal.Util.isAndroidGetsocknameError(r4)     // Catch:{ all -> 0x00cc }
            if (r10 == 0) goto L_0x0136
            java.io.IOException r10 = new java.io.IOException     // Catch:{ all -> 0x00cc }
            r10.<init>(r4)     // Catch:{ all -> 0x00cc }
            throw r10     // Catch:{ all -> 0x00cc }
        L_0x00cc:
            r10 = move-exception
            if (r6 == 0) goto L_0x00d6
            okhttp3.internal.platform.Platform r11 = okhttp3.internal.platform.Platform.get()
            r11.afterHandshake(r6)
        L_0x00d6:
            if (r8 != 0) goto L_0x00db
            okhttp3.internal.Util.closeQuietly((java.net.Socket) r6)
        L_0x00db:
            throw r10
        L_0x00dc:
            okhttp3.CertificatePinner r10 = r1.certificatePinner()     // Catch:{ AssertionError -> 0x00bf }
            okhttp3.HttpUrl r11 = r1.url()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r11 = r11.host()     // Catch:{ AssertionError -> 0x00bf }
            java.util.List r12 = r9.peerCertificates()     // Catch:{ AssertionError -> 0x00bf }
            r10.check((java.lang.String) r11, (java.util.List<java.security.cert.Certificate>) r12)     // Catch:{ AssertionError -> 0x00bf }
            boolean r10 = r3.supportsTlsExtensions()     // Catch:{ AssertionError -> 0x00bf }
            if (r10 == 0) goto L_0x0131
            okhttp3.internal.platform.Platform r10 = okhttp3.internal.platform.Platform.get()     // Catch:{ AssertionError -> 0x00bf }
            java.lang.String r5 = r10.getSelectedProtocol(r6)     // Catch:{ AssertionError -> 0x00bf }
        L_0x00fd:
            r14.socket = r6     // Catch:{ AssertionError -> 0x00bf }
            java.net.Socket r10 = r14.socket     // Catch:{ AssertionError -> 0x00bf }
            okio.Source r10 = okio.Okio.source((java.net.Socket) r10)     // Catch:{ AssertionError -> 0x00bf }
            okio.BufferedSource r10 = okio.Okio.buffer((okio.Source) r10)     // Catch:{ AssertionError -> 0x00bf }
            r14.source = r10     // Catch:{ AssertionError -> 0x00bf }
            java.net.Socket r10 = r14.socket     // Catch:{ AssertionError -> 0x00bf }
            okio.Sink r10 = okio.Okio.sink((java.net.Socket) r10)     // Catch:{ AssertionError -> 0x00bf }
            okio.BufferedSink r10 = okio.Okio.buffer((okio.Sink) r10)     // Catch:{ AssertionError -> 0x00bf }
            r14.sink = r10     // Catch:{ AssertionError -> 0x00bf }
            r14.handshake = r9     // Catch:{ AssertionError -> 0x00bf }
            if (r5 == 0) goto L_0x0133
            okhttp3.Protocol r10 = okhttp3.Protocol.get(r5)     // Catch:{ AssertionError -> 0x00bf }
        L_0x011f:
            r14.protocol = r10     // Catch:{ AssertionError -> 0x00bf }
            r8 = 1
            if (r6 == 0) goto L_0x012b
            okhttp3.internal.platform.Platform r10 = okhttp3.internal.platform.Platform.get()
            r10.afterHandshake(r6)
        L_0x012b:
            if (r8 != 0) goto L_0x0130
            okhttp3.internal.Util.closeQuietly((java.net.Socket) r6)
        L_0x0130:
            return
        L_0x0131:
            r5 = 0
            goto L_0x00fd
        L_0x0133:
            okhttp3.Protocol r10 = okhttp3.Protocol.HTTP_1_1     // Catch:{ AssertionError -> 0x00bf }
            goto L_0x011f
        L_0x0136:
            throw r4     // Catch:{ all -> 0x00cc }
        */
        throw new UnsupportedOperationException("Method not decompiled: okhttp3.internal.connection.RealConnection.connectTls(okhttp3.internal.connection.ConnectionSpecSelector):void");
    }

    private Request createTunnel(int readTimeout, int writeTimeout, Request tunnelRequest, HttpUrl url) throws IOException {
        Response response;
        String requestLine = "CONNECT " + Util.hostHeader(url, true) + " HTTP/1.1";
        do {
            Http1Codec tunnelConnection = new Http1Codec((OkHttpClient) null, (StreamAllocation) null, this.source, this.sink);
            this.source.timeout().timeout((long) readTimeout, TimeUnit.MILLISECONDS);
            this.sink.timeout().timeout((long) writeTimeout, TimeUnit.MILLISECONDS);
            tunnelConnection.writeRequest(tunnelRequest.headers(), requestLine);
            tunnelConnection.finishRequest();
            response = tunnelConnection.readResponseHeaders(false).request(tunnelRequest).build();
            long contentLength = HttpHeaders.contentLength(response);
            if (contentLength == -1) {
                contentLength = 0;
            }
            Source body = tunnelConnection.newFixedLengthSource(contentLength);
            Util.skipAll(body, ActivityChooserView.ActivityChooserViewAdapter.MAX_ACTIVITY_COUNT_UNLIMITED, TimeUnit.MILLISECONDS);
            body.close();
            switch (response.code()) {
                case ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION:
                    if (this.source.buffer().exhausted() && this.sink.buffer().exhausted()) {
                        return null;
                    }
                    throw new IOException("TLS tunnel buffered too many bytes!");
                case 407:
                    tunnelRequest = this.route.address().proxyAuthenticator().authenticate(this.route, response);
                    if (tunnelRequest != null) {
                        break;
                    } else {
                        throw new IOException("Failed to authenticate with proxy");
                    }
                default:
                    throw new IOException("Unexpected response code for CONNECT: " + response.code());
            }
        } while (!"close".equalsIgnoreCase(response.header("Connection")));
        return tunnelRequest;
    }

    private Request createTunnelRequest() {
        return new Request.Builder().url(this.route.address().url()).header("Host", Util.hostHeader(this.route.address().url(), true)).header("Proxy-Connection", "Keep-Alive").header("User-Agent", Version.userAgent()).build();
    }

    public boolean isEligible(Address address, @Nullable Route route2) {
        if (this.allocations.size() >= this.allocationLimit || this.noNewStreams || !Internal.instance.equalsNonHost(this.route.address(), address)) {
            return false;
        }
        if (address.url().host().equals(route().address().url().host())) {
            return true;
        }
        if (this.http2Connection == null || route2 == null || route2.proxy().type() != Proxy.Type.DIRECT || this.route.proxy().type() != Proxy.Type.DIRECT || !this.route.socketAddress().equals(route2.socketAddress()) || route2.address().hostnameVerifier() != OkHostnameVerifier.INSTANCE || !supportsUrl(address.url())) {
            return false;
        }
        try {
            address.certificatePinner().check(address.url().host(), handshake().peerCertificates());
            return true;
        } catch (SSLPeerUnverifiedException e) {
            return false;
        }
    }

    public boolean supportsUrl(HttpUrl url) {
        if (url.port() != this.route.address().url().port()) {
            return false;
        }
        if (url.host().equals(this.route.address().url().host())) {
            return true;
        }
        return this.handshake != null && OkHostnameVerifier.INSTANCE.verify(url.host(), (X509Certificate) this.handshake.peerCertificates().get(0));
    }

    public HttpCodec newCodec(OkHttpClient client, Interceptor.Chain chain, StreamAllocation streamAllocation) throws SocketException {
        if (this.http2Connection != null) {
            return new Http2Codec(client, chain, streamAllocation, this.http2Connection);
        }
        this.socket.setSoTimeout(chain.readTimeoutMillis());
        this.source.timeout().timeout((long) chain.readTimeoutMillis(), TimeUnit.MILLISECONDS);
        this.sink.timeout().timeout((long) chain.writeTimeoutMillis(), TimeUnit.MILLISECONDS);
        return new Http1Codec(client, streamAllocation, this.source, this.sink);
    }

    public RealWebSocket.Streams newWebSocketStreams(StreamAllocation streamAllocation) {
        final StreamAllocation streamAllocation2 = streamAllocation;
        return new RealWebSocket.Streams(true, this.source, this.sink) {
            public void close() throws IOException {
                streamAllocation2.streamFinished(true, streamAllocation2.codec(), -1, (IOException) null);
            }
        };
    }

    public Route route() {
        return this.route;
    }

    public void cancel() {
        Util.closeQuietly(this.rawSocket);
    }

    public Socket socket() {
        return this.socket;
    }

    public boolean isHealthy(boolean doExtensiveChecks) {
        int readTimeout;
        if (this.socket.isClosed() || this.socket.isInputShutdown() || this.socket.isOutputShutdown()) {
            return false;
        }
        if (this.http2Connection != null) {
            if (this.http2Connection.isShutdown()) {
                return false;
            }
            return true;
        } else if (!doExtensiveChecks) {
            return true;
        } else {
            try {
                readTimeout = this.socket.getSoTimeout();
                this.socket.setSoTimeout(1);
                if (this.source.exhausted()) {
                    this.socket.setSoTimeout(readTimeout);
                    return false;
                }
                this.socket.setSoTimeout(readTimeout);
                return true;
            } catch (SocketTimeoutException e) {
                return true;
            } catch (IOException e2) {
                return false;
            } catch (Throwable th) {
                this.socket.setSoTimeout(readTimeout);
                throw th;
            }
        }
    }

    public void onStream(Http2Stream stream) throws IOException {
        stream.close(ErrorCode.REFUSED_STREAM);
    }

    public void onSettings(Http2Connection connection) {
        synchronized (this.connectionPool) {
            this.allocationLimit = connection.maxConcurrentStreams();
        }
    }

    public Handshake handshake() {
        return this.handshake;
    }

    public boolean isMultiplexed() {
        return this.http2Connection != null;
    }

    public Protocol protocol() {
        return this.protocol;
    }

    public String toString() {
        Object obj;
        StringBuilder append = new StringBuilder().append("Connection{").append(this.route.address().url().host()).append(":").append(this.route.address().url().port()).append(", proxy=").append(this.route.proxy()).append(" hostAddress=").append(this.route.socketAddress()).append(" cipherSuite=");
        if (this.handshake != null) {
            obj = this.handshake.cipherSuite();
        } else {
            obj = "none";
        }
        return append.append(obj).append(" protocol=").append(this.protocol).append('}').toString();
    }
}
