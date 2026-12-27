package io.cred0.core.security;

import java.net.URI;
import java.net.URISyntaxException;

public record PublicUrl(URI origin) {

    static PublicUrl parse(String value, boolean development) {
        try {
            URI uri = new URI(value);
            boolean localHttp = development && "http".equals(uri.getScheme())
                    && "localhost".equalsIgnoreCase(uri.getHost());
            if (("https".equals(uri.getScheme()) || localHttp)
                    && uri.getHost() != null
                    && uri.getRawUserInfo() == null
                    && uri.getRawPath().isEmpty()
                    && uri.getRawQuery() == null
                    && uri.getRawFragment() == null
                    && !uri.getRawAuthority().endsWith(":")
                    && uri.getPort() != 0 && uri.getPort() <= 65535) {
                return new PublicUrl(uri);
            }
        } catch (URISyntaxException ignored) {
            // The parser exception includes the submitted URL, possibly with credentials.
        }
        throw new IllegalArgumentException("Set CRED0_PUBLIC_URL to an HTTPS origin such as "
                + "https://auth.example.com with optional port 1-65535 and no trailing slash, "
                + "credentials, path, query or fragment. Only dev permits http://localhost.");
    }
}
