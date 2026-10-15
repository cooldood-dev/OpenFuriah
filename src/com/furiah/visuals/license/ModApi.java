/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.furiah.visuals.license;

import com.furiah.visuals.license.Jws;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Collections;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;

final class ModApi {
    static final int CONNECT_TIMEOUT = 10000;
    static final int READ_TIMEOUT = 30000;
    private static final int MAX_REDIRECTS = 3;
    static final long MAX_DOWNLOAD = 0x44000000L;
    static final long MAX_OVERLAY = 0x4000000L;
    private final String base;
    private final String host;
    private static SSLSocketFactory factory;

    static String packPath(String version) throws IOException {
        return "/pack/" + ModApi.encode(version);
    }

    static String overlayPath(String version) throws IOException {
        return "/pack/" + ModApi.encode(version) + "/overlay";
    }

    ModApi(String base) {
        String h;
        this.base = base;
        try {
            URL u = new URL(base);
            h = "https".equalsIgnoreCase(u.getProtocol()) ? u.getHost().toLowerCase(Locale.ROOT) : null;
        }
        catch (IOException e) {
            h = null;
        }
        this.host = h;
    }

    boolean usable() {
        return this.host != null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    Answer post(String endpoint, JsonObject request) throws IOException {
        byte[] body = request.toString().getBytes(StandardCharsets.UTF_8);
        HttpsURLConnection c = this.open(endpoint, "POST", null, null);
        try {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream out = c.getOutputStream();){
                out.write(body);
            }
            int status = c.getResponseCode();
            InputStream in = status >= 400 ? c.getErrorStream() : c.getInputStream();
            JsonObject json = ModApi.parse(in == null ? new byte[]{} : ModApi.readAll(in, 0x100000));
            Answer answer = new Answer(status, json, ModApi.retryAfter(c));
            return answer;
        }
        finally {
            c.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    Answer download(String endpoint, String token, File part, long expectedSize, long most, Progress progress) throws IOException {
        long have;
        long l = have = part.isFile() ? part.length() : 0L;
        if (expectedSize > 0L && have > expectedSize) {
            part.delete();
            have = 0L;
        }
        if (expectedSize > 0L && have == expectedSize) {
            return null;
        }
        HttpsURLConnection c = this.open(endpoint, "GET", token, have > 0L ? "bytes=" + have + "-" : null);
        try {
            long length;
            long total;
            boolean append;
            int status = c.getResponseCode();
            if (status == 416 && have > 0L) {
                Answer answer = null;
                return answer;
            }
            if (status != 200 && status != 206) {
                InputStream err = c.getErrorStream();
                Answer answer = new Answer(status, ModApi.parse(err == null ? new byte[]{} : ModApi.readAll(err, 0x100000)), ModApi.retryAfter(c));
                return answer;
            }
            boolean bl = append = status == 206 && have > 0L && ModApi.rangeStartsAt(c.getHeaderField("Content-Range"), have);
            if (!append) {
                have = 0L;
            }
            long l2 = total = (length = c.getContentLengthLong()) >= 0L ? have + length : expectedSize;
            if (expectedSize > 0L) {
                most = expectedSize;
            }
            if (total > most) {
                throw new TooBig("the download is bigger than the website said");
            }
            InputStream in = c.getInputStream();
            FileOutputStream out = new FileOutputStream(part, append);
            try {
                int n;
                byte[] buf = new byte[65536];
                long lastReport = 0L;
                while ((n = in.read(buf)) > 0) {
                    ((OutputStream)out).write(buf, 0, n);
                    if ((have += (long)n) > most) {
                        throw new TooBig("the download is bigger than the website said");
                    }
                    long now = System.nanoTime();
                    if (progress == null || now - lastReport <= 100000000L) continue;
                    lastReport = now;
                    progress.at(have, total);
                }
            }
            finally {
                ((OutputStream)out).close();
                in.close();
            }
            if (progress != null) {
                progress.at(have, total);
            }
            if (total > 0L && have < total) {
                throw new IOException("the download ended early (" + have + " of " + total + " bytes)");
            }
            Answer answer = null;
            return answer;
        }
        finally {
            c.disconnect();
        }
    }

    private HttpsURLConnection open(String endpoint, String method, String token, String range) throws IOException {
        if (this.host == null) {
            throw new IOException("the Mod API's address isn't an HTTPS one");
        }
        URL url = new URL(this.base + endpoint);
        int hop = 0;
        while (true) {
            if (!"https".equalsIgnoreCase(url.getProtocol()) || !this.host.equals(url.getHost().toLowerCase(Locale.ROOT))) {
                throw new IOException("refused to go to " + url.getProtocol() + "://" + url.getHost() + " (only " + this.host + ")");
            }
            HttpsURLConnection c = (HttpsURLConnection)url.openConnection();
            c.setSSLSocketFactory(ModApi.socketFactory());
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setConnectTimeout(10000);
            c.setReadTimeout(30000);
            c.setRequestMethod(method);
            if ("POST".equals(method)) {
                c.setRequestProperty("Accept", "application/json");
            }
            c.setRequestProperty("User-Agent", "FuriahsVisuals/1.3.0");
            if (token != null) {
                c.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (range != null) {
                c.setRequestProperty("Range", range);
            }
            if (!"GET".equals(method)) {
                return c;
            }
            int status = c.getResponseCode();
            if (status < 300 || status >= 400 || status == 304) {
                return c;
            }
            String location = c.getHeaderField("Location");
            c.disconnect();
            if (location == null || hop >= 3) {
                throw new IOException("too many redirects, or one without a destination");
            }
            url = new URL(url, location);
            ++hop;
        }
    }

    private static synchronized SSLSocketFactory socketFactory() throws IOException {
        if (factory == null) {
            try {
                TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                tmf.init((KeyStore)null);
                SSLContext ctx = SSLContext.getInstance("TLS");
                ctx.init(null, tmf.getTrustManagers(), null);
                factory = new Checked(ctx.getSocketFactory());
            }
            catch (GeneralSecurityException e) {
                throw new IOException("HTTPS isn't available (" + e + ")");
            }
        }
        return factory;
    }

    private static boolean rangeStartsAt(String contentRange, long at) {
        if (contentRange == null || !contentRange.startsWith("bytes ")) {
            return false;
        }
        int dash = contentRange.indexOf(45);
        try {
            return dash > 6 && Long.parseLong(contentRange.substring(6, dash).trim()) == at;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    private static long retryAfter(HttpURLConnection c) {
        String s = c.getHeaderField("Retry-After");
        if (s == null) {
            return -1L;
        }
        try {
            return Math.max(0L, Long.parseLong(s.trim()));
        }
        catch (NumberFormatException e) {
            return -1L;
        }
    }

    private static String encode(String s) throws IOException {
        return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] readAll(InputStream in, int max) throws IOException {
        try {
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            while ((n = in.read(buf)) > 0) {
                if (out.size() + n > max) {
                    throw new IOException("the answer is too long");
                }
                out.write(buf, 0, n);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
        finally {
            in.close();
        }
    }

    private static JsonObject parse(byte[] bytes) {
        if (bytes.length == 0) {
            return null;
        }
        try {
            JsonElement e = new JsonParser().parse(new String(bytes, StandardCharsets.UTF_8));
            return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
        }
        catch (RuntimeException e) {
            return null;
        }
    }

    private static final class Checked
    extends SSLSocketFactory {
        private final SSLSocketFactory f;

        Checked(SSLSocketFactory f) {
            this.f = f;
        }

        private static Socket check(Socket s, String host) {
            if (s instanceof SSLSocket) {
                SSLParameters p = ((SSLSocket)s).getSSLParameters();
                p.setEndpointIdentificationAlgorithm("HTTPS");
                SNIHostName name = Checked.serverName(host);
                if (name != null) {
                    p.setServerNames(Collections.singletonList(name));
                }
                ((SSLSocket)s).setSSLParameters(p);
            }
            return s;
        }

        static SNIHostName serverName(String host) {
            if (host == null || host.indexOf(58) >= 0 || host.matches("[0-9.]+")) {
                return null;
            }
            try {
                return new SNIHostName(host);
            }
            catch (IllegalArgumentException e) {
                return null;
            }
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return this.f.getDefaultCipherSuites();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return this.f.getSupportedCipherSuites();
        }

        @Override
        public Socket createSocket(Socket s, String host, int port, boolean autoClose) throws IOException {
            return Checked.check(this.f.createSocket(s, host, port, autoClose), host);
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return Checked.check(this.f.createSocket(host, port), host);
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress local, int localPort) throws IOException {
            return Checked.check(this.f.createSocket(host, port, local, localPort), host);
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            return Checked.check(this.f.createSocket(host, port), null);
        }

        @Override
        public Socket createSocket(InetAddress host, int port, InetAddress local, int localPort) throws IOException {
            return Checked.check(this.f.createSocket(host, port, local, localPort), null);
        }
    }

    static final class TooBig
    extends IOException {
        TooBig(String message) {
            super(message);
        }
    }

    static interface Progress {
        public void at(long var1, long var3);
    }

    static final class Answer {
        final int status;
        final JsonObject body;
        final String error;
        final String message;
        final long retryAfter;

        Answer(int status, JsonObject body, long retryAfter) {
            this.status = status;
            this.body = body;
            this.error = body == null ? null : Jws.str(body, "error");
            this.message = body == null ? null : Jws.str(body, "message");
            this.retryAfter = retryAfter;
        }

        boolean ok() {
            return this.status >= 200 && this.status < 300 && this.error == null && this.body != null;
        }
    }
}

