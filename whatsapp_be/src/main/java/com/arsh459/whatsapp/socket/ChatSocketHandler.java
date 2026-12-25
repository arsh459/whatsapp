package com.arsh459.whatsapp.socket;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ChatSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatSocketHandler.class);
    private static final String ONLINE_USERS = "get-online-users";

    private final Map<UUID, OnlineUser> onlineUsersBySession = new ConcurrentHashMap<>();

    public void register(SocketIOServer server) {
        server.addEventListener("join", String.class, (client, userId, ack) -> join(server, client, userId));
        server.addDisconnectListener(client -> leave(server, client));
        server.addEventListener("join conversation", String.class, (client, conversationId, ack) -> {
            if (conversationId != null) {
                client.joinRoom(conversationId);
            }
        });
        server.addEventListener("send message", Map.class, (client, message, ack) ->
                relayMessage(server, client, message));
        server.addEventListener("typing", String.class, (client, conversationId, ack) -> {
            if (conversationId != null) {
                server.getRoomOperations(conversationId).sendEvent("typing", client, conversationId);
            }
        });
        server.addEventListener("stop typing", String.class, (client, conversationId, ack) -> {
            if (conversationId != null) {
                server.getRoomOperations(conversationId).sendEvent("stop typing", client);
            }
        });
    }

    private void join(SocketIOServer server, SocketIOClient client, String userId) {
        if (userId == null) {
            return;
        }
        client.joinRoom(userId);
        onlineUsersBySession.put(client.getSessionId(), new OnlineUser(userId, client.getSessionId().toString()));
        log.debug("User {} connected", userId);
        broadcastOnlineUsers(server);
    }

    private void leave(SocketIOServer server, SocketIOClient client) {
        onlineUsersBySession.remove(client.getSessionId());
        broadcastOnlineUsers(server);
    }

    private void relayMessage(SocketIOServer server, SocketIOClient client, Map<?, ?> message) {
        if (message == null
                || !(message.get("conversation") instanceof Map<?, ?> conversation)
                || !(conversation.get("users") instanceof List<?> users)
                || !(message.get("sender") instanceof Map<?, ?> sender)) {
            return;
        }
        users.stream()
                .filter(Map.class::isInstance)
                .map(user -> ((Map<?, ?>) user).get("_id"))
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(userId -> !userId.equals(sender.get("_id")))
                .forEach(userId -> server.getRoomOperations(userId).sendEvent("receive message", client, message));
    }

    private void broadcastOnlineUsers(SocketIOServer server) {
        Collection<OnlineUser> onlineUsers = onlineUsersBySession.values().stream()
                .collect(Collectors.toMap(OnlineUser::userId, Function.identity(), (first, second) -> first))
                .values();
        server.getBroadcastOperations().sendEvent(ONLINE_USERS, List.copyOf(onlineUsers));
    }
}
