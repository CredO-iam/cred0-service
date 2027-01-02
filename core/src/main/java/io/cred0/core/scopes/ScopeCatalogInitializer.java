package io.cred0.core.scopes;

import io.cred0.core.scopes.service.ScopeCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScopeCatalogInitializer implements ApplicationRunner {

    private final ScopeCatalogService scopes;

    @Override
    public void run(ApplicationArguments arguments) {
        scopes.initializeDefaults();
    }
}
