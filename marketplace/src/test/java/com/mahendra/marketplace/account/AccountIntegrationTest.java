package com.mahendra.marketplace.account;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccountIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired AccountService service;
    @MockitoBean JavaMailSender mail;
    List<SimpleMailMessage> sent;

    @BeforeEach
    void clean() {
        db.update("delete from account_audit");
        db.update("delete from account_tokens");
        db.update("delete from account_addresses");
        db.update("delete from accounts");
        sent = new ArrayList<>();
        doAnswer(invocation -> { sent.add(invocation.getArgument(0)); return null; })
                .when(mail).send(any(SimpleMailMessage.class));
    }

    @Test
    void verificationLoginProfileAddressAndResetAreProtectedAndAudited() throws Exception {
        register("Buyer@Example.com", "BUYER");
        String verification = token(0);
        assertThat(db.queryForObject("select token_hash from account_tokens", String.class)).doesNotContain(verification);
        login("buyer@example.com", "password-for-test", 401);
        mvc.perform(post("/api/v1/auth/verify").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + verification + "\"}")).andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/verify").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + verification + "\"}")).andExpect(status().isBadRequest());
        MockHttpSession session = login("buyer@example.com", "password-for-test", 204);
        mvc.perform(put("/api/v1/me").session(session).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Name\",\"phone\":\"123\",\"marketingEmail\":true,\"marketingEmailConsent\":true}"))
                .andExpect(status().isForbidden());
        MvcResult change = mvc.perform(put("/api/v1/me").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Name\",\"phone\":\"123\",\"marketingEmail\":true,\"marketingEmailConsent\":true}"))
                .andExpect(status().isNoContent()).andReturn();
        String correlation = change.getResponse().getHeader("X-Correlation-ID");
        assertThat(db.queryForObject("select count(*) from account_audit where correlation_id=? and action='PROFILE_UPDATED' and actor_account_id=account_id and target_type='ACCOUNT' and result='SUCCESS'", Integer.class, correlation)).isEqualTo(1);
        mvc.perform(post("/api/v1/me/addresses").session(session).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"Home\",\"line1\":\"1 Main\",\"city\":\"Town\",\"country\":\"Country\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/me").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("buyer@example.com"))
                .andExpect(jsonPath("$.marketingEmailConsent").value(true))
                .andExpect(jsonPath("$.addresses[0].city").value("Town"));
        service.requestReset("buyer@example.com", "00000000-0000-0000-0000-000000000003");
        String reset = token(1);
        mvc.perform(post("/api/v1/auth/reset-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + reset + "\",\"password\":\"new-password-for-test\"}")).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/me").session(session)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/auth/reset-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + reset + "\",\"password\":\"another-password-for-test\"}")).andExpect(status().isBadRequest());
        login("buyer@example.com", "password-for-test", 401);
        login("buyer@example.com", "new-password-for-test", 204);
    }

    @Test
    void duplicateExpiredWrongPurposeAndMailFailureDoNotMutateAccounts() throws Exception {
        register("seller@example.com", "SELLER");
        String verification = token(0);
        mvc.perform(post("/api/v1/accounts").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(registration("SELLER@EXAMPLE.COM", "BUYER"))).andExpect(status().isConflict());
        mvc.perform(post("/api/v1/auth/reset-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + verification + "\",\"password\":\"another-password\"}")).andExpect(status().isBadRequest());
        db.update("update account_tokens set expires_at=?",
                java.sql.Timestamp.from(Instant.now().minusSeconds(1)));
        mvc.perform(post("/api/v1/auth/verify").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"" + verification + "\"}")).andExpect(status().isBadRequest());
        assertThat(db.queryForObject("select verified from accounts", Boolean.class)).isFalse();
        assertThat(db.queryForObject("select consumed_at from account_tokens", java.sql.Timestamp.class)).isNull();
        doThrow(new MailSendException("test")).when(mail).send(any(SimpleMailMessage.class));
        mvc.perform(post("/api/v1/accounts").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(registration("failed@example.com", "BUYER"))).andExpect(status().isServiceUnavailable());
        assertThat(db.queryForObject("select count(*) from accounts", Integer.class)).isEqualTo(1);
        mvc.perform(post("/api/v1/auth/forgot-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"missing@example.com\"}")).andExpect(status().isAccepted());
    }

    @Test
    void addressesAreOwnedByAuthenticatedAccount() throws Exception {
        register("one@example.com", "BUYER");
        service.verify(token(0), "00000000-0000-0000-0000-000000000001");
        MockHttpSession one = login("one@example.com", "password-for-test", 204);
        MvcResult address = mvc.perform(post("/api/v1/me/addresses").session(one).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\":\"Home\",\"line1\":\"1 Main\",\"city\":\"Town\",\"country\":\"Country\"}"))
                .andExpect(status().isCreated()).andReturn();
        register("two@example.com", "SELLER");
        service.verify(token(1), "00000000-0000-0000-0000-000000000002");
        MockHttpSession two = login("two@example.com", "password-for-test", 204);
        mvc.perform(delete(address.getResponse().getHeader("Location")).session(two).with(csrf()))
                .andExpect(status().isNotFound());
        assertThat(db.queryForObject("select count(*) from account_addresses", Integer.class)).isEqualTo(1);
    }

    @Test
    void simultaneousConsumptionSucceedsExactlyOnce() throws Exception {
        register("race@example.com", "BUYER");
        String verification = token(0);
        var executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var tasks = new ArrayList<java.util.concurrent.Future<Boolean>>();
            for (int i = 0; i < 2; i++) tasks.add(executor.submit(() -> {
                start.await();
                try {
                    service.verify(verification, "00000000-0000-0000-0000-000000000001");
                    return true;
                } catch (InvalidToken ex) {
                    return false;
                }
            }));
            start.countDown();
            assertThat(List.of(tasks.get(0).get(20, TimeUnit.SECONDS), tasks.get(1).get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
            assertThat(db.queryForObject("select count(*) from account_audit where action='EMAIL_VERIFIED'", Integer.class)).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void openingActionPagesDoesNotConsumeTokenAndResetDeliveryFailureIsGeneric() throws Exception {
        register("user@example.com", "BUYER");
        String verification = token(0);
        mvc.perform(get("/account/verify.html")).andExpect(status().isOk())
                .andExpect(header().string("Referrer-Policy", "no-referrer"));
        mvc.perform(get("/account/reset.html")).andExpect(status().isOk());
        assertThat(db.queryForObject("select consumed_at from account_tokens", java.sql.Timestamp.class)).isNull();
        service.verify(verification, "00000000-0000-0000-0000-000000000001");
        service.requestReset("user@example.com", "00000000-0000-0000-0000-000000000001");
        String oldToken = token(1);
        doThrow(new MailSendException("test")).when(mail).send(any(SimpleMailMessage.class));
        assertThatThrownBy(() -> service.requestReset("user@example.com", "00000000-0000-0000-0000-000000000001"))
                .isInstanceOf(MailSendException.class);
        service.reset(oldToken, "new-password-for-test", "00000000-0000-0000-0000-000000000001");
        mvc.perform(post("/api/v1/auth/forgot-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"user@example.com\"}")).andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("may arrive")));
        mvc.perform(post("/api/v1/auth/forgot-password").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"unknown@example.com\"}")).andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("may arrive")));
    }

    @Test
    void simultaneousRegistrationEnforcesNormalizedUniqueEmail() throws Exception {
        var executor = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            var tasks = new ArrayList<java.util.concurrent.Future<Boolean>>();
            for (int i = 0; i < 2; i++) tasks.add(executor.submit(() -> {
                start.await();
                try {
                    service.register(new AccountDtos.Register("Race@Example.com", "password-for-test", Role.BUYER),
                            "00000000-0000-0000-0000-000000000001");
                    return true;
                } catch (DuplicateAccount ex) {
                    return false;
                }
            }));
            start.countDown();
            assertThat(List.of(tasks.get(0).get(20, TimeUnit.SECONDS), tasks.get(1).get(20, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
            assertThat(db.queryForObject("select count(*) from accounts", Integer.class)).isEqualTo(1);
        } finally {
            executor.shutdownNow();
        }
    }

    private void register(String email, String role) throws Exception {
        mvc.perform(post("/api/v1/accounts").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(registration(email, role))).andExpect(status().isCreated());
    }
    private String registration(String email, String role) {
        return "{\"email\":\"" + email + "\",\"password\":\"password-for-test\",\"role\":\"" + role + "\"}";
    }
    private String token(int index) {
        Matcher matcher = Pattern.compile("#token=([A-Za-z0-9_-]+)").matcher(sent.get(index).getText());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }
    private MockHttpSession login(String email, String password, int status) throws Exception {
        MvcResult result = mvc.perform(post("/api/v1/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().is(status)).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
