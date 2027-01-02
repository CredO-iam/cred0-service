package io.cred0.core.clients.service;

import java.time.Instant;
import java.util.List;

import io.cred0.core.clients.api.RegisteredClientRequest;
import io.cred0.core.clients.mappers.RegisteredClientDtoMapper;
import io.cred0.core.scopes.service.ScopeCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RegisteredClientAdminService {

    private final JpaRegisteredClientRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final ScopeCatalogService scopeCatalog;

    public List<RegisteredClient> findAll() {
        return repository.findAll();
    }

    public RegisteredClient findById(String id) {
        return repository.findById(id);
    }

    public RegisteredClient findByClientId(String clientId) {
        return repository.findByClientId(clientId);
    }

    @Transactional
    public RegisteredClient save(RegisteredClientRequest request) {
        boolean replaceSecret = StringUtils.hasText(request.clientSecret());
        String encodedSecret = replaceSecret ? passwordEncoder.encode(request.clientSecret()) : null;
        Instant secretExpiresAt = request.clientSecretExpiresAt();

        RegisteredClient existing = StringUtils.hasText(request.id()) ? repository.findByIdForUpdate(request.id()) : null;
        scopeCatalog.requireRegistered(request.scopes());
        if (existing != null && !replaceSecret) {
            encodedSecret = existing.getClientSecret();
            if (secretExpiresAt == null) {
                secretExpiresAt = existing.getClientSecretExpiresAt();
            }
        }

        RegisteredClient client = RegisteredClientDtoMapper.toRegisteredClient(request, encodedSecret, secretExpiresAt);
        repository.save(client);
        return repository.findById(client.getId());
    }

    public void deleteById(String id) {
        repository.deleteById(id);
    }

}
