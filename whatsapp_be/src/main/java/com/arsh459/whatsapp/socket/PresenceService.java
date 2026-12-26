package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.user.UserService;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class PresenceService {

    private static final String KEY = "whatsapp:presence";
    private static final String SEPARATOR = "|";
    private static final long EXPIRES_AFTER_MILLIS = Duration.ofSeconds(60).toMillis();

    private final StringRedisTemplate redis;
    private final UserService userService;
    private final ChatBus chatBus;
    private final Set<String> localSessions = ConcurrentHashMap.newKeySet();

    public PresenceService(StringRedisTemplate redis, UserService userService, ChatBus chatBus) {
        this.redis = redis;
        this.userService = userService;
        this.chatBus = chatBus;
    }

    public void connect(UUID userId, UUID sessionId) {
        String session = userId + SEPARATOR + sessionId;
        localSessions.add(session);
        keepAlive(session);
        chatBus.presenceChanged();
    }

    public void disconnect(UUID userId, UUID sessionId) {
        String session = userId + SEPARATOR + sessionId;
        if (localSessions.remove(session)) {
            remove(session);
            chatBus.presenceChanged();
        }
    }

    public Set<UUID> onlineUserIds() {
        return redis.opsForZSet().rangeByScore(KEY, System.currentTimeMillis(), Double.POSITIVE_INFINITY).stream()
                .map(PresenceService::userOf)
                .collect(Collectors.toSet());
    }

    public List<OnlineUser> onlineUsers() {
        return onlineUserIds().stream().map(userId -> new OnlineUser(userId.toString())).toList();
    }

    @Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
    void refresh() {
        localSessions.forEach(this::keepAlive);
        Set<String> expired = redis.opsForZSet().rangeByScore(KEY, 0, System.currentTimeMillis());
        if (!expired.isEmpty()) {
            expired.forEach(this::remove);
            chatBus.presenceChanged();
        }
    }

    private void keepAlive(String session) {
        redis.opsForZSet().add(KEY, session, System.currentTimeMillis() + EXPIRES_AFTER_MILLIS);
    }

    private void remove(String session) {
        Long removed = redis.opsForZSet().remove(KEY, session);
        UUID userId = userOf(session);
        if (removed != null && removed > 0 && !onlineUserIds().contains(userId)) {
            userService.markSeen(userId);
        }
    }

    private static UUID userOf(String session) {
        return UUID.fromString(session.substring(0, session.indexOf(SEPARATOR)));
    }
}
