package io.cred0.core.clients;

import java.time.Instant;
import java.util.Set;

import io.cred0.core.clients.api.RegisteredClientRequest;
import io.cred0.core.clients.service.JpaRegisteredClientRepository;
import io.cred0.core.clients.service.RegisteredClientAdminService;
import io.cred0.core.scopes.service.ScopeCatalogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisteredClientAdminServiceTest {

    @Mock
    private JpaRegisteredClientRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ScopeCatalogService scopeCatalog;

    @InjectMocks
    private RegisteredClientAdminService service;

    @Test
    void createEncodesOnceAndReloadsTheGeneratedId() {
        RegisteredClient persisted = clientWithSecret("{bcrypt}encoded-fixture");
        when(passwordEncoder.encode("new-test-secret")).thenReturn(persisted.getClientSecret());
        when(repository.findById(anyString())).thenReturn(persisted);

        RegisteredClient result = service.save(request(null, "new-test-secret"));

        var savedClient = ArgumentCaptor.forClass(RegisteredClient.class);
        var order = inOrder(repository);
        order.verify(repository).save(savedClient.capture());
        RegisteredClient saved = savedClient.getValue();
        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getClientSecret()).isEqualTo(persisted.getClientSecret());
        order.verify(repository).findById(saved.getId());
        verifyNoMoreInteractions(repository);
        verify(scopeCatalog).requireRegistered(Set.of("openid"));
        verify(passwordEncoder).encode("new-test-secret");
        verifyNoMoreInteractions(passwordEncoder);
        assertThat(result).isSameAs(persisted);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " \t ")
    void missingOrBlankSecretPreservesTheExactStoredValue(String secret) {
        RegisteredClient existing = clientWithSecret("{bcrypt}existing-fixture");
        when(repository.findByIdForUpdate(existing.getId())).thenReturn(existing);

        service.save(request(existing.getId(), secret));

        var saved = ArgumentCaptor.forClass(RegisteredClient.class);
        var order = inOrder(repository);
        order.verify(repository).findByIdForUpdate(existing.getId());
        order.verify(repository).save(saved.capture());
        assertThat(saved.getValue().getClientSecret()).isEqualTo(existing.getClientSecret());
        assertThat(saved.getValue().getClientSecretExpiresAt()).isEqualTo(existing.getClientSecretExpiresAt());
        verifyNoInteractions(passwordEncoder);
    }

    private static RegisteredClient clientWithSecret(String secret) {
        return RegisteredClient.withId("internal-id")
                .clientId("client-id")
                .clientName("Client")
                .clientSecret(secret)
                .clientSecretExpiresAt(Instant.parse("2000-01-01T00:00:00Z"))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .build();
    }

    private static RegisteredClientRequest request(String id, String secret) {
        return new RegisteredClientRequest(
                id, "client-id", null, secret, null, "Client",
                Set.of(ClientAuthenticationMethod.CLIENT_SECRET_BASIC.getValue()),
                Set.of(AuthorizationGrantType.CLIENT_CREDENTIALS.getValue()),
                Set.of(), Set.of(), Set.of("openid"), null, null);
    }
}
