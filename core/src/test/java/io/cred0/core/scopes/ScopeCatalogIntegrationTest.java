package io.cred0.core.scopes;

import java.util.UUID;

import io.cred0.core.clients.service.JpaRegisteredClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:scope-catalog")
class ScopeCatalogIntegrationTest {

    private static final String SCOPES = "/admin/scopes";
    private static final String CLIENTS = "/admin/registered-clients";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JpaRegisteredClientRepository clients;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void createsReadsUpdatesAndDeletesAnUnreferencedScope() throws Exception {
        var id = createScope("payments:read");
        mvc.perform(get(SCOPES).with(user("admin"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.scopes[*].name", hasItems("openid", "profile", "email", "payments:read")));

        mvc.perform(get(SCOPES + "/{id}", id).with(user("admin")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("payments:read"));

        reviseScope(id, "payments:write").andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("payments:write"))
                .andExpect(jsonPath("$.description").value("Updated"));

        mvc.perform(delete(SCOPES + "/{id}", id).with(user("admin"))).andExpect(status().isNoContent());
        mvc.perform(get(SCOPES + "/{id}", id).with(user("admin")))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.message").value("Scope not found"));
    }

    @Test
    void rejectsDuplicateMalformedAndMissingScopesAndProtectsInitialEntries() throws Exception {
        postScope("openid").andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Scope name already exists"));
        postScope("read,write").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        var missing = UUID.randomUUID().toString();
        reviseScope(missing, "profile").andExpect(status().isNotFound());
        mvc.perform(delete(SCOPES + "/{id}", missing).with(user("admin"))).andExpect(status().isNotFound());
        mvc.perform(get(SCOPES + "/{id}", "not-a-uuid").with(user("admin"))).andExpect(status().isBadRequest());

        var listed = mvc.perform(get(SCOPES).with(user("admin"))).andReturn().getResponse().getContentAsString();
        for (var entry : JSON.readTree(listed).path("scopes")) {
            if ("openid".equals(entry.path("name").asText())) {
                mvc.perform(delete(SCOPES + "/{id}", entry.path("id").asText()).with(user("admin")))
                        .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(
                                "An initial scope cannot be renamed or deleted"));
                return;
            }
        }
        throw new AssertionError("The initial openid scope was not found");
    }

    @Test
    void clientWritesRejectUnknownNamesAndProtectReferencedScopeNames() throws Exception {
        var id = createScope("catalog:read");
        saveClient("catalog:read", "Catalog fixture").andExpect(status().isOk())
                .andExpect(jsonPath("$.scopes[0]").value("catalog:read"))
                .andExpect(jsonPath("$.clientSecret").doesNotHaveJsonPath());

        saveClient("catalog:missing", "Rejected edit").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Registered client scopes must exist in the scope catalog"))
                .andExpect(content().string(not(containsString("client-secret-fixture"))));

        mvc.perform(get(CLIENTS + "/catalog-client").with(user("admin"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.clientName").value("Catalog fixture"))
                .andExpect(jsonPath("$.scopes[0]").value("catalog:read"));

        reviseScope(id, "catalog:renamed").andExpect(status().isConflict());
        reviseScope(id, "catalog:read").andExpect(status().isOk());
        mvc.perform(delete(SCOPES + "/{id}", id).with(user("admin"))).andExpect(status().isConflict());

        saveClient("profile", "Catalog fixture").andExpect(status().isOk());
        mvc.perform(delete(SCOPES + "/{id}", id).with(user("admin"))).andExpect(status().isNoContent());
    }

    @Test
    void legacyScopeRemainsReadableAndCanBeRegisteredWithoutChangingClientData() throws Exception {
        clients.save(RegisteredClient.withId("legacy-client").clientId("legacy-client")
                .clientName("Legacy fixture").clientSecret("{noop}legacy-test-fixture")
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS).scope("legacy:read").build());

        mvc.perform(get(CLIENTS + "/legacy-client").with(user("admin"))).andExpect(status().isOk())
                .andExpect(jsonPath("$.scopes[0]").value("legacy:read"));

        var id = createScope("legacy:read");
        mvc.perform(delete(SCOPES + "/{id}", id).with(user("admin"))).andExpect(status().isConflict());
    }

    private String createScope(String name) throws Exception {
        return JSON.readTree(postScope(name).andExpect(status().isCreated()).andReturn().getResponse()
                .getContentAsString()).path("id").asText();
    }

    private ResultActions postScope(String name) throws Exception {
        return mvc.perform(post(SCOPES).with(user("admin")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + name + "\"}"));
    }

    private ResultActions reviseScope(String id, String name) throws Exception {
        return mvc.perform(put(SCOPES + "/{id}", id).with(user("admin")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"" + name + "\", \"description\": \"Updated\"}"));
    }

    private ResultActions saveClient(String scope, String clientName) throws Exception {
        return mvc.perform(post(CLIENTS).with(user("admin")).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"id":"catalog-client","clientId":"catalog-client","clientName":"%s",
                         "scopes":["%s"],"clientSecret":"client-secret-fixture"}
                        """.formatted(clientName, scope)));
    }
}
