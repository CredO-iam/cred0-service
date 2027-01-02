package io.cred0.core.scopes;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import io.cred0.core.clients.persistence.JpaRegisteredClientEntityRepository;
import io.cred0.core.scopes.persistence.JpaScopeRepository;
import io.cred0.core.scopes.persistence.ScopeEntity;
import io.cred0.core.scopes.service.ScopeCatalogException;
import io.cred0.core.scopes.service.ScopeCatalogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScopeCatalogServiceTest {

    @Mock
    private JpaScopeRepository scopes;

    @Mock
    private JpaRegisteredClientEntityRepository clients;

    @InjectMocks
    private ScopeCatalogService service;

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"read write", "read,write", "read\"write", "read\\write", "résumé"})
    void rejectsMalformedNamesBeforePersistence(String name) {
        assertThatThrownBy(() -> service.create(name, null))
                .isInstanceOf(ScopeCatalogException.class).hasMessageContaining("OAuth2 scope-token");
        verifyNoInteractions(scopes);
    }

    @Test
    void validatesExactCaseSensitiveNamesInAConsistentLockOrder() {
        when(scopes.findByNameForUpdate("READ")).thenReturn(Optional.of(new ScopeEntity("READ", null)));
        when(scopes.findByNameForUpdate("write")).thenReturn(Optional.of(new ScopeEntity("write", null)));

        service.requireRegistered(Set.of("write", "READ"));

        var order = inOrder(scopes);
        order.verify(scopes).findByNameForUpdate("READ");
        order.verify(scopes).findByNameForUpdate("write");
    }

    @Test
    void excessiveCombinedLengthFailsBeforeLockingAnyScope() {
        var names = Set.of("a".repeat(200), "b".repeat(200), "c".repeat(200), "d".repeat(200), "e".repeat(200));

        assertThatThrownBy(() -> service.requireRegistered(names))
                .isInstanceOf(ScopeCatalogException.class).hasMessageContaining("total length");
        verifyNoInteractions(scopes);
    }

    @Test
    void aScopeNameIsNotAReferenceToItsPrefix() {
        var id = UUID.randomUUID();
        var scope = new ScopeEntity("read", null);
        when(scopes.findByIdForUpdate(id)).thenReturn(Optional.of(scope));
        when(clients.findPersistedScopes()).thenReturn(List.of("reader,read:write", "READ"));

        service.delete(id);

        verify(scopes).delete(scope);
    }
}
