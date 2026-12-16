package com.mahendra.marketplace.account;

import java.net.URI;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import static com.mahendra.marketplace.account.AccountDtos.*;

@RestController
@RequestMapping("/api/v1")
class AccountController {
    private static final Logger LOG = LoggerFactory.getLogger(AccountController.class);
    private final AccountService service;
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final TaskExecutor executor;
    private final AuthenticationAudit authenticationAudit;
    private final String dummyHash;

    AccountController(AccountService service, AccountRepository accounts, PasswordEncoder passwords,
                      @Qualifier("accountMailExecutor") TaskExecutor executor, AuthenticationAudit authenticationAudit) {
        this.service = service;
        this.accounts = accounts;
        this.passwords = passwords;
        this.executor = executor;
        this.authenticationAudit = authenticationAudit;
        this.dummyHash = passwords.encode("nonexistent-account-password");
    }

    @GetMapping("/csrf")
    CsrfToken csrf(CsrfToken token) { return token; }

    @PostMapping("/accounts")
    ResponseEntity<Void> register(@Valid @RequestBody Register input, HttpServletRequest request) {
        service.register(input, correlation(request));
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/auth/login")
    ResponseEntity<Void> login(@Valid @RequestBody Login input, HttpServletRequest request, HttpServletResponse response) {
        Account account = accounts.findByEmail(AccountService.normalize(input.email())).orElse(null);
        boolean matches = passwords.matches(input.password(), account == null ? dummyHash : account.passwordHash);
        if (account == null || !matches || !account.verified) {
            authenticationAudit.record(null, "LOGIN", false, correlation(request));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        authenticationAudit.record(account.id, "LOGIN", true, correlation(request));
        HttpSession existing = request.getSession(false);
        if (existing != null) existing.invalidate();
        var principal = new AccountPrincipal(account.id, account.authVersion, account.role);
        var auth = new UsernamePasswordAuthenticationToken(principal, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + account.role.name())));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/logout")
    ResponseEntity<Void> logout(HttpServletRequest request) {
        authenticationAudit.record(principal().id(), "LOGOUT", true, correlation(request));
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/verify")
    ResponseEntity<Void> verify(@Valid @RequestBody Verify input, HttpServletRequest request) {
        service.verify(input.token(), correlation(request));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/auth/forgot-password")
    ResponseEntity<DeliveryStatus> forgot(@Valid @RequestBody EmailRequest input, HttpServletRequest request) {
        String correlation = correlation(request);
        executor.execute(() -> {
            try { service.requestReset(input.email(), correlation); }
            catch (RuntimeException ex) { LOG.error("Password reset request failed, correlationId={}", correlation); }
        });
        return ResponseEntity.accepted().body(deliveryStatus());
    }

    @PostMapping("/auth/resend-verification")
    ResponseEntity<DeliveryStatus> resend(@Valid @RequestBody EmailRequest input, HttpServletRequest request) {
        String correlation = correlation(request);
        executor.execute(() -> {
            try { service.requestVerification(input.email(), correlation); }
            catch (RuntimeException ex) { LOG.error("Verification request failed, correlationId={}", correlation); }
        });
        return ResponseEntity.accepted().body(deliveryStatus());
    }

    @PostMapping("/auth/reset-password")
    ResponseEntity<Void> reset(@Valid @RequestBody Reset input, HttpServletRequest request) {
        service.reset(input.token(), input.password(), correlation(request));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    AccountView me(HttpServletRequest request) { return service.profile(principal().id()); }

    @PutMapping("/me")
    ResponseEntity<Void> update(@Valid @RequestBody Profile input, HttpServletRequest request) {
        service.updateProfile(principal().id(), input, correlation(request));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/addresses")
    ResponseEntity<AddressView> addAddress(@Valid @RequestBody AddressInput input, HttpServletRequest request) {
        AddressView address = service.saveAddress(principal().id(), null, input, correlation(request));
        return ResponseEntity.created(URI.create("/api/v1/me/addresses/" + address.id())).body(address);
    }

    @PutMapping("/me/addresses/{id}")
    AddressView updateAddress(@PathVariable Long id, @Valid @RequestBody AddressInput input, HttpServletRequest request) {
        return service.saveAddress(principal().id(), id, input, correlation(request));
    }

    @DeleteMapping("/me/addresses/{id}")
    ResponseEntity<Void> deleteAddress(@PathVariable Long id, HttpServletRequest request) {
        service.deleteAddress(principal().id(), id, correlation(request));
        return ResponseEntity.noContent().build();
    }

    private AccountPrincipal principal() {
        return (AccountPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
    private DeliveryStatus deliveryStatus() {
        return new DeliveryStatus("If the account is eligible, an email may arrive. Check your inbox and spam folder; if it does not arrive, retry later or contact support.");
    }
    record DeliveryStatus(String message) {}
    private String correlation(HttpServletRequest request) { return (String) request.getAttribute(CorrelationFilter.ATTRIBUTE); }
}

@RestControllerAdvice
class AccountExceptionHandler {
    private final AuthenticationAudit authenticationAudit;
    AccountExceptionHandler(AuthenticationAudit authenticationAudit) { this.authenticationAudit = authenticationAudit; }

    @ExceptionHandler(InvalidToken.class)
    ProblemDetail invalidToken(HttpServletRequest request) {
        authenticationAudit.record(null, "TOKEN_REJECTED", false,
                (String) request.getAttribute(CorrelationFilter.ATTRIBUTE));
        return problem(HttpStatus.BAD_REQUEST, "Invalid or expired token; request a new link.");
    }

    @ExceptionHandler(InvalidInput.class)
    ProblemDetail invalidInput(InvalidInput ex) { return problem(HttpStatus.BAD_REQUEST, ex.getMessage()); }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ProblemDetail invalidRequest() { return problem(HttpStatus.BAD_REQUEST, "Invalid request; check the submitted fields."); }

    @ExceptionHandler(NotFound.class)
    ProblemDetail notFound() { return problem(HttpStatus.NOT_FOUND, "Resource not found."); }

    @ExceptionHandler({DuplicateAccount.class, DataIntegrityViolationException.class})
    ProblemDetail conflict() { return problem(HttpStatus.CONFLICT, "Account or resource already exists."); }

    @ExceptionHandler(MailException.class)
    ProblemDetail mailFailure() { return problem(HttpStatus.SERVICE_UNAVAILABLE, "Email delivery is unavailable; try again later."); }

    @ExceptionHandler(TaskRejectedException.class)
    ProblemDetail overloaded() { return problem(HttpStatus.SERVICE_UNAVAILABLE, "Service is busy; try again later."); }

    private ProblemDetail problem(HttpStatus status, String message) {
        return ProblemDetail.forStatusAndDetail(status, message);
    }
}
