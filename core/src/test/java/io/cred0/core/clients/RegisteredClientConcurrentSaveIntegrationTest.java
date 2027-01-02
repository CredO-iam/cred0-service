package io.cred0.core.clients;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.cred0.core.clients.api.RegisteredClientRequest;
import io.cred0.core.clients.persistence.JpaRegisteredClientEntityRepository;
import io.cred0.core.clients.service.RegisteredClientAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:registered-client-concurrency;LOCK_TIMEOUT=10000")
class RegisteredClientConcurrentSaveIntegrationTest {

    private static final String ID = "concurrent-client";
    private static final String ORIGINAL = "original-secret-fixture";
    private static final String REPLACEMENT = "replacement-secret-fixture";
    private static final Instant NEW_EXPIRY = Instant.parse("2099-01-01T00:00:00Z");

    @Autowired
    private RegisteredClientAdminService service;

    @Autowired
    private JpaRegisteredClientEntityRepository clients;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void blankMetadataSaveUsesTheCredentialCommittedByTheConcurrentReplacement() throws Exception {
        service.save(request("Original name", ORIGINAL, Instant.parse("2000-01-01T00:00:00Z")));

        var transaction = new TransactionTemplate(transactionManager);
        try (var executor = Executors.newSingleThreadExecutor()) {
            var metadataSave = transaction.execute(status -> {
                service.save(request("Original name", REPLACEMENT, NEW_EXPIRY));
                clients.flush();

                var pending = executor.submit(() -> service.save(request("Edited name", "   ", null)));
                awaitBlockedRead();
                return pending;
            });
            assertThat(metadataSave).isNotNull();
            metadataSave.get(10, TimeUnit.SECONDS);
        }

        var saved = clients.findById(ID).orElseThrow();
        assertThat(saved.getClientName()).isEqualTo("Edited name");
        assertThat(saved.getClientSecretExpiresAt()).isEqualTo(NEW_EXPIRY);
        assertThat(passwordEncoder.matches(REPLACEMENT, saved.getClientSecret())).isTrue();
        assertThat(passwordEncoder.matches(ORIGINAL, saved.getClientSecret())).isFalse();
    }

    private void awaitBlockedRead() {
        int holderSession = jdbc.queryForObject("select session_id()", Integer.class);
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            int waitingReaders = jdbc.queryForObject("""
                    select count(*) from information_schema.sessions
                    where blocker_id = ? and lower(executing_statement) like '%for update%'
                    """, Integer.class, holderSession);
            if (waitingReaders > 0) {
                return;
            }
            try {
                Thread.sleep(20);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Interrupted while waiting for the concurrent credential read", interrupted);
            }
        }
        fail("The metadata save did not wait for the replacement before reading the credential");
    }

    private static RegisteredClientRequest request(String name, String secret, Instant expiry) {
        return new RegisteredClientRequest(ID, "concurrent-client-id", null, secret, expiry, name,
                Set.of("client_secret_basic"), Set.of("client_credentials"), Set.of(), Set.of(), Set.of("openid"),
                null, null);
    }
}
