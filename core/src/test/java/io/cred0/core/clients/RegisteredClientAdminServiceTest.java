package io.cred0.core.clients;

import java.util.Set;

import io.cred0.core.clients.api.RegisteredClientRequest;
import io.cred0.core.clients.service.JpaRegisteredClientRepository;
import io.cred0.core.clients.service.RegisteredClientAdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisteredClientAdminServiceTest {

    @Mock
    private JpaRegisteredClientRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegisteredClientAdminService service;

    @Test
    void createEncodesSuppliedSecretBeforePersistence() {
        RegisteredClientRequest request = request("client-id", "new-secret");
        RegisteredClient persisted = RegisteredClient.withId("client-id")
                .clientId("client-id")
                .clientName("Client")
                .clientSecret("{bcrypt}encoded")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .build();
        when(passwordEncoder.encode("new-secret")).thenReturn("{bcrypt}encoded");
        when(repository.findById("client-id")).thenReturn(persisted);

        RegisteredClient result = service.save(request);

        verify(passwordEncoder).encode("new-secret");
        verify(repository).save(argThat(client -> "{bcrypt}encoded".equals(client.getClientSecret())));
        assertSame(persisted, result);
    }

    @Test
    void blankSecretPreservesExistingEncodedValue() {
        RegisteredClient existing = RegisteredClient.withId("client-id")
                .clientId("client-id")
                .clientName("Client")
                .clientSecret("{bcrypt}existing")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .build();
        RegisteredClientRequest request = request("client-id", " ");
        when(repository.findById("client-id")).thenReturn(existing);

        service.save(request);

        verify(repository).save(any(RegisteredClient.class));
        assertEquals("{bcrypt}existing", existing.getClientSecret());
    }

    private static RegisteredClientRequest request(String id, String secret) {
        return new RegisteredClientRequest(
                id, "client-id", null, secret, null, "Client",
                Set.of(ClientAuthenticationMethod.CLIENT_SECRET_BASIC.getValue()),
                Set.of(AuthorizationGrantType.CLIENT_CREDENTIALS.getValue()),
                Set.of(), Set.of(), Set.of("openid"), null, null);
    }
}
