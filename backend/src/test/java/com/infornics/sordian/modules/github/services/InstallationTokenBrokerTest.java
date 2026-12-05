package com.infornics.sordian.modules.github.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.infornics.sordian.modules.github.config.GitHubAppProperties;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class InstallationTokenBrokerTest {

    private MockRestServiceServer mockServer;
    private AtomicReference<Instant> currentTime;
    private InstallationTokenBroker broker;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        String pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";

        GitHubAppProperties props = new GitHubAppProperties();
        props.setAppId("999");
        props.setPrivateKeyPem(pem);
        props.setApiBaseUrl("https://api.github.com");
        props.setTokenRefreshBufferSeconds(300);

        currentTime = new AtomicReference<>(Instant.parse("2026-12-05T10:00:00Z"));
        Clock mutableClock = new Clock() {
            @Override public ZoneId getZone() { return ZoneOffset.UTC; }
            @Override public Clock withZone(ZoneId zone) { return this; }
            @Override public Instant instant() { return currentTime.get(); }
        };

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        broker = new InstallationTokenBroker(props, new GitHubJwtGenerator(mutableClock), builder.build(), mutableClock);
    }

    @Test
    void getInstallationToken_cachesAndRefreshesFiveMinutesBeforeExpiry() {
        mockServer.expect(requestTo("https://api.github.com/app/installations/42/access_tokens"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, org.hamcrest.Matchers.startsWith("Bearer ")))
                .andRespond(withSuccess(
                        "{\"token\":\"ghs_first_token\",\"expires_at\":\"2026-12-05T11:00:00Z\"}",
                        MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("https://api.github.com/app/installations/42/access_tokens"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"token\":\"ghs_second_token\",\"expires_at\":\"2026-12-05T12:00:00Z\"}",
                        MediaType.APPLICATION_JSON));

        // First call fetches token
        assertThat(broker.getInstallationToken(42L)).isEqualTo("ghs_first_token");

        // 50 minutes later (10 minutes before expiry) -> still served from cache
        currentTime.set(Instant.parse("2026-12-05T10:50:00Z"));
        assertThat(broker.getInstallationToken(42L)).isEqualTo("ghs_first_token");

        // 55 minutes later (exactly 5 minutes before expiry) -> triggers refresh
        currentTime.set(Instant.parse("2026-12-05T10:55:00Z"));
        assertThat(broker.getInstallationToken(42L)).isEqualTo("ghs_second_token");

        mockServer.verify();
    }
}
