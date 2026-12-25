package com.clt.common.security;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/** Loads RSA keys from PEM files (PKCS#8 private / X.509 public). */
public final class PemKeys {

    private PemKeys() {}

    public static PublicKey publicKey(Path pem) {
        try {
            return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(read(pem)));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load public key: " + pem, e);
        }
    }

    public static PrivateKey privateKey(Path pem) {
        try {
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(read(pem)));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load private key: " + pem, e);
        }
    }

    private static byte[] read(Path pem) throws Exception {
        return Base64.getMimeDecoder().decode(Files.readString(pem).replaceAll("-----[A-Z ]+-----", "").trim());
    }
}
