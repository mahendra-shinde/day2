package com.mahendra.marketplace.account;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "account_audit")
class AuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(name = "account_id") Long accountId;
    @Column(name = "actor_type", nullable = false, length = 20) String actorType;
    @Column(name = "actor_account_id") Long actorAccountId;
    @Column(nullable = false, length = 40) String action;
    @Column(name = "target_type", nullable = false, length = 20) String targetType;
    @Column(name = "target_id") Long targetId;
    @Column(nullable = false, length = 20) String result;
    @Column(name = "occurred_at", nullable = false) Instant occurredAt;
    @Column(name = "correlation_id", nullable = false, length = 36) String correlationId;
    protected AuditEvent() {}
}
