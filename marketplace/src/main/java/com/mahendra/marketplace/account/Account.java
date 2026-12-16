package com.mahendra.marketplace.account;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(nullable = false, unique = true, length = 254) String email;
    @Column(name = "password_hash", nullable = false, length = 100) String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) Role role;
    @Column(nullable = false) boolean verified;
    @Column(name = "auth_version", nullable = false) long authVersion;
    @Column(name = "display_name", length = 120) String displayName;
    @Column(length = 40) String phone;
    @Column(name = "marketing_email", nullable = false) boolean marketingEmail;
    @Column(name = "marketing_email_consent", nullable = false) boolean marketingEmailConsent;
    protected Account() {}
}

enum Role { BUYER, SELLER }
