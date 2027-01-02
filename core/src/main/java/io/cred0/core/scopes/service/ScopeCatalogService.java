package io.cred0.core.scopes.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import io.cred0.core.clients.persistence.JpaRegisteredClientEntityRepository;
import io.cred0.core.scopes.persistence.JpaScopeRepository;
import io.cred0.core.scopes.persistence.ScopeEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static io.cred0.core.scopes.service.ScopeCatalogException.Reason.CONFLICT;
import static io.cred0.core.scopes.service.ScopeCatalogException.Reason.INVALID;
import static io.cred0.core.scopes.service.ScopeCatalogException.Reason.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class ScopeCatalogService {

    private static final Set<String> INITIAL_SCOPES = Set.of("openid", "profile", "email");
    // OAuth2 scope-token characters, excluding the existing storage delimiter.
    private static final Pattern NAME = Pattern.compile("[\\x21\\x23-\\x2B\\x2D-\\x5B\\x5D-\\x7E]{1,200}");
    private static final Pattern SCOPE_DELIMITER = Pattern.compile(",");
    private static final int CLIENT_SCOPE_STORAGE_LIMIT = 1000;

    private final JpaScopeRepository scopes;
    private final JpaRegisteredClientEntityRepository clients;

    @Transactional(readOnly = true)
    public List<ScopeEntity> findAll() {
        return scopes.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public ScopeEntity findById(UUID id) {
        return scopes.findById(id).orElseThrow(() -> new ScopeCatalogException(NOT_FOUND, "Scope not found"));
    }

    @Transactional
    public ScopeEntity create(String name, String description) {
        validateDefinition(name, description);
        return save(new ScopeEntity(name, description));
    }

    @Transactional
    public ScopeEntity update(UUID id, String name, String description) {
        validateDefinition(name, description);
        ScopeEntity scope = forUpdate(id);
        if (!scope.getName().equals(name)) {
            requireUnreferencedCustomScope(scope.getName());
        }
        scope.revise(name, description);
        return save(scope);
    }

    @Transactional
    public void delete(UUID id) {
        ScopeEntity scope = forUpdate(id);
        requireUnreferencedCustomScope(scope.getName());
        scopes.delete(scope);
    }

    @Transactional
    public void initializeDefaults() {
        for (String name : INITIAL_SCOPES) {
            if (!scopes.existsByName(name)) {
                scopes.save(new ScopeEntity(name, null));
            }
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void requireRegistered(Set<String> names) {
        if (names == null || names.isEmpty()) {
            return;
        }
        names.forEach(ScopeCatalogService::validateName);
        if (String.join(",", names).length() > CLIENT_SCOPE_STORAGE_LIMIT) {
            throw new ScopeCatalogException(INVALID, "Registered client scopes exceed the supported total length");
        }

        // Lock catalog entries in a consistent order through the registered-client write.
        for (String name : names.stream().sorted().toList()) {
            scopes.findByNameForUpdate(name)
                    .filter(scope -> scope.getName().equals(name))
                    .orElseThrow(() -> new ScopeCatalogException(INVALID, "Registered client scopes must exist in the scope catalog"));
        }
    }

    private static void validateDefinition(String name, String description) {
        validateName(name);
        if (description != null && description.length() > 500) {
            throw new ScopeCatalogException(INVALID, "Scope description cannot exceed 500 characters");
        }
    }

    private static void validateName(String name) {
        if (name == null || !NAME.matcher(name).matches()) {
            throw new ScopeCatalogException(INVALID, "Scope name must contain 1 to 200 OAuth2 scope-token characters and no comma");
        }
    }

    private ScopeEntity forUpdate(UUID id) {
        return scopes.findByIdForUpdate(id).orElseThrow(() -> new ScopeCatalogException(NOT_FOUND, "Scope not found"));
    }

    private void requireUnreferencedCustomScope(String name) {
        if (INITIAL_SCOPES.contains(name)) {
            throw new ScopeCatalogException(CONFLICT, "An initial scope cannot be renamed or deleted");
        }
        boolean referenced = clients.findPersistedScopes().stream()
                .flatMap(value -> SCOPE_DELIMITER.splitAsStream(value))
                .anyMatch(name::equals);
        if (referenced) {
            throw new ScopeCatalogException(CONFLICT, "A scope used by a registered client cannot be renamed or deleted");
        }
    }

    private ScopeEntity save(ScopeEntity scope) {
        try {
            return scopes.saveAndFlush(scope);
        } catch (DataIntegrityViolationException duplicate) {
            throw new ScopeCatalogException(CONFLICT, "Scope name already exists");
        }
    }
}
