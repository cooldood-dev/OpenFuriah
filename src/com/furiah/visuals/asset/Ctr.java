/*
 * Decompiled with CFR 0.152.
 */
package com.furiah.visuals.asset;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.Key;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

final class Ctr {
    static final int KEY_NONCE = 24;

    private Ctr() {
    }

    static SecretKeySpec key(byte[] keyNonce) {
        return new SecretKeySpec(keyNonce, 0, 16, "AES");
    }

    static byte[] nonce(byte[] keyNonce) {
        byte[] n = new byte[8];
        System.arraycopy(keyNonce, 16, n, 0, 8);
        return n;
    }

    static Cipher at(SecretKeySpec key, byte[] nonce, long position) throws IOException {
        byte[] iv = new byte[16];
        System.arraycopy(nonce, 0, iv, 0, 8);
        long block = position >>> 4;
        for (int i = 0; i < 8; ++i) {
            iv[15 - i] = (byte)(block >>> 8 * i);
        }
        try {
            Cipher c = Cipher.getInstance("AES/CTR/NoPadding");
            c.init(2, (Key)key, new IvParameterSpec(iv));
            int skip = (int)(position & 0xFL);
            if (skip > 0) {
                c.update(new byte[skip]);
            }
            return c;
        }
        catch (GeneralSecurityException e) {
            throw new IOException("AES-CTR isn't available (" + e + ")");
        }
    }

    static byte[] crypt(byte[] keyNonce, byte[] data) throws IOException {
        Cipher c = Ctr.at(Ctr.key(keyNonce), Ctr.nonce(keyNonce), 0L);
        byte[] out = new byte[data.length];
        try {
            int n = c.update(data, 0, data.length, out, 0);
            if (n != data.length) {
                throw new IOException("AES-CTR gave " + n + " of " + data.length + " bytes");
            }
        }
        catch (GeneralSecurityException e) {
            throw new IOException("AES-CTR failed (" + e + ")");
        }
        return out;
    }
}

