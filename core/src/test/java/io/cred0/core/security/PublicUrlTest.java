package io.cred0.core.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PublicUrlTest {

    @ParameterizedTest
    @ValueSource(strings = {"https://auth.example.com", "https://auth.example.com:1",
            "https://[::1]:65535", "https://Auth.example.com:443"})
    void preservesIssuerExactly(String value) {
        assertThat(PublicUrl.parse(value, false).origin().toString()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "example.com", "//auth.example.com", "https:auth", "https://",
            "http://auth.example.com", "http://localhost.example.com", "ftp://localhost",
            "https://example.com/", "https://example.com/auth", "https://example.com?",
            "https://example.com#fragment", "https://example.com:", "https://example.com:0",
            "https://example.com:65536", "https://example.com:bad", "https://user:secret@example.com",
            "https://user:secret@bad host"})
    void rejectsInvalidOriginsEvenInDevelopment(String value) {
        assertThatThrownBy(() -> PublicUrl.parse(value, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("CRED0_PUBLIC_URL")
                .hasMessageNotContaining("secret")
                .hasNoCause();
    }

    @Test
    void rejectsLocalHttpOutsideDevelopment() {
        assertThatThrownBy(() -> PublicUrl.parse("http://localhost:8080", false))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
