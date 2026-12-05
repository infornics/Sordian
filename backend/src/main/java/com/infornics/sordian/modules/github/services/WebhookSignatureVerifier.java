package com.infornics.sordian.modules.github.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

/**
 * Verifies GitHub webhook {@code X-Hub-Signature-256} headers using HMAC-SHA256
 * and constant-time comparison.
 */
@Component
public class WebhookSignatureVerifier {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String SIGNATURE_PREFIX = "sha256=";

    /**
     * Verifies that {@code signatureHeader} matches {@code sha256=<hex>} of {@code payload}
     * signed with {@code secret}.
     */
    public boolean isValid(byte[] payload, String signatureHeader, String secret) {
        if (payload == null || signatureHeader == null || secret == null || secret.isBlank()) {
            return false;
        }
        if (!signatureHeader.startsWith(SIGNATURE_PREFIX)) {
            return false;
        }

        String expectedHex = computeHmacSha256Hex(payload, secret);
        String providedHex = signatureHeader.substring(SIGNATURE_PREFIX.length());

        return MessageDigest.isEqual(
                expectedHex.getBytes(StandardCharsets.UTF_8),
                providedHex.toLowerCase().getBytes(StandardCharsets.UTF_8));
    }

    public String computeHmacSha256Hex(byte[] payload, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            byte[] digest = mac.doFinal(payload);
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 webhook signature", e);
        }
    }
}
