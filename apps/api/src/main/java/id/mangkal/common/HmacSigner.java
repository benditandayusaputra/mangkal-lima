package id.mangkal.common;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class HmacSigner {

    public static final String SHA256 = "HmacSHA256";
    public static final String SHA512 = "HmacSHA512";

    private final SecretKeySpec key;

    public HmacSigner(String secret) {
        this(secret, SHA256);
    }

    public HmacSigner(String secret, String algorithm) {
        this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm);
    }

    public String signHex(byte[] message) {
        try {
            Mac mac = Mac.getInstance(key.getAlgorithm());
            mac.init(key);
            return HexFormat.of().formatHex(mac.doFinal(message));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(key.getAlgorithm() + " is required by the Java platform", exception);
        }
    }

    public String signHex(String message) {
        return signHex(message.getBytes(StandardCharsets.UTF_8));
    }

    public boolean verifyHex(byte[] message, String signatureHex) {
        byte[] expected = signHex(message).getBytes(StandardCharsets.US_ASCII);
        byte[] actual = signatureHex.getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, actual);
    }
}
