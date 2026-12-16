package com.mahendra.marketplace.account;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.mahendra.marketplace.account.AccountDtos.*;

@Service
class AccountService {
    private final AccountRepository accounts;
    private final TokenRepository tokens;
    private final AddressRepository addresses;
    private final AuditRepository audits;
    private final PasswordEncoder passwords;
    private final JavaMailSender mail;
    private final JdbcTemplate jdbc;
    private final String mailFrom;
    private final String actionBaseUrl;
    private final int tokenMinutes;
    private final int minPasswordLength;
    private final SecureRandom random = new SecureRandom();

    AccountService(AccountRepository accounts, TokenRepository tokens, AddressRepository addresses,
                   AuditRepository audits, PasswordEncoder passwords, JavaMailSender mail, JdbcTemplate jdbc,
                   @Value("${account.mail-from}") String mailFrom,
                   @Value("${account.action-base-url}") String actionBaseUrl,
                   @Value("${account.token-minutes}") int tokenMinutes,
                   @Value("${account.password-min-length}") int minPasswordLength) {
        URI uri = URI.create(actionBaseUrl);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
                || !"/account".equals(uri.getPath()) || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null
                || mailFrom.isBlank() || tokenMinutes < 1 || minPasswordLength < 12 || minPasswordLength > 72) {
            throw new IllegalArgumentException("Invalid account configuration");
        }
        this.accounts = accounts;
        this.tokens = tokens;
        this.addresses = addresses;
        this.audits = audits;
        this.passwords = passwords;
        this.mail = mail;
        this.jdbc = jdbc;
        this.mailFrom = mailFrom;
        this.actionBaseUrl = actionBaseUrl;
        this.tokenMinutes = tokenMinutes;
        this.minPasswordLength = minPasswordLength;
    }

    static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank() || password.codePointCount(0, password.length()) < minPasswordLength
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidInput("Password does not meet the configured length requirements");
        }
    }

    @Transactional
    void register(Register input, String correlation) {
        validatePassword(input.password());
        String email = normalize(input.email());
        int inserted = jdbc.update("insert into accounts (email, password_hash, role, verified, auth_version, marketing_email, marketing_email_consent) values (?, ?, ?, false, 0, false, false) on conflict do nothing",
                email, passwords.encode(input.password()), input.role().name());
        if (inserted == 0) throw new DuplicateAccount();
        Account account = accounts.findByEmail(email).orElseThrow();
        issue(account, Purpose.VERIFY);
        audit(account.id, "REGISTERED", "ACCOUNT", account.id, correlation);
    }

    @Transactional
    void requestReset(String email, String correlation) {
        Optional<Account> match = accounts.findByEmail(normalize(email));
        if (match.isEmpty()) return;
        Account account = accounts.lockById(match.get().id).orElseThrow();
        if (account.verified) {
            issue(account, Purpose.RESET);
            audit(account.id, "RESET_REQUESTED", "ACCOUNT", account.id, correlation);
        }
    }

    @Transactional
    void requestVerification(String email, String correlation) {
        Optional<Account> match = accounts.findByEmail(normalize(email));
        if (match.isEmpty()) return;
        Account account = accounts.lockById(match.get().id).orElseThrow();
        if (!account.verified) {
            issue(account, Purpose.VERIFY);
            audit(account.id, "VERIFICATION_REQUESTED", "ACCOUNT", account.id, correlation);
        }
    }

    private void issue(Account account, Purpose purpose) {
        Instant now = Instant.now();
        tokens.consumeOutstanding(account.id, purpose, now);
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        AccountToken token = new AccountToken();
        token.accountId = account.id;
        token.tokenHash = hash(raw);
        token.purpose = purpose;
        token.expiresAt = now.plusSeconds(tokenMinutes * 60L);
        tokens.save(token);
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(account.email);
        message.setSubject(purpose == Purpose.VERIFY ? "Verify your account" : "Reset your password");
        message.setText("Complete the requested action using the application: " + actionBaseUrl
                + (purpose == Purpose.VERIFY ? "/verify.html#token=" : "/reset.html#token=") + raw
                + "\nThe link expires in " + tokenMinutes + " minutes. If you did not request it, ignore this email.");
        mail.send(message);
    }

    @Transactional
    void verify(String raw, String correlation) {
        Account account = consume(raw, Purpose.VERIFY);
        if (account.verified) throw new InvalidToken();
        account.verified = true;
        audit(account.id, "EMAIL_VERIFIED", "ACCOUNT", account.id, correlation);
    }

    @Transactional
    void reset(String raw, String password, String correlation) {
        validatePassword(password);
        Account account = consume(raw, Purpose.RESET);
        if (!account.verified) throw new InvalidToken();
        account.passwordHash = passwords.encode(password);
        account.authVersion++;
        tokens.consumeOutstanding(account.id, Purpose.RESET, Instant.now());
        audit(account.id, "PASSWORD_RESET", "ACCOUNT", account.id, correlation);
    }

    private Account consume(String raw, Purpose purpose) {
        TokenIdentity found = tokens.findIdentityByHash(hash(raw)).orElseThrow(InvalidToken::new);
        Account account = accounts.lockById(found.getAccountId()).orElseThrow(InvalidToken::new);
        AccountToken token = tokens.lockById(found.getId()).orElseThrow(InvalidToken::new);
        Instant now = Instant.now();
        if (token.purpose != purpose || token.consumedAt != null || !token.expiresAt.isAfter(now)) throw new InvalidToken();
        token.consumedAt = now;
        return account;
    }

    private String hash(String raw) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Transactional(readOnly = true)
    AccountView profile(Long id) {
        Account account = accounts.findById(id).orElseThrow(NotFound::new);
        return new AccountView(account.email, account.role, account.displayName, account.phone,
                account.marketingEmail, account.marketingEmailConsent,
                addresses.findByAccountIdOrderById(id).stream().map(this::view).toList());
    }

    @Transactional
    void updateProfile(Long id, Profile input, String correlation) {
        Account account = accounts.lockById(id).orElseThrow(NotFound::new);
        account.displayName = input.name();
        account.phone = input.phone();
        account.marketingEmail = input.marketingEmail();
        account.marketingEmailConsent = input.marketingEmailConsent();
        audit(id, "PROFILE_UPDATED", "ACCOUNT", id, correlation);
    }

    @Transactional
    AddressView saveAddress(Long accountId, Long id, AddressInput input, String correlation) {
        Account account = accounts.lockById(accountId).orElseThrow(NotFound::new);
        Address address = id == null ? new Address() : addresses.findByIdAndAccountId(id, account.id).orElseThrow(NotFound::new);
        address.accountId = account.id;
        address.label = input.label();
        address.line1 = input.line1();
        address.line2 = input.line2();
        address.city = input.city();
        address.region = input.region();
        address.postalCode = input.postalCode();
        address.country = input.country();
        address = addresses.saveAndFlush(address);
        audit(account.id, id == null ? "ADDRESS_CREATED" : "ADDRESS_UPDATED", "ADDRESS", address.id, correlation);
        return view(address);
    }

    @Transactional
    void deleteAddress(Long accountId, Long id, String correlation) {
        accounts.lockById(accountId).orElseThrow(NotFound::new);
        addresses.delete(addresses.findByIdAndAccountId(id, accountId).orElseThrow(NotFound::new));
        audit(accountId, "ADDRESS_DELETED", "ADDRESS", id, correlation);
    }

    private AddressView view(Address a) {
        return new AddressView(a.id, a.label, a.line1, a.line2, a.city, a.region, a.postalCode, a.country);
    }

    private void audit(Long id, String action, String targetType, Long targetId, String correlation) {
        AuditEvent event = new AuditEvent();
        event.accountId = id;
        event.actorType = switch (action) {
            case "REGISTERED", "RESET_REQUESTED", "VERIFICATION_REQUESTED" -> "ANONYMOUS";
            case "EMAIL_VERIFIED", "PASSWORD_RESET" -> "TOKEN";
            default -> "ACCOUNT";
        };
        event.actorAccountId = "ANONYMOUS".equals(event.actorType) ? null : id;
        event.action = action;
        event.targetType = targetType;
        event.targetId = targetId;
        event.result = "SUCCESS";
        event.occurredAt = Instant.now();
        event.correlationId = correlation;
        audits.save(event);
    }
}
