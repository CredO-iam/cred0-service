package io.cred0.core.scopes.api;

import io.cred0.core.scopes.api.ScopeController.ScopeResponse;
import io.cred0.core.scopes.persistence.ScopeEntity;

final class ScopeResponseMapper {

    private ScopeResponseMapper() {
    }

    static ScopeResponse toDto(ScopeEntity scope) {
        return new ScopeResponse(scope.getId(), scope.getName(), scope.getDescription());
    }
}
