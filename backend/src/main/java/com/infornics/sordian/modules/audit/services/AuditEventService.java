package com.infornics.sordian.modules.audit.services;

import com.infornics.sordian.modules.audit.models.AuditEvent;
import com.infornics.sordian.modules.audit.repositories.AuditEventRepository;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Append-only audit event bus that scrubs secrets, private keys, and authorization headers
 * before persisting events to PostgreSQL.
 */
@Service
@RequiredArgsConstructor
public class AuditEventService {

    private static final String REDACTED = "***REDACTED***";

    private static final Pattern BEARER_PATTERN =
            Pattern.compile("(?i)(Bearer\\s+)[A-Za-z0-9._\\-]+");
    private static final Pattern GITHUB_TOKEN_PATTERN =
            Pattern.compile("\\b(gh[psou]_[A-Za-z0-9_]+|github_pat_[A-Za-z0-9_]+)\\b");
    private static final Pattern PRIVATE_KEY_PATTERN =
            Pattern.compile("-----BEGIN [A-Z0-9 ]*PRIVATE KEY-----[\\s\\S]*?-----END [A-Z0-9 ]*PRIVATE KEY-----");
    private static final Pattern SENSITIVE_JSON_FIELD_PATTERN =
            Pattern.compile("(?i)(\"(?:authorization|secret|password|token|privateKeyPem)\"\\s*:\\s*\")[^\"]*(\")");

    private final AuditEventRepository auditEventRepository;

    @Transactional
    public AuditEvent record(
            String correlationId,
            String actor,
            String eventType,
            UUID repositoryId,
            String payload,
            String ipAddress) {

        AuditEvent event = AuditEvent.builder()
                .id(UUID.randomUUID())
                .correlationId(correlationId != null && !correlationId.isBlank()
                        ? correlationId : UUID.randomUUID().toString())
                .actor(actor != null && !actor.isBlank() ? actor : "system")
                .eventType(eventType)
                .repositoryId(repositoryId)
                .payload(scrubSecrets(payload))
                .ipAddress(ipAddress)
                .build();

        return auditEventRepository.save(event);
    }

    public String scrubSecrets(String rawPayload) {
        if (rawPayload == null) {
            return "";
        }
        String scrubbed = PRIVATE_KEY_PATTERN.matcher(rawPayload).replaceAll(REDACTED);
        scrubbed = BEARER_PATTERN.matcher(scrubbed).replaceAll("$1" + REDACTED);
        scrubbed = GITHUB_TOKEN_PATTERN.matcher(scrubbed).replaceAll(REDACTED);
        scrubbed = SENSITIVE_JSON_FIELD_PATTERN.matcher(scrubbed).replaceAll("$1" + REDACTED + "$2");
        return scrubbed;
    }
}
