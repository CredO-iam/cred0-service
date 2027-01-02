package io.cred0.core.scopes;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import io.cred0.core.CoreApplication;
import io.cred0.core.scopes.persistence.ScopeEntity;
import io.cred0.core.scopes.service.ScopeCatalogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class ScopeCatalogRestartIntegrationTest {

    @TempDir
    Path dataDirectory;

    @Test
    void firstStartAndRestartPreserveBuiltInAndCustomScopes() {
        Map<String, UUID> initialIds;
        try (var first = start("create")) {
            var service = first.getBean(ScopeCatalogService.class);
            assertThat(ids(service)).containsOnlyKeys("openid", "profile", "email");
            service.create("records:read", "Records");
            initialIds = ids(service);
        }
        try (var restarted = start("validate")) {
            assertThat(ids(restarted.getBean(ScopeCatalogService.class))).isEqualTo(initialIds);
        }
    }

    private ConfigurableApplicationContext start(String schemaAction) {
        return new SpringApplicationBuilder(CoreApplication.class).run(
                "--server.port=0",
                "--spring.profiles.active=dev",
                "--spring.datasource.url=jdbc:h2:file:" + dataDirectory.resolve("scope-catalog"),
                "--spring.jpa.hibernate.ddl-auto=" + schemaAction);
    }

    private static Map<String, UUID> ids(ScopeCatalogService service) {
        return service.findAll().stream().collect(Collectors.toMap(ScopeEntity::getName, ScopeEntity::getId));
    }
}
