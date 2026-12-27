package io.cred0.core.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class IssuerConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(context -> {
                context.getEnvironment().getPropertySources()
                        .remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
                new ConfigDataApplicationContextInitializer().initialize(context);
            })
            .withUserConfiguration(IssuerConfiguration.class);

    @Test
    void developmentDefault() {
        runner.withPropertyValues("spring.profiles.active=dev").run(context ->
                assertThat(context.getBean(AuthorizationServerSettings.class).getIssuer())
                        .isEqualTo("http://localhost:8080"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"dev", "prod"})
    void configuredIssuerIgnoresRequestHeaders(String profile) {
        var request = new MockHttpServletRequest();
        request.addHeader("Host", "internal:8080");
        request.addHeader("X-Forwarded-Host", "other.example.com");
        request.addHeader("Forwarded", "host=other.example.com;proto=http");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            runner.withPropertyValues("spring.profiles.active=" + profile,
                    "CRED0_PUBLIC_URL=https://auth.example.com:8443").run(context ->
                    assertThat(context.getBean(AuthorizationServerSettings.class).getIssuer())
                            .isEqualTo("https://auth.example.com:8443"));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"spring.profiles.default=default", "spring.profiles.active=prod",
            "spring.profiles.active=dev,prod", "spring.profiles.active=dev,staging"})
    void missingUrlFailsOutsideDevelopment(String profile) {
        runner.withPropertyValues(profile).run(context ->
                assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(IllegalArgumentException.class)
                        .hasStackTraceContaining("CRED0_PUBLIC_URL"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "http://localhost:8080", "https://example.com/path"})
    void invalidConfigurationStopsStartup(String url) {
        runner.withPropertyValues("spring.profiles.active=prod", "CRED0_PUBLIC_URL=" + url).run(context ->
                assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(IllegalArgumentException.class)
                        .hasStackTraceContaining("CRED0_PUBLIC_URL"));
    }
}
