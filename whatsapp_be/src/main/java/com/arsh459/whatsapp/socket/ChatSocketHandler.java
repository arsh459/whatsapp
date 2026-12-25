package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.conversation.ConversationService;
import com.arsh459.whatsapp.conversation.ConversationSummary;
import com.arsh459.whatsapp.message.MessageResponse;
import com.arsh459.whatsapp.message.MessageService;
import com.arsh459.whatsapp.security.TokenService;
import com.corundumstudio.socketio.AuthTokenResult;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.namespace.Namespace;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ChatSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatSocketHandler.class);
    private static final String USER_ID = "userId";
    private static final String ONLINE_ROOM = "online";
    private static final Executor AFTER_LOGIN_WINDOW =
            CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS);
    private static final AuthTokenResult UNAUTHORIZED =
            new AuthTokenResult(false, Map.of("message", "Unauthorized"));

    private final TokenService tokenService;
    private final ConversationService conversationService;
    private final MessageService messageService;
    private final JsonMapper jsonMapper;
    private final Map<UUID, OnlineUser> onlineUsersBySession = new ConcurrentHashMap<>();

    public ChatSocketHandler(
            TokenService tokenService,
            ConversationService conversationService,
            MessageService messageService,
            JsonMapper jsonMapper) {
        this.tokenService = tokenService;
        this.conversationService = conversationService;
        this.messageService = messageService;
        this.jsonMapper = jsonMapper;
    }

    public void register(SocketIOServer server) {
        server.getNamespace(Namespace.DEFAULT_NAME).addAuthTokenListener(this::authenticate);
        server.addConnectListener(client ->
                AFTER_LOGIN_WINDOW.execute(() -> disconnectIfAnonymous(client)));
        server.addDisconnectListener(client -> leave(server, client));
        server.addEventListener("join", Object.class, (client, ignored, ack) -> join(server, client));
        server.addEventListener("join conversation", String.class, (client, conversationId, ack) ->
                joinConversation(client, conversationId));
        server.addEventListener("send message", Map.class, (client, message, ack) ->
                relayMessage(server, client, message));
        server.addEventListener("typing", String.class, (client, conversationId, ack) -> {
            if (hasJoined(client, conversationId)) {
                server.getRoomOperations(conversationRoom(conversationId))
                        .sendEvent("typing", client, conversationId);
            }
        });
        server.addEventListener("stop typing", String.class, (client, conversationId, ack) -> {
            if (hasJoined(client, conversationId)) {
                server.getRoomOperations(conversationRoom(conversationId)).sendEvent("stop typing", client);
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

    private void join(SocketIOServer server, SocketIOClient client) {
        currentUser(client).ifPresent(userId -> {
            client.joinRoom(ONLINE_ROOM);
            client.joinRoom(userRoom(userId.toString()));
            onlineUsersBySession.put(client.getSessionId(),
                    new OnlineUser(userId.toString(), client.getSessionId().toString()));
            log.debug("User {} connected", userId);
            broadcastOnlineUsers(server);
        });
    }

    private void leave(SocketIOServer server, SocketIOClient client) {
        if (onlineUsersBySession.remove(client.getSessionId()) != null) {
            broadcastOnlineUsers(server);
        }
    }

    private void joinConversation(SocketIOClient client, String conversationId) {
        currentUser(client).ifPresent(userId -> parseId(conversationId)
                .filter(id -> conversationService.isMember(id, userId))
                .ifPresent(id -> client.joinRoom(conversationRoom(id.toString()))));
    }

    private void relayMessage(SocketIOServer server, SocketIOClient client, Map<?, ?> message) {
        if (message == null) {
            return;
        }
        currentUser(client).ifPresent(senderId -> parseId(message.get("_id"))
                .flatMap(messageId -> messageService.findSentMessage(messageId, senderId))
                .ifPresent(sentMessage -> deliver(server, client, senderId, sentMessage)));
    }

    private void deliver(
            SocketIOServer server,
            SocketIOClient client,
            UUID senderId,
            MessageResponse<ConversationSummary> message) {
        Map<?, ?> payload = jsonMapper.convertValue(message, Map.class);
        message.conversation().users().stream()
                .filter(user -> !user.id().equals(senderId))
                .forEach(user -> server.getRoomOperations(userRoom(user.id().toString()))
                        .sendEvent("receive message", client, payload));
    }

    private void broadcastOnlineUsers(SocketIOServer server) {
        Collection<OnlineUser> onlineUsers = onlineUsersBySession.values().stream()
                .collect(Collectors.toMap(OnlineUser::userId, Function.identity(), (first, second) -> first))
                .values();
        server.getRoomOperations(ONLINE_ROOM).sendEvent("get-online-users", List.copyOf(onlineUsers));
    }

    private static Optional<UUID> currentUser(SocketIOClient client) {
        return Optional.ofNullable(client.get(USER_ID));
    }

    private static boolean hasJoined(SocketIOClient client, String conversationId) {
        return conversationId != null && client.getAllRooms().contains(conversationRoom(conversationId));
    }

    private static Optional<UUID> parseId(Object value) {
        if (!(value instanceof String id)) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(id));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private static String userRoom(String userId) {
        return "user:" + userId;
    }

    private static String conversationRoom(String conversationId) {
        return "conversation:" + conversationId;
    }
}
