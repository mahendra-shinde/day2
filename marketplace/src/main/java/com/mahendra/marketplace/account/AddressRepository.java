package com.mahendra.marketplace.account;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByAccountIdOrderById(Long accountId);
    Optional<Address> findByIdAndAccountId(Long id, Long accountId);
}
