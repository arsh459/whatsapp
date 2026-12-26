package com.arsh459.whatsapp.socket;

import com.corundumstudio.socketio.SocketIOServer;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ChatBus {

    static final ChannelTopic EVENTS = new ChannelTopic("whatsapp:events");
    static final ChannelTopic PRESENCE = new ChannelTopic("whatsapp:presence-changed");

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;

    public ChatBus(StringRedisTemplate redis, JsonMapper jsonMapper) {
        this.redis = redis;
        this.jsonMapper = jsonMapper;
    }

    public void send(String room, String name, Object data) {
        publish(new SocketEvent(room, name, data, null));
    }

    public void sendToOthers(String room, String name, Object data, String senderSession) {
        publish(new SocketEvent(room, name, data, senderSession));
    }

    public void presenceChanged() {
        redis.convertAndSend(PRESENCE.getTopic(), "");
    }

    private void publish(SocketEvent event) {
        redis.convertAndSend(EVENTS.getTopic(), jsonMapper.writeValueAsString(event));
    }

    @Configuration
    static class Subscriptions {

        @Bean
        RedisMessageListenerContainer chatBusSubscriptions(
                RedisConnectionFactory connectionFactory,
                SocketIOServer server,
                PresenceService presence,
                JsonMapper jsonMapper) {
            var container = new RedisMessageListenerContainer();
            container.setConnectionFactory(connectionFactory);
            container.setTaskExecutor(Executors.newSingleThreadExecutor(
                    Thread.ofPlatform().daemon().name("chat-bus").factory()));
            container.setSubscriptionExecutor(new SimpleAsyncTaskExecutor("chat-bus-subscription-"));
            container.addMessageListener((message, pattern) ->
                    sendToLocalClients(server, jsonMapper.readValue(message.getBody(), SocketEvent.class)), EVENTS);
            container.addMessageListener((message, pattern) ->
                    server.getRoomOperations(ChatSocketHandler.ONLINE_ROOM)
                            .sendEvent("get-online-users", presence.onlineUsers()), PRESENCE);
            return container;
        }

        private static void sendToLocalClients(SocketIOServer server, SocketEvent event) {
            server.getRoomOperations(event.room()).getClients().stream()
                    .filter(client -> !client.getSessionId().toString().equals(event.excludedSession()))
                    .forEach(client -> client.sendEvent(event.name(), event.data()));
        }
    }
}
