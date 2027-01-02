package io.cred0.core.scopes.api;

import java.time.Instant;

import io.cred0.core.clients.api.RegisteredClientController;
import io.cred0.core.scopes.service.ScopeCatalogException;
import io.cred0.core.users.api.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {ScopeController.class, RegisteredClientController.class})
public class ScopeApiExceptionHandler {

    @ExceptionHandler(ScopeCatalogException.class)
    public ResponseEntity<ApiErrorResponse> handleScopeError(ScopeCatalogException error, HttpServletRequest request) {
        HttpStatus status = switch (error.reason()) {
            case INVALID -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
        };
        return ResponseEntity.status(status).body(new ApiErrorResponse(
                Instant.now().toString(), status.value(), status.getReasonPhrase(), error.getMessage(), request.getRequestURI()));
    }
}
