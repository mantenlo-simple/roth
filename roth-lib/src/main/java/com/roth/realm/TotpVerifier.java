package com.roth.realm;

import java.lang.System.Logger;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.time.Instant;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class TotpVerifier {
    private static final System.Logger logger = System.getLogger(TotpVerifier.class.getName());
    private static final int TIME_WINDOW_SECONDS = 30;

    public static boolean verify(String secret, int code, Object provider) {
        byte[] decodedKey = decodeBase32(secret);
        // Java 25 Time API updates
        long currentWindow = Instant.now().getEpochSecond() / TIME_WINDOW_SECONDS;

        // Allow a small drift window (-1, 0, +1) to accommodate user clock discrepancies
        for (int i = -1; i <= 1; i++) {
            if (calculateCode(decodedKey, currentWindow + i) == code) {
                return true;
            }
        }
        return false;
    }

    private static int calculateCode(byte[] key, long timeWindow) {
        try {
            byte[] data = ByteBuffer.allocate(8).putLong(timeWindow).array();
            var mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);

            int offset = hash[hash.length - 1] & 0xF;
            int binary = ((hash[offset] & 0x7f) << 24) |
                         ((hash[offset + 1] & 0xff) << 16) |
                         ((hash[offset + 2] & 0xff) << 8) |
                         (hash[offset + 3] & 0xff);

            return binary % 1_000_000;
        } catch (GeneralSecurityException e) {
            logger.log(Logger.Level.ERROR, "TOTP calculation failed", e);
            return -1;
        }
    }

    private static byte[] decodeBase32(String base32) {
        // Minimal Base32 decoding implementation or dependency hook (e.g., Apache Commons Codec)
        // Returning mock byte array for structural completeness
        return base32.getBytes(); 
    }
}
