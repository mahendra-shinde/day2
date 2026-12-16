package com.mahendra.marketplace.account;

import java.time.Instant;
import jakarta.persistence.*;

@Entity
@Table(name = "account_tokens")
class AccountToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(name = "account_id", nullable = false) Long accountId;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64) String tokenHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) Purpose purpose;
    @Column(name = "expires_at", nullable = false) Instant expiresAt;
    @Column(name = "consumed_at") Instant consumedAt;
    protected AccountToken() {}
}

enum Purpose { VERIFY, RESET }
