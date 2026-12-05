package com.infornics.sordian.modules.github.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class GitHubJwtGeneratorTest {

    @Test
    void generateJwt_producesValidRs256Token() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();

        String pkcs8Base64 = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
        String pem = "-----BEGIN PRIVATE KEY-----\n" + pkcs8Base64 + "\n-----END PRIVATE KEY-----";

        Instant fixedNow = Instant.parse("2026-12-05T10:00:00Z");
        GitHubJwtGenerator generator = new GitHubJwtGenerator(Clock.fixed(fixedNow, ZoneOffset.UTC));

        String jwt = generator.generateJwt("123456", pem);
        String[] parts = jwt.split("\\.");
        assertThat(parts).hasSize(3);

        String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        assertThat(headerJson).isEqualTo("{\"alg\":\"RS256\",\"typ\":\"JWT\"}");
        assertThat(payloadJson).contains("\"iss\":\"123456\"");
        assertThat(payloadJson).contains("\"iat\":" + fixedNow.minusSeconds(60).getEpochSecond());
        assertThat(payloadJson).contains("\"exp\":" + fixedNow.plusSeconds(540).getEpochSecond());

        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(keyPair.getPublic());
        verifier.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8));
        assertThat(verifier.verify(Base64.getUrlDecoder().decode(parts[2]))).isTrue();
    }

    @Test
    void generateJwt_blankInputs_throwsIllegalArgumentException() {
        GitHubJwtGenerator generator = new GitHubJwtGenerator();
        assertThatThrownBy(() -> generator.generateJwt("", "pem"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> generator.generateJwt("123", " "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
