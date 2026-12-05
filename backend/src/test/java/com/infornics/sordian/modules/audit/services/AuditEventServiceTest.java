package com.infornics.sordian.modules.audit.services;

import static org.assertj.core.api.Assertions.assertThat;

import com.infornics.sordian.modules.audit.models.AuditEvent;
import com.infornics.sordian.modules.audit.repositories.AuditEventRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(AuditEventService.class)
class AuditEventServiceTest {

    @Autowired
    private AuditEventService auditEventService;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Test
    void record_scrubsSecretsAndPersistsAuditEvent() {
        UUID repoId = UUID.randomUUID();
        String rawPayload = "{\"authorization\":\"Bearer eyJhbGciOiJSUzI1NiJ9.abc\",\"token\":\"ghs_secret123\","
                + "\"privateKey\":\"-----BEGIN PRIVATE KEY-----\\nMIIE...\\n-----END PRIVATE KEY-----\"}";

        AuditEvent saved = auditEventService.record(
                "corr-1", "rachit", "PR_MERGE", repoId, rawPayload, "127.0.0.1");

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPayload()).doesNotContain("eyJhbGciOiJSUzI1NiJ9");
        assertThat(saved.getPayload()).doesNotContain("ghs_secret123");
        assertThat(saved.getPayload()).doesNotContain("MIIE...");
        assertThat(saved.getPayload()).contains("***REDACTED***");
        assertThat(auditEventRepository.findByCorrelationId("corr-1")).hasSize(1);
    }
}
