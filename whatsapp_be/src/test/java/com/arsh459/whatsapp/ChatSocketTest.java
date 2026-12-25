package com.arsh459.whatsapp;

import static org.assertj.core.api.Assertions.assertThat;

import com.arsh459.whatsapp.conversation.ConversationResponse;
import com.arsh459.whatsapp.conversation.ConversationService;
import com.arsh459.whatsapp.message.MessageService;
import com.arsh459.whatsapp.message.SendMessageRequest;
import com.arsh459.whatsapp.security.TokenService;
import com.arsh459.whatsapp.user.User;
import com.arsh459.whatsapp.user.UserRepository;
import io.socket.client.IO;
import io.socket.client.Socket;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.TestSocketUtils;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = {
        "app.access-token-secret=test-access-secret-test-access-secret",
        "app.refresh-token-secret=test-refresh-secret-test-refresh-secret"
})
class ChatSocketTest {

    private static final int SOCKET_PORT = TestSocketUtils.findAvailableTcpPort();

    @TestConfiguration
    static class Containers {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:17");
        }
    }

    @DynamicPropertySource
    static void socketPort(DynamicPropertyRegistry registry) {
        registry.add("app.socket-port", () -> SOCKET_PORT);
    }

    @Autowired
    private UserRepository users;
    @Autowired
    private TokenService tokens;
    @Autowired
    private ConversationService conversations;
    @Autowired
    private MessageService messages;

    private final List<Socket> sockets = new ArrayList<>();

    @AfterEach
    void closeSockets() {
        sockets.forEach(Socket::close);
    }

    @Test
    void rejectsConnectionsWithoutValidAccessToken() throws Exception {
        User alice = createUser();

        assertRejected(null);
        assertRejected(Map.of());
        assertRejected(Map.of("token", "nonsense"));
        assertRejected(Map.of("token", tokens.createRefreshToken(alice.getId())));
    }

    @Test
    void joinsOnlyAsTheAuthenticatedUser() throws Exception {
        User alice = createUser();
        User bob = createUser();
        User mallory = createUser();
        ConversationResponse conversation = conversations.openConversation(alice.getId(), bob.getId());

        Socket bobSocket = connect(bob);
        Socket mallorySocket = connect(mallory);
        BlockingQueue<Object> bobMessages = listen(bobSocket, "receive message");
        BlockingQueue<Object> malloryMessages = listen(mallorySocket, "receive message");
        BlockingQueue<Object> malloryTyping = listen(mallorySocket, "typing");
        BlockingQueue<Object> bobTyping = listen(bobSocket, "typing");
        join(bobSocket, bob.getId());
        join(mallorySocket, bob.getId());
        Socket aliceSocket = connect(alice);
        join(aliceSocket, alice.getId());

        String conversationId = conversation.id().toString();
        for (Socket socket : List.of(aliceSocket, bobSocket, mallorySocket)) {
            socket.emit("join conversation", conversationId);
        }
        Thread.sleep(500);
        mallorySocket.emit("typing", conversationId);
        assertThat(bobTyping.poll(500, TimeUnit.MILLISECONDS)).isNull();
        aliceSocket.emit("typing", conversationId);
        assertThat(bobTyping.poll(5, TimeUnit.SECONDS)).isEqualTo(conversationId);

        String messageId = messages.send(alice.getId(),
                new SendMessageRequest("secret", conversation.id(), List.of())).id().toString();
        mallorySocket.emit("send message", new JSONObject(Map.of("_id", messageId)));
        assertThat(bobMessages.poll(500, TimeUnit.MILLISECONDS)).isNull();

        aliceSocket.emit("send message", new JSONObject(Map.of("_id", messageId, "message", "forged")));
        JSONObject received = (JSONObject) bobMessages.poll(5, TimeUnit.SECONDS);
        assertThat(received).isNotNull();
        assertThat(received.getString("message")).isEqualTo("secret");
        assertThat(received.getString("createdAt")).isNotEmpty();
        assertThat(received.getJSONObject("sender").getString("_id")).isEqualTo(alice.getId().toString());

        assertThat(malloryMessages.poll(500, TimeUnit.MILLISECONDS)).isNull();
        assertThat(malloryTyping).isEmpty();
    }

    private void assertRejected(Map<String, String> auth) throws Exception {
        Socket socket = socket(auth);
        BlockingQueue<Object> onlineUsers = listen(socket, "get-online-users");
        BlockingQueue<Object> rejections = listen(socket, Socket.EVENT_CONNECT_ERROR);
        socket.on(Socket.EVENT_DISCONNECT, arguments -> rejections.add(Socket.EVENT_DISCONNECT));
        socket.connect();
        socket.emit("join", UUID.randomUUID().toString());
        assertThat(rejections.poll(10, TimeUnit.SECONDS)).as("rejection for %s", auth).isNotNull();
        assertThat(socket.connected()).isFalse();
        assertThat(onlineUsers.poll(300, TimeUnit.MILLISECONDS)).isNull();
    }

    private Socket connect(User user) throws Exception {
        Socket socket = socket(Map.of("token", tokens.createAccessToken(user.getId())));
        BlockingQueue<Object> connected = listen(socket, Socket.EVENT_CONNECT);
        socket.connect();
        assertThat(connected.poll(5, TimeUnit.SECONDS)).isNotNull();
        return socket;
    }

    private void join(Socket socket, UUID userId) throws Exception {
        BlockingQueue<Object> onlineUsers = listen(socket, "get-online-users");
        socket.emit("join", userId.toString());
        assertThat(onlineUsers.poll(5, TimeUnit.SECONDS)).isNotNull();
    }

    private Socket socket(Map<String, String> auth) {
        IO.Options options = new IO.Options();
        options.forceNew = true;
        options.reconnection = false;
        options.auth = auth;
        Socket socket = IO.socket(URI.create("http://localhost:" + SOCKET_PORT), options);
        sockets.add(socket);
        return socket;
    }

    private static BlockingQueue<Object> listen(Socket socket, String event) {
        BlockingQueue<Object> received = new LinkedBlockingQueue<>();
        socket.on(event, arguments -> received.add(arguments.length == 0 ? event : arguments[0]));
        return received;
    }

    private User createUser() {
        String name = "u" + UUID.randomUUID().toString().substring(0, 8);
        return users.saveAndFlush(new User(name, name + "@example.com", "picture", "status", "password"));
    }
}
