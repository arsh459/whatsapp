package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.conversation.ConversationService;
import com.arsh459.whatsapp.security.TokenService;
import com.corundumstudio.socketio.AuthTokenResult;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.namespace.Namespace;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ChatSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatSocketHandler.class);
    private static final String USER_ID = "userId";
    static final String ONLINE_ROOM = "online";
    private static final Executor AFTER_LOGIN_WINDOW =
            CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS);
    private static final AuthTokenResult UNAUTHORIZED =
            new AuthTokenResult(false, Map.of("message", "Unauthorized"));

    private final TokenService tokenService;
    private final ConversationService conversationService;
    private final PresenceService presence;
    private final DeliveryQueue deliveryQueue;
    private final ChatBus chatBus;

    public ChatSocketHandler(
            TokenService tokenService,
            ConversationService conversationService,
            PresenceService presence,
            DeliveryQueue deliveryQueue,
            ChatBus chatBus) {
        this.tokenService = tokenService;
        this.conversationService = conversationService;
        this.presence = presence;
        this.deliveryQueue = deliveryQueue;
        this.chatBus = chatBus;
    }

    public void register(SocketIOServer server) {
        server.getNamespace(Namespace.DEFAULT_NAME).addAuthTokenListener(this::authenticate);
        server.addConnectListener(client ->
                AFTER_LOGIN_WINDOW.execute(() -> disconnectIfAnonymous(client)));
        server.addDisconnectListener(this::leave);
        server.addEventListener("join", Object.class, (client, ignored, ack) -> join(client));
        server.addEventListener("join conversation", String.class, (client, conversationId, ack) ->
                joinConversation(client, conversationId));
        server.addEventListener("message received", String.class, (client, messageId, ack) ->
                acknowledge(client, messageId));
        server.addEventListener("typing", String.class, (client, conversationId, ack) -> {
            if (hasJoined(client, conversationId)) {
                chatBus.sendToOthers(conversationRoom(conversationId), "typing", conversationId,
                        client.getSessionId().toString());
            }
        });
        server.addEventListener("stop typing", String.class, (client, conversationId, ack) -> {
            if (hasJoined(client, conversationId)) {
                chatBus.sendToOthers(conversationRoom(conversationId), "stop typing", conversationId,
                        client.getSessionId().toString());
            }
        });
    }

    private AuthTokenResult authenticate(Object credentials, SocketIOClient client) {
        if (!(credentials instanceof Map<?, ?> values) || !(values.get("token") instanceof String token)) {
            return UNAUTHORIZED;
        }
        return tokenService.verifyAccessToken(token)
                .map(userId -> {
                    client.set(USER_ID, userId);
                    return AuthTokenResult.AuthTokenResultSuccess;
                })
                .orElse(UNAUTHORIZED);
    }

    private void disconnectIfAnonymous(SocketIOClient client) {
        if (currentUser(client).isEmpty()) {
            client.disconnect();
        }
    }

    private void join(SocketIOClient client) {
        currentUser(client).ifPresent(userId -> {
            client.joinRoom(ONLINE_ROOM);
            client.joinRoom(userRoom(userId.toString()));
            deliveryQueue.markSynced(userId);
            presence.connect(userId, client.getSessionId());
            log.debug("User {} connected", userId);
            conversationService.markAllDelivered(userId);
        });
    }

    private void leave(SocketIOClient client) {
        currentUser(client).ifPresent(userId -> presence.disconnect(userId, client.getSessionId()));
    }

    private void joinConversation(SocketIOClient client, String conversationId) {
        currentUser(client).ifPresent(userId -> parseId(conversationId)
                .filter(id -> conversationService.isMember(id, userId))
                .ifPresent(id -> client.joinRoom(conversationRoom(id.toString()))));
    }

    private void acknowledge(SocketIOClient client, String messageId) {
        currentUser(client).ifPresent(userId ->
                parseId(messageId).ifPresent(id -> deliveryQueue.acknowledge(id, userId)));
    }

    private static Optional<UUID> currentUser(SocketIOClient client) {
        return Optional.ofNullable(client.get(USER_ID));
    }

    private static boolean hasJoined(SocketIOClient client, String conversationId) {
        return conversationId != null && client.getAllRooms().contains(conversationRoom(conversationId));
    }

    private static Optional<UUID> parseId(String id) {
        try {
            return Optional.of(UUID.fromString(id));
        } catch (IllegalArgumentException | NullPointerException exception) {
            return Optional.empty();
        }
    }

    static String userRoom(String userId) {
        return "user:" + userId;
    }

    private static String conversationRoom(String conversationId) {
        return "conversation:" + conversationId;
    }
}
