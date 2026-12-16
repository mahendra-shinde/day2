package com.mahendra.marketplace.account;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

interface TokenRepository extends JpaRepository<AccountToken, Long> {
    @Query("select t.id as id, t.accountId as accountId from AccountToken t where t.tokenHash = :hash")
    Optional<TokenIdentity> findIdentityByHash(@Param("hash") String hash);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from AccountToken t where t.id = :id")
    Optional<AccountToken> lockById(@Param("id") Long id);
    @Modifying
    @Query("update AccountToken t set t.consumedAt = :now where t.accountId = :accountId and t.purpose = :purpose and t.consumedAt is null")
    int consumeOutstanding(@Param("accountId") Long accountId, @Param("purpose") Purpose purpose, @Param("now") java.time.Instant now);
}

interface TokenIdentity {
    Long getId();
    Long getAccountId();
}
