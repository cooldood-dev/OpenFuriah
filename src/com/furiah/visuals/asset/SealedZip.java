/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.asset;

import com.furiah.visuals.asset.Ctr;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

final class SealedZip
implements Closeable {
    private static final long MAX_DIRECTORY = 0x2000000L;
    private final Source source;
    private final List<Entry> entries;
    private final Map<String, Entry> byName;
    private final long dataEnd;

    private SealedZip(Source source, List<Entry> entries, long dataEnd) {
        this.source = source;
        this.entries = Collections.unmodifiableList(entries);
        HashMap<String, Entry> m = new HashMap<String, Entry>();
        for (Entry e : entries) {
            if (m.containsKey(e.name)) continue;
            m.put(e.name, e);
        }
        this.byName = m;
        this.dataEnd = dataEnd;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static SealedZip open(Source source) throws IOException {
        boolean ok = false;
        try {
            SealedZip z = SealedZip.read(source);
            ok = true;
            SealedZip sealedZip = z;
            return sealedZip;
        }
        finally {
            if (!ok) {
                source.close();
            }
        }
    }

    private static SealedZip read(Source s) throws IOException {
        int c;
        int x;
        int n;
        long length = s.length();
        if (length < 22L) {
            throw new ZipException("too short for a zip");
        }
        int tailLength = (int)Math.min(length, 65557L);
        byte[] tail = new byte[tailLength];
        s.read(length - (long)tailLength, tail, 0, tailLength);
        int at = -1;
        for (int i = tailLength - 22; i >= 0; --i) {
            if (SealedZip.u32(tail, i) != 101010256L || i + 22 + SealedZip.u16(tail, i + 20) != tailLength) continue;
            at = i;
            break;
        }
        if (at < 0) {
            throw new ZipException("no end of central directory");
        }
        int count = SealedZip.u16(tail, at + 10);
        long cdSize = SealedZip.u32(tail, at + 12);
        long cdOffset = SealedZip.u32(tail, at + 16);
        long eocd = length - (long)tailLength + (long)at;
        if (SealedZip.u16(tail, at + 4) != 0 || SealedZip.u16(tail, at + 6) != 0 || SealedZip.u16(tail, at + 8) != count || count == 65535 || cdSize == 0xFFFFFFFFL || cdOffset == 0xFFFFFFFFL) {
            throw new ZipException("a zip64 or spanned zip");
        }
        if (cdOffset + cdSize > eocd || cdSize > 0x2000000L) {
            throw new ZipException("its central directory is out of place");
        }
        byte[] cd = new byte[(int)cdSize];
        s.read(cdOffset, cd, 0, cd.length);
        ArrayList<Entry> list = new ArrayList<Entry>();
        for (int p = 0; p < cd.length; p += 46 + n + x + c) {
            if (p + 46 > cd.length || SealedZip.u32(cd, p) != 33639248L) {
                throw new ZipException("a damaged central directory");
            }
            int flags = SealedZip.u16(cd, p + 8);
            int method = SealedZip.u16(cd, p + 10);
            long compressed = SealedZip.u32(cd, p + 20);
            long size = SealedZip.u32(cd, p + 24);
            long local = SealedZip.u32(cd, p + 42);
            n = SealedZip.u16(cd, p + 28);
            if (p + 46 + n + (x = SealedZip.u16(cd, p + 30)) + (c = SealedZip.u16(cd, p + 32)) > cd.length) {
                throw new ZipException("a damaged central directory");
            }
            String name = new String(cd, p + 46, n, StandardCharsets.UTF_8);
            if ((flags & 1) != 0) {
                throw new ZipException(name + " is encrypted the zip way");
            }
            if (method != 0 && method != 8) {
                throw new ZipException(name + " uses compression method " + method);
            }
            if (compressed == 0xFFFFFFFFL || size == 0xFFFFFFFFL || local == 0xFFFFFFFFL) {
                throw new ZipException("a zip64 entry (" + name + ")");
            }
            if (local + 30L + compressed > cdOffset) {
                throw new ZipException(name + " runs into the central directory");
            }
            list.add(new Entry(name, method, compressed, size, local));
        }
        if (list.size() != count) {
            throw new ZipException("its central directory has " + list.size() + " entries, its end says " + count);
        }
        return new SealedZip(s, list, cdOffset);
    }

    List<Entry> entries() {
        return this.entries;
    }

    Entry entry(String name) {
        return this.byName.get(name);
    }

    InputStream open(Entry e) throws IOException {
        byte[] h = new byte[30];
        this.source.read(e.localOffset, h, 0, 30);
        if (SealedZip.u32(h, 0) != 67324752L) {
            throw new ZipException(e.name + " has no local header");
        }
        long data = e.localOffset + 30L + (long)SealedZip.u16(h, 26) + (long)SealedZip.u16(h, 28);
        if (data + e.compressedSize > this.dataEnd) {
            throw new ZipException(e.name + " runs into the central directory");
        }
        InputStream raw = this.source.stream(data, e.compressedSize);
        return e.method == 0 ? raw : new Inflating(raw);
    }

    @Override
    public void close() {
        this.source.close();
    }

    private static int u16(byte[] b, int at) {
        return b[at] & 0xFF | (b[at + 1] & 0xFF) << 8;
    }

    private static long u32(byte[] b, int at) {
        return ((long)SealedZip.u16(b, at) | (long)SealedZip.u16(b, at + 2) << 16) & 0xFFFFFFFFL;
    }

    private static final class Inflating
    extends InflaterInputStream {
        private boolean eof;
        private boolean ended;

        Inflating(InputStream in) {
            super(in, new Inflater(true), 8192);
        }

        @Override
        protected void fill() throws IOException {
            if (this.eof) {
                throw new EOFException("the entry's compressed data ends early");
            }
            this.len = this.in.read(this.buf, 0, this.buf.length);
            if (this.len == -1) {
                this.buf[0] = 0;
                this.len = 1;
                this.eof = true;
            }
            this.inf.setInput(this.buf, 0, this.len);
        }

        @Override
        public void close() throws IOException {
            if (!this.ended) {
                this.ended = true;
                this.inf.end();
                super.close();
            }
        }
    }

    static final class Bytes
    extends Source {
        private final byte[] data;

        Bytes(byte[] data) {
            this.data = data;
        }

        @Override
        long length() {
            return this.data.length;
        }

        @Override
        void read(long position, byte[] b, int off, int len) throws IOException {
            if (position < 0L || position + (long)len > (long)this.data.length) {
                throw new EOFException("past the end of the data");
            }
            System.arraycopy(this.data, (int)position, b, off, len);
        }

        @Override
        InputStream stream(long position, long len) throws IOException {
            if (position < 0L || position + len > (long)this.data.length) {
                throw new EOFException("past the end of the data");
            }
            return new ByteArrayInputStream(this.data, (int)position, (int)len);
        }
    }

    static final class EncryptedFile
    extends Source {
        private final RandomAccessFile file;
        private final long length;
        private final SecretKeySpec key;
        private final byte[] nonce;

        EncryptedFile(File f, byte[] keyNonce) throws IOException {
            if (keyNonce == null || keyNonce.length != 24) {
                throw new IOException("no key for it");
            }
            this.key = Ctr.key(keyNonce);
            this.nonce = Ctr.nonce(keyNonce);
            this.file = new RandomAccessFile(f, "r");
            this.length = this.file.length();
        }

        @Override
        long length() {
            return this.length;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        private void raw(long position, byte[] b, int off, int len) throws IOException {
            if (position < 0L || position + (long)len > this.length) {
                throw new EOFException("past the end of the file");
            }
            RandomAccessFile randomAccessFile = this.file;
            synchronized (randomAccessFile) {
                this.file.seek(position);
                this.file.readFully(b, off, len);
            }
        }

        @Override
        void read(long position, byte[] b, int off, int len) throws IOException {
            byte[] enc = new byte[len];
            this.raw(position, enc, 0, len);
            EncryptedFile.decrypt(Ctr.at(this.key, this.nonce, position), enc, len, b, off);
        }

        @Override
        InputStream stream(final long position, final long len) throws IOException {
            final Cipher c = Ctr.at(this.key, this.nonce, position);
            return new InputStream(){
                private long at;
                private final long end;
                private final byte[] enc;
                {
                    this.at = position;
                    this.end = position + len;
                    this.enc = new byte[(int)Math.min(65536L, Math.max(1L, len))];
                }

                @Override
                public int read(byte[] b, int off, int n) throws IOException {
                    long left = this.end - this.at;
                    if (left <= 0L) {
                        return -1;
                    }
                    int k = (int)Math.min((long)Math.min(n, this.enc.length), left);
                    if (k <= 0) {
                        return 0;
                    }
                    this.raw(this.at, this.enc, 0, k);
                    EncryptedFile.decrypt(c, this.enc, k, b, off);
                    this.at += (long)k;
                    return k;
                }

                @Override
                public int read() throws IOException {
                    byte[] one = new byte[1];
                    return this.read(one, 0, 1) < 0 ? -1 : one[0] & 0xFF;
                }

                @Override
                public int available() {
                    return (int)Math.min(Integer.MAX_VALUE, this.end - this.at);
                }
            };
        }

        private static void decrypt(Cipher c, byte[] enc, int len, byte[] out, int off) throws IOException {
            try {
                if (c.update(enc, 0, len, out, off) != len) {
                    throw new IOException("AES-CTR fell behind");
                }
            }
            catch (GeneralSecurityException e) {
                throw new IOException("AES-CTR failed (" + e + ")");
            }
        }

        @Override
        public void close() {
            try {
                this.file.close();
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    static abstract class Source
    implements Closeable {
        Source() {
        }

        abstract long length();

        abstract void read(long var1, byte[] var3, int var4, int var5) throws IOException;

        abstract InputStream stream(long var1, long var3) throws IOException;

        @Override
        public void close() {
        }
    }

    static final class Entry {
        final String name;
        final int method;
        final long compressedSize;
        final long size;
        final long localOffset;

        Entry(String name, int method, long compressedSize, long size, long localOffset) {
            this.name = name;
            this.method = method;
            this.compressedSize = compressedSize;
            this.size = size;
            this.localOffset = localOffset;
        }

        boolean isDirectory() {
            return this.name.endsWith("/");
        }
    }
}

