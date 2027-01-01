package io.cred0.core.clients.service;

import java.util.List;

import io.cred0.core.clients.api.RegisteredClientRequest;
import io.cred0.core.clients.mappers.RegisteredClientDtoMapper;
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
        RegisteredClient existing = StringUtils.hasText(request.id()) ? repository.findById(request.id()) : null;
        String encodedSecret = resolveSecret(request, existing);
        RegisteredClientRequest effectiveRequest = request.clientSecretExpiresAt() == null && existing != null
                ? new RegisteredClientRequest(
                        request.id(), request.clientId(), request.clientIdIssuedAt(), request.clientSecret(),
                        existing.getClientSecretExpiresAt(), request.clientName(), request.clientAuthenticationMethods(),
                        request.authorizationGrantTypes(), request.redirectUris(), request.postLogoutRedirectUris(),
                        request.scopes(), request.clientSettings(), request.tokenSettings())
                : request;
        RegisteredClient client = RegisteredClientDtoMapper.toRegisteredClient(effectiveRequest, encodedSecret);
        repository.save(client);
        return repository.findById(client.getId());
    }

    public void deleteById(String id) {
        repository.deleteById(id);
    }

    private String resolveSecret(RegisteredClientRequest request, RegisteredClient existing) {
        if (StringUtils.hasText(request.clientSecret())) {
            return passwordEncoder.encode(request.clientSecret());
        }
        if (existing != null) {
            return existing.getClientSecret();
        }
        return null;
    }
}
