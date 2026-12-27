package io.cred0.core.security;

import java.util.Arrays;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;

@Configuration(proxyBeanMethods = false)
class IssuerConfiguration {

    @Bean
    PublicUrl publicUrl(Environment environment) {
        String[] profiles = environment.getActiveProfiles();
        if (profiles.length == 0) {
            profiles = environment.getDefaultProfiles();
        }
        boolean development = Arrays.equals(profiles, new String[]{"dev"});
        return PublicUrl.parse(environment.getRequiredProperty("cred0.public-url"), development);
    }

    @Bean
    AuthorizationServerSettings authorizationServerSettings(PublicUrl publicUrl) {
        return AuthorizationServerSettings.builder().issuer(publicUrl.origin().toString()).build();
    }
}
