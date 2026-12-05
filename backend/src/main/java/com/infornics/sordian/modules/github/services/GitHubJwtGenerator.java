package com.infornics.sordian.modules.github.services;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import org.springframework.stereotype.Component;

/**
 * Generates RS256-signed JWTs for authenticating as a GitHub App using a PKCS#8 private key.
 */
@Component
public class GitHubJwtGenerator {

    private static final Base64.Encoder BASE64_URL = Base64.getUrlEncoder().withoutPadding();
    private static final String HEADER_JSON = "{\"alg\":\"RS256\",\"typ\":\"JWT\"}";

    private final Clock clock;

    public GitHubJwtGenerator() {
        this(Clock.systemUTC());
    }

    public GitHubJwtGenerator(Clock clock) {
        this.clock = clock;
    }

    /**
     * Generates a short-lived RS256 JWT (valid for 9 minutes, issued 60s in the past for clock drift).
     *
     * @param appId         the GitHub App ID
     * @param privateKeyPem PKCS#8 PEM-encoded RSA private key
     * @return signed JWT string
     */
    public String generateJwt(String appId, String privateKeyPem) {
        if (appId == null || appId.isBlank()) {
            throw new IllegalArgumentException("GitHub App ID must not be blank");
        }
        if (privateKeyPem == null || privateKeyPem.isBlank()) {
            throw new IllegalArgumentException("GitHub App private key PEM must not be blank");
        }

        Instant now = clock.instant();
        long iat = now.minusSeconds(60).getEpochSecond();
        long exp = now.plusSeconds(540).getEpochSecond();

        String payloadJson = String.format("{\"iat\":%d,\"exp\":%d,\"iss\":\"%s\"}", iat, exp, appId.trim());

        String encodedHeader = BASE64_URL.encodeToString(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = BASE64_URL.encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signingInput = encodedHeader + "." + encodedPayload;

        byte[] signatureBytes = signRs256(signingInput, parsePkcs8PrivateKey(privateKeyPem));
        String encodedSignature = BASE64_URL.encodeToString(signatureBytes);

        return signingInput + "." + encodedSignature;
    }

    private PrivateKey parsePkcs8PrivateKey(String pem) {
        try {
            String normalized = pem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");
            byte[] keyBytes = Base64.getDecoder().decode(normalized);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse PKCS#8 private key", e);
        }
    }

    private byte[] signRs256(String signingInput, PrivateKey privateKey) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(signingInput.getBytes(StandardCharsets.UTF_8));
            return signature.sign();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign GitHub App JWT with RS256", e);
        }
    }
}
