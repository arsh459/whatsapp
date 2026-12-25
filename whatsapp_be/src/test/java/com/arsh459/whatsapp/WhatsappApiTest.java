package com.arsh459.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = {
        "app.access-token-secret=test-access-secret-test-access-secret",
        "app.refresh-token-secret=test-refresh-secret-test-refresh-secret",
        "app.socket-port=0"
})
@AutoConfigureMockMvc
class WhatsappApiTest {

    @TestConfiguration
    static class Containers {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17");
        }

        @Bean
        GenericContainer<?> s3() {
            return new GenericContainer<>("adobe/s3mock:5.2.3")
                    .withEnv("COM_ADOBE_TESTING_S3MOCK_STORE_INITIAL_BUCKETS", "whatsapp-files")
                    .withExposedPorts(9090)
                    .waitingFor(Wait.forHttp("/").forPort(9090));
        }

        @Bean
        DynamicPropertyRegistrar s3Endpoint(GenericContainer<?> s3) {
            return registry -> registry.add(
                    "app.s3-endpoint", () -> "http://" + s3.getHost() + ":" + s3.getMappedPort(9090));
        }
    }

    record Account(String id, String name, String email, String token, Cookie refreshCookie) {
    }

    @Autowired
    private MockMvc mvc;

    @Test
    void registersLogsInAndRefreshes() throws Exception {
        Account account = register();

        postJson("/auth/login", null, """
                {"email": "%s", "password": "Secret1!"}""".formatted(account.email().toUpperCase()))
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("refreshtoken", true))
                .andExpect(jsonPath("$.message").value("Login success."))
                .andExpect(jsonPath("$.user._id").value(account.id()))
                .andExpect(jsonPath("$.user.status").value("Hey there ! I am using whatsapp"))
                .andExpect(jsonPath("$.user.password").doesNotExist());

        mvc.perform(post("/api/v1/auth/refreshtoken").cookie(account.refreshCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user._id").value(account.id()));
        mvc.perform(post("/api/v1/auth/refreshtoken").cookie(new Cookie("refreshtoken", account.token())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsBadCredentialsAndDuplicateEmail() throws Exception {
        Account account = register();

        postJson("/auth/login", null, """
                {"email": "%s", "password": "wrong"}""".formatted(account.email()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.status").value(404))
                .andExpect(jsonPath("$.error.message").value("Invalid credentials."));
        postJson("/auth/register", null, """
                {"name": "Copy", "email": "%s", "password": "Secret1!"}""".formatted(account.email().toUpperCase()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.message").value(containsString("already exists")));
        postJson("/auth/register", null, """
                {"name": "Long", "email": "long@example.com", "password": "%s"}""".formatted("a".repeat(73)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requiresToken() throws Exception {
        mvc.perform(get("/api/v1/conversation"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.message").value("Unauthorized"));
        mvc.perform(get("/api/v1/conversation").header("Authorization", "Bearer nonsense"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.message").value("Unauthorized"));
        mvc.perform(get("/nowhere"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.message").value("This route does not exist."));
    }

    @Test
    void searchesOtherUsersWithoutExposingPasswords() throws Exception {
        Account alice = register();
        Account bob = register();

        getJson("/user?search=" + bob.name().toUpperCase(), alice.token())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0]._id").value(bob.id()))
                .andExpect(jsonPath("$[0].password").doesNotExist());
        getJson("/user?search=" + alice.name(), alice.token()).andExpect(jsonPath("$", hasSize(0)));
        getJson("/user?search=%25", alice.token()).andExpect(jsonPath("$", hasSize(0)));
        getJson("/user", alice.token()).andExpect(status().isBadRequest());
    }

    @Test
    void exchangesMessagesWithinConversation() throws Exception {
        Account alice = register();
        Account bob = register();
        Account carol = register();

        String conversationId = openConversation(alice, bob);
        assertThat(openConversation(bob, alice)).isEqualTo(conversationId);
        openConversation(alice, carol);

        postJson("/message", alice.token(), """
                {"convo_id": "%s", "message": " hello ",
                 "files": [{"file": {"public_id": "a.pdf", "bytes": 12}, "type": "PDF"}]}""".formatted(conversationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("hello"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.sender._id").value(alice.id()))
                .andExpect(jsonPath("$.conversation._id").value(conversationId))
                .andExpect(jsonPath("$.conversation.users", hasSize(2)));

        getJson("/message/" + conversationId, bob.token())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].files[0].file.public_id").value("a.pdf"))
                .andExpect(jsonPath("$[0].files[0].file.bytes").value(12));
        getJson("/conversation", alice.token())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0]._id").value(conversationId))
                .andExpect(jsonPath("$[0].isGroup").value(false))
                .andExpect(jsonPath("$[0].latestMessage.message").value("hello"))
                .andExpect(jsonPath("$[1].latestMessage").doesNotExist());

        getJson("/message/" + conversationId, carol.token()).andExpect(status().isForbidden());
        postJson("/message", carol.token(), """
                {"convo_id": "%s", "message": "hi"}""".formatted(conversationId)).andExpect(status().isForbidden());
        postJson("/message", alice.token(), """
                {"convo_id": "%s"}""".formatted(conversationId)).andExpect(status().isBadRequest());
        getJson("/message/not-an-id", alice.token()).andExpect(status().isBadRequest());
    }

    @Test
    void storesFilesAndPictures() throws Exception {
        Account alice = register();
        MockMultipartFile document = new MockMultipartFile(
                "file", "my.notes.txt", "text/plain", "hello files".getBytes(StandardCharsets.UTF_8));

        mvc.perform(multipart("/api/v1/files").file(document)).andExpect(status().isUnauthorized());
        String body = mvc.perform(multipart("/api/v1/files").file(document)
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.original_filename").value("my.notes"))
                .andExpect(jsonPath("$.bytes").value(11))
                .andReturn().getResponse().getContentAsString();
        String url = JsonPath.read(body, "$.secure_url");

        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().string("hello files"));
        mvc.perform(get(url).header("Range", "bytes=0-4"))
                .andExpect(status().isPartialContent())
                .andExpect(header().string("Content-Range", "bytes 0-4/11"))
                .andExpect(content().string("hello"));
        mvc.perform(get("/api/v1/files/" + UUID.randomUUID() + ".png")).andExpect(status().isNotFound());

        mvc.perform(multipart("/api/v1/files")
                        .file(new MockMultipartFile("file", "page.html", "text/html", new byte[] {1}))
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart(HttpMethod.PUT, "/api/v1/user/picture").file(document)
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart(HttpMethod.PUT, "/api/v1/user/picture")
                        .file(new MockMultipartFile("file", "me.png", "image/png", new byte[] {1, 2}))
                        .header("Authorization", "Bearer " + alice.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.picture").value(startsWith("/api/v1/files/")));
        postJson("/auth/login", null, """
                {"email": "%s", "password": "Secret1!"}""".formatted(alice.email()))
                .andExpect(jsonPath("$.user.picture").value(startsWith("/api/v1/files/")));
    }

    private Account register() throws Exception {
        String name = "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String email = name + "@example.com";
        MvcResult result = postJson("/auth/register", null, """
                {"name": "%s", "email": "%s", "password": "Secret1!", "picture": "", "status": ""}"""
                .formatted(name, email))
                .andExpect(status().isOk())
                .andReturn();
        String body = result.getResponse().getContentAsString();
        return new Account(JsonPath.read(body, "$.user._id"), name, email, JsonPath.read(body, "$.user.token"),
                result.getResponse().getCookie("refreshtoken"));
    }

    private String openConversation(Account from, Account to) throws Exception {
        String body = postJson("/conversation", from.token(), """
                {"receiver_id": "%s"}""".formatted(to.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.users", hasSize(2)))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$._id");
    }

    private ResultActions getJson(String path, String token) throws Exception {
        return mvc.perform(get(URI.create("/api/v1" + path)).header("Authorization", "Bearer " + token));
    }

    private ResultActions postJson(String path, String token, String body) throws Exception {
        MockHttpServletRequestBuilder request = post("/api/v1" + path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(request);
    }
}
