package com.mahendra.marketplace.account;

import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AuthenticationAudit {
    private final AuditRepository audits;
    AuthenticationAudit(AuditRepository audits) { this.audits = audits; }

    @Transactional
    void record(Long accountId, String action, boolean success, String correlation) {
        AuditEvent event = new AuditEvent();
        event.accountId = accountId;
        event.actorType = accountId == null ? "ANONYMOUS" : "ACCOUNT";
        event.actorAccountId = accountId;
        event.action = action;
        event.targetType = accountId == null ? "AUTHENTICATION" : "ACCOUNT";
        event.targetId = accountId;
        event.result = success ? "SUCCESS" : "FAILURE";
        event.occurredAt = Instant.now();
        event.correlationId = correlation;
        audits.save(event);
    }
}
