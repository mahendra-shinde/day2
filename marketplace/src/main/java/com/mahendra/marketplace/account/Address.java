package com.mahendra.marketplace.account;

import jakarta.persistence.*;

@Entity
@Table(name = "account_addresses")
class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Column(name = "account_id", nullable = false) Long accountId;
    @Column(nullable = false, length = 80) String label;
    @Column(nullable = false, length = 200) String line1;
    @Column(length = 200) String line2;
    @Column(nullable = false, length = 120) String city;
    @Column(length = 120) String region;
    @Column(name = "postal_code", length = 40) String postalCode;
    @Column(nullable = false, length = 120) String country;
    protected Address() {}
}
