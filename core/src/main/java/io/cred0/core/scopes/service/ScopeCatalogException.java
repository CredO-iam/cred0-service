package io.cred0.core.scopes.service;

public class ScopeCatalogException extends RuntimeException {

    public enum Reason {
        INVALID, NOT_FOUND, CONFLICT
    }

    private final Reason reason;

    public ScopeCatalogException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
