/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.module.watermark.data;

import com.furiah.visuals.core.FuriahsVisuals;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Map;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

public final class TrustedHttp {
    private static final String[] BUNDLED = new String[]{"isrg-root-x1.pem", "isrg-root-x2.pem", "gts-root-r1.pem", "gts-root-r3.pem", "gts-root-r4.pem"};
    private static final int MAX_BYTES = 524288;
    private static SSLSocketFactory factory;
    private static boolean failed;

    private TrustedHttp() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static synchronized SSLSocketFactory factory() {
        if (factory == null && !failed) {
            try {
                KeyStore store = KeyStore.getInstance(KeyStore.getDefaultType());
                store.load(null, null);
                TrustManagerFactory defaults = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                defaults.init((KeyStore)null);
                int n = 0;
                for (TrustManager tm : defaults.getTrustManagers()) {
                    if (!(tm instanceof X509TrustManager)) continue;
                    for (X509Certificate c : ((X509TrustManager)tm).getAcceptedIssuers()) {
                        store.setCertificateEntry("jvm-" + n++, c);
                    }
                }
                CertificateFactory cf = CertificateFactory.getInstance("X.509");
                for (String name : BUNDLED) {
                    InputStream in = TrustedHttp.class.getResourceAsStream("/assets/furiahsvisuals/certs/" + name);
                    if (in == null) continue;
                    try {
                        store.setCertificateEntry("bundled-" + name, cf.generateCertificate(in));
                    }
                    finally {
                        in.close();
                    }
                }
                TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                tmf.init(store);
                SSLContext ctx = SSLContext.getInstance("TLS");
                ctx.init(null, tmf.getTrustManagers(), null);
                factory = ctx.getSocketFactory();
            }
            catch (Exception e) {
                failed = true;
                FuriahsVisuals.LOG.warn("WaterMark: own HTTPS trust store unavailable, using the JVM's", (Throwable)e);
            }
        }
        return factory;
    }

    public static String get(String url) throws IOException {
        return new String(TrustedHttp.getBytes(url, "application/json", 524288), StandardCharsets.UTF_8);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static byte[] getBytes(String url, String accept, int maxBytes) throws IOException {
        HttpURLConnection c = TrustedHttp.open(url);
        c.setRequestProperty("Accept", accept);
        try {
            int code = c.getResponseCode();
            if (code != 200) {
                throw new IOException("HTTP " + code);
            }
            byte[] byArray = TrustedHttp.readAll(c.getInputStream(), maxBytes);
            return byArray;
        }
        finally {
            c.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Answer request(String url, int connectMs, int readMs, int maxBytes) throws IOException {
        if (!url.startsWith("https://")) {
            throw new IOException("only https");
        }
        HttpURLConnection c = TrustedHttp.open(url);
        c.setConnectTimeout(connectMs);
        c.setReadTimeout(readMs);
        c.setRequestProperty("Accept", "*/*");
        try {
            int code = c.getResponseCode();
            int retry = 0;
            String ra = c.getHeaderField("Retry-After");
            if (ra != null) {
                try {
                    retry = Integer.parseInt(ra.trim());
                }
                catch (NumberFormatException ignored) {
                    retry = 0;
                }
            }
            InputStream in = code >= 400 ? c.getErrorStream() : (code == 204 ? null : c.getInputStream());
            byte[] body = in == null ? new byte[]{} : TrustedHttp.readAll(in, maxBytes);
            Answer answer = new Answer(code, retry, body);
            return answer;
        }
        finally {
            c.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Answer postMultipart(String url, String host, String authorization, Map<String, String> fields, String fileField, String fileName, String fileType, byte[] file, int connectMs, int readMs, int maxBytes) throws IOException {
        URL u = new URL(url);
        if (!"https".equals(u.getProtocol()) || !host.equalsIgnoreCase(u.getHost())) {
            throw new IOException("only https to " + host);
        }
        String boundary = "----FuriahsVisuals" + Long.toHexString(new SecureRandom().nextLong());
        ByteArrayOutputStream body = new ByteArrayOutputStream(file.length + 512);
        for (Map.Entry<String, String> f : fields.entrySet()) {
            body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + f.getKey() + "\"\r\n\r\n" + f.getValue() + "\r\n").getBytes(StandardCharsets.UTF_8));
        }
        body.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + fileField + "\"; filename=\"" + fileName + "\"\r\nContent-Type: " + fileType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        body.write(file);
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        byte[] data = body.toByteArray();
        HttpURLConnection c = TrustedHttp.open(url);
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(connectMs);
        c.setReadTimeout(readMs);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
        c.setRequestProperty("Accept", "application/json");
        if (authorization != null) {
            c.setRequestProperty("Authorization", authorization);
        }
        c.setFixedLengthStreamingMode(data.length);
        try {
            try (OutputStream out = c.getOutputStream();){
                out.write(data);
            }
            int code = c.getResponseCode();
            int retry = 0;
            String ra = c.getHeaderField("Retry-After");
            if (ra != null) {
                try {
                    retry = Integer.parseInt(ra.trim());
                }
                catch (NumberFormatException ignored) {
                    retry = 0;
                }
            }
            InputStream in = code >= 400 ? c.getErrorStream() : (code == 204 ? null : c.getInputStream());
            Answer answer = new Answer(code, retry, in == null ? new byte[]{} : TrustedHttp.readAll(in, maxBytes));
            return answer;
        }
        finally {
            c.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Response postForm(String url, Map<String, String> form) throws IOException {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, String> e : form.entrySet()) {
            if (b.length() > 0) {
                b.append('&');
            }
            b.append(URLEncoder.encode(e.getKey(), "UTF-8")).append('=').append(URLEncoder.encode(e.getValue(), "UTF-8"));
        }
        byte[] data = b.toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection c = TrustedHttp.open(url);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        c.setRequestProperty("Accept", "application/json");
        c.setFixedLengthStreamingMode(data.length);
        try {
            try (OutputStream out = c.getOutputStream();){
                out.write(data);
            }
            int code = c.getResponseCode();
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            String body = in == null ? "" : new String(TrustedHttp.readAll(in, 524288), StandardCharsets.UTF_8);
            Response response = new Response(code, body);
            return response;
        }
        finally {
            c.disconnect();
        }
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection)new URL(url).openConnection();
        if (c instanceof HttpsURLConnection && TrustedHttp.factory() != null) {
            ((HttpsURLConnection)c).setSSLSocketFactory(TrustedHttp.factory());
        }
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setInstanceFollowRedirects(true);
        c.setUseCaches(false);
        c.setRequestProperty("User-Agent", "FuriahsVisuals/1.3.0 (Minecraft mod)");
        return c;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] readAll(InputStream in, int maxBytes) throws IOException {
        try {
            int r;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            while ((r = in.read(buf)) > 0) {
                out.write(buf, 0, r);
                if (out.size() <= maxBytes) continue;
                throw new IOException("answer too large");
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
        finally {
            in.close();
        }
    }

    public static final class Response {
        public final int status;
        public final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }
    }

    public static final class Answer {
        public final int status;
        public final int retryAfter;
        public final byte[] body;

        public Answer(int status, int retryAfter, byte[] body) {
            this.status = status;
            this.retryAfter = retryAfter;
            this.body = body;
        }
    }
}

