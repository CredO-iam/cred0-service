package io.cred0.core.clients;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import io.cred0.core.clients.persistence.JpaRegisteredClientEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:registered-client-admin")
@ExtendWith(OutputCaptureExtension.class)
class RegisteredClientControllerIntegrationTest {

    private static final String CLIENTS = "/admin/registered-clients";
    private static final String ID = "sample-internal-id";
    private static final String CLIENT_ID = "sample-client-id";
    private static final Instant EXPIRED = Instant.parse("2000-01-01T00:00:00Z");
    private static final Instant NEW_EXPIRY = Instant.parse("2099-01-01T00:00:00Z");
    private static final String ORIGINAL_SECRET = "original-client-secret-fixture";
    private static final String REPLACEMENT_SECRET = "replacement-client-secret-fixture";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JpaRegisteredClientEntityRepository clients;

    @MockitoSpyBean
    private PasswordEncoder passwordEncoder;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        clients.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void createAndReadEndpointsOmitTheStoredSecret(CapturedOutput output) throws Exception {
        ResultActions created = save(body(ID, ", \"clientSecret\": \"" + ORIGINAL_SECRET + "\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.clientId").value(CLIENT_ID))
                .andExpect(jsonPath("$.clientName").value("Sample client"))
                .andExpect(jsonPath("$.scopes[0]").value("openid"));

        String encoded = storedSecret();
        assertThat(encoded).isNotBlank().isNotEqualTo(ORIGINAL_SECRET);
        assertThat(passwordEncoder.matches(ORIGINAL_SECRET, encoded)).isTrue();
        assertSecretFree(created, "$.clientSecret", ORIGINAL_SECRET, encoded);

        ResultActions listed = mvc.perform(get(CLIENTS).with(user("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clients[0].id").value(ID));
        assertSecretFree(listed, "$.clients[0].clientSecret", ORIGINAL_SECRET, encoded);

        ResultActions byId = mvc.perform(get(CLIENTS + "/{id}", ID).with(user("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(CLIENT_ID));
        assertSecretFree(byId, "$.clientSecret", ORIGINAL_SECRET, encoded);

        ResultActions byClientId = mvc.perform(get(CLIENTS + "/by-client-id/{id}", CLIENT_ID).with(user("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID));
        assertSecretFree(byClientId, "$.clientSecret", ORIGINAL_SECRET, encoded);
        assertThat(output.getAll()).doesNotContain(ORIGINAL_SECRET, encoded);
    }

    @Test
    void absentNullAndBlankEditsPreserveTheStoredSecretAndReplacementChangesIt(CapturedOutput output)
            throws Exception {
        save(body(ID, ", \"clientSecret\": \"" + ORIGINAL_SECRET + "\"")).andExpect(status().isOk());
        String originalEncoding = storedSecret();

        for (String secretField : new String[] {"", ", \"clientSecret\": null", ", \"clientSecret\": \"   \""}) {
            ResultActions preserved = save(body(ID, secretField)).andExpect(status().isOk());
            assertThat(storedSecret()).isEqualTo(originalEncoding);
            assertSecretFree(preserved, "$.clientSecret", ORIGINAL_SECRET, originalEncoding);
        }

        ResultActions replaced = save(body(ID, ", \"clientSecret\": \"" + REPLACEMENT_SECRET + "\""))
                .andExpect(status().isOk());
        String replacementEncoding = storedSecret();
        assertThat(replacementEncoding).isNotBlank().isNotEqualTo(originalEncoding).isNotEqualTo(REPLACEMENT_SECRET);
        assertThat(passwordEncoder.matches(REPLACEMENT_SECRET, replacementEncoding)).isTrue();
        assertThat(passwordEncoder.matches(ORIGINAL_SECRET, replacementEncoding)).isFalse();
        assertSecretFree(replaced, "$.clientSecret", ORIGINAL_SECRET, REPLACEMENT_SECRET,
                originalEncoding, replacementEncoding);
        assertThat(output.getAll()).doesNotContain(ORIGINAL_SECRET, REPLACEMENT_SECRET,
                originalEncoding, replacementEncoding);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", ", \"clientSecretExpiresAt\": null"})
    void replacementOfExpiredSecretWithNoExpiryClearsTheOldExpiry(String expiryField) throws Exception {
        save(body(ID, secretField(ORIGINAL_SECRET) + expiryField(EXPIRED))).andExpect(status().isOk());
        assertThat(storedExpiry()).isEqualTo(EXPIRED);

        save(body(ID, secretField(REPLACEMENT_SECRET) + expiryField)).andExpect(status().isOk());

        assertThat(storedExpiry()).isNull();
        assertThat(passwordEncoder.matches(REPLACEMENT_SECRET, storedSecret())).isTrue();
    }

    @Test
    void retainingTheSecretPreservesItsExpiryWhenNoNewExpiryIsSpecified() throws Exception {
        save(body(ID, secretField(ORIGINAL_SECRET) + expiryField(EXPIRED))).andExpect(status().isOk());
        String originalEncoding = storedSecret();

        save(body(ID, "")).andExpect(status().isOk());
        assertThat(storedExpiry()).isEqualTo(EXPIRED);
        assertThat(storedSecret()).isEqualTo(originalEncoding);

        save(body(ID, ", \"clientSecret\": \"   \", \"clientSecretExpiresAt\": null")).andExpect(status().isOk());
        assertThat(storedExpiry()).isEqualTo(EXPIRED);
        assertThat(storedSecret()).isEqualTo(originalEncoding);

        save(body(ID, expiryField(NEW_EXPIRY))).andExpect(status().isOk());
        assertThat(storedExpiry()).isEqualTo(NEW_EXPIRY);
        assertThat(storedSecret()).isEqualTo(originalEncoding);
    }

    @Test
    void replacementUsesTheExplicitNewExpiry() throws Exception {
        save(body(ID, secretField(ORIGINAL_SECRET) + expiryField(EXPIRED))).andExpect(status().isOk());

        save(body(ID, secretField(REPLACEMENT_SECRET) + expiryField(NEW_EXPIRY))).andExpect(status().isOk());

        assertThat(storedExpiry()).isEqualTo(NEW_EXPIRY);
        assertThat(passwordEncoder.matches(REPLACEMENT_SECRET, storedSecret())).isTrue();
    }

    @Test
    void invalidJsonAndFailedSaveKeepCredentialsOutOfErrorsAndLogs(CapturedOutput output) throws Exception {
        save(body(ID, ", \"clientSecret\": \"" + ORIGINAL_SECRET + "\"")).andExpect(status().isOk());
        String encoded = storedSecret();

        ResultActions invalid = save(body(ID, """
                , "clientSecret": "%s", "clientIdIssuedAt": "%s"
                """.formatted(REPLACEMENT_SECRET, REPLACEMENT_SECRET)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is invalid"));
        assertSecretFree(invalid, "$.clientSecret", ORIGINAL_SECRET, REPLACEMENT_SECRET, encoded);

        var attemptedEncoding = new AtomicReference<String>();
        doAnswer(invocation -> {
            String result = (String) invocation.callRealMethod();
            attemptedEncoding.set(result);
            return result;
        }).when(passwordEncoder).encode(REPLACEMENT_SECRET);

        ResultActions conflict = save(body("different-internal-id", ", \"clientSecret\": \"" + REPLACEMENT_SECRET + "\""))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Registered client persistence failed"));
        String failedEncoding = attemptedEncoding.get();
        assertThat(failedEncoding).isNotBlank().isNotEqualTo(REPLACEMENT_SECRET);
        assertSecretFree(conflict, "$.clientSecret", ORIGINAL_SECRET, REPLACEMENT_SECRET, encoded, failedEncoding);
        assertThat(clients.count()).isEqualTo(1);
        assertThat(storedSecret()).isEqualTo(encoded);
        assertThat(output.getAll()).doesNotContain(ORIGINAL_SECRET, REPLACEMENT_SECRET, encoded, failedEncoding);
    }

    private ResultActions save(String body) throws Exception {
        return mvc.perform(post(CLIENTS).with(user("admin"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private String storedSecret() {
        return clients.findById(ID).orElseThrow().getClientSecret();
    }

    private Instant storedExpiry() {
        return clients.findById(ID).orElseThrow().getClientSecretExpiresAt();
    }

    private static String secretField(String secret) {
        return ", \"clientSecret\": \"" + secret + "\"";
    }

    private static String expiryField(Instant expiry) {
        return ", \"clientSecretExpiresAt\": \"" + expiry + "\"";
    }

    private static String body(String id, String secretField) {
        return """
                {
                  "id": "%s",
                  "clientId": "%s",
                  "clientName": "Sample client",
                  "scopes": ["openid"]%s
                }
                """.formatted(id, CLIENT_ID, secretField);
    }

    private static void assertSecretFree(ResultActions response, String secretPath, String... values) throws Exception {
        response.andExpect(jsonPath(secretPath).doesNotHaveJsonPath());
        assertThat(response.andReturn().getResponse().getContentAsString()).doesNotContain(values);
    }
}
