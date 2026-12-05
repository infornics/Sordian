package com.infornics.sordian.modules.github.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class WebhookSignatureVerifierTest {

    private final WebhookSignatureVerifier verifier = new WebhookSignatureVerifier();

    @Test
    void isValid_matchingSignature_returnsTrue() {
        byte[] payload = "{\"action\":\"opened\"}".getBytes(StandardCharsets.UTF_8);
        String secret = "super-secret";
        String sig = "sha256=" + verifier.computeHmacSha256Hex(payload, secret);

        assertThat(verifier.isValid(payload, sig, secret)).isTrue();
    }

    @Test
    void isValid_tamperedPayloadOrWrongSecret_returnsFalse() {
        byte[] payload = "{\"action\":\"opened\"}".getBytes(StandardCharsets.UTF_8);
        String sig = "sha256=" + verifier.computeHmacSha256Hex(payload, "super-secret");

        assertThat(verifier.isValid("{\"action\":\"closed\"}".getBytes(StandardCharsets.UTF_8), sig, "super-secret"))
                .isFalse();
        assertThat(verifier.isValid(payload, sig, "wrong-secret")).isFalse();
        assertThat(verifier.isValid(payload, "invalid-prefix", "super-secret")).isFalse();
        assertThat(verifier.isValid(payload, null, "super-secret")).isFalse();
        assertThat(verifier.isValid(payload, sig, "")).isFalse();
    }
}
