package com.arsh459.whatsapp.socket;

import com.arsh459.whatsapp.message.MessageService;
import com.arsh459.whatsapp.user.UserSummary;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessage;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamMessageListenerContainerOptions;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamReadRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DeliveryQueue {

    private static final Logger log = LoggerFactory.getLogger(DeliveryQueue.class);
    private static final String STREAM = "whatsapp:deliveries";
    private static final String GROUP = "delivery";
    private static final String MESSAGE_ID = "messageId";
    private static final Duration RETRY_AFTER = Duration.ofSeconds(5);
    private static final Duration ACKNOWLEDGEMENT_TTL = Duration.ofMinutes(10);
    private static final Duration SYNC_MARGIN = Duration.ofSeconds(2);
    private static final int MAX_ATTEMPTS = 5;
    private static final int RETRY_BATCH = 100;

    private final StringRedisTemplate redis;
    private final StreamOperations<String, String, String> stream;
    private final MessageService messageService;
    private final PresenceService presence;
    private final ChatBus chatBus;
    private final String consumerName = UUID.randomUUID().toString();
    private final StreamMessageListenerContainer<String, MapRecord<String, String, String>> container;

    public DeliveryQueue(
            StringRedisTemplate redis,
            MessageService messageService,
            PresenceService presence,
            ChatBus chatBus) {
        this.redis = redis;
        this.stream = redis.opsForStream();
        this.messageService = messageService;
        this.presence = presence;
        this.chatBus = chatBus;
        this.container = StreamMessageListenerContainer.create(
                redis.getRequiredConnectionFactory(),
                StreamMessageListenerContainerOptions.builder().pollTimeout(Duration.ofSeconds(1)).build());
    }

    @EventListener(ApplicationReadyEvent.class)
    void start() {
        createGroup();
        container.register(
                StreamReadRequest.builder(StreamOffset.create(STREAM, ReadOffset.lastConsumed()))
                        .consumer(Consumer.from(GROUP, consumerName))
                        .autoAcknowledge(false)
                        .cancelOnError(error -> false)
                        .errorHandler(this::pauseAfterError)
                        .build(),
                record -> deliver(record, 1));
        container.start();
    }

    @PreDestroy
    void stop() {
        container.stop();
    }

    public void enqueue(UUID messageId) {
        stream.add(STREAM, Map.of(MESSAGE_ID, messageId.toString()));
    }

    public void acknowledge(UUID messageId, UUID userId) {
        if (messageService.markDelivered(messageId, userId)) {
            String key = acknowledgementKey(messageId.toString());
            redis.opsForSet().add(key, userId.toString());
            redis.expire(key, ACKNOWLEDGEMENT_TTL);
        }
    }

    public void markSynced(UUID userId) {
        redis.opsForValue().set(syncKey(userId),
                Instant.now().minus(SYNC_MARGIN).toString(), ACKNOWLEDGEMENT_TTL);
    }

    @Scheduled(fixedDelay = 2, initialDelay = 5, timeUnit = TimeUnit.SECONDS)
    void retryUnacknowledged() {
        createGroup();
        stream.pending(STREAM, GROUP, Range.unbounded(), RETRY_BATCH).stream()
                .filter(pending -> pending.getElapsedTimeSinceLastDelivery().compareTo(RETRY_AFTER) >= 0)
                .forEach(this::retry);
    }

    private void retry(PendingMessage pending) {
        List<MapRecord<String, String, String>> claimed =
                stream.claim(STREAM, GROUP, consumerName, RETRY_AFTER, pending.getId());
        claimed.forEach(record -> {
            if (pending.getTotalDeliveryCount() >= MAX_ATTEMPTS) {
                log.warn("Message {} was not acknowledged after {} attempts",
                        record.getValue().get(MESSAGE_ID), MAX_ATTEMPTS);
                finish(record);
            } else {
                deliver(record, pending.getTotalDeliveryCount() + 1);
            }
        });
    }

    private void deliver(MapRecord<String, String, String> record, long attempt) {
        String messageId = record.getValue().get(MESSAGE_ID);
        messageService.findForDelivery(UUID.fromString(messageId)).ifPresentOrElse(message -> {
            Set<String> acknowledged = redis.opsForSet().members(acknowledgementKey(messageId));
            Set<UUID> online = presence.onlineUserIds();
            List<UUID> waiting = message.conversation().users().stream()
                    .map(UserSummary::id)
                    .filter(userId -> !userId.equals(message.sender().id()))
                    .filter(userId -> !acknowledged.contains(userId.toString()))
                    .filter(userId -> !hasSyncedSince(userId, message.createdAt()))
                    .toList();
            if (waiting.isEmpty() || (attempt > 1 && waiting.stream().noneMatch(online::contains))) {
                finish(record);
                return;
            }
            waiting.forEach(userId ->
                    chatBus.send(ChatSocketHandler.userRoom(userId.toString()), "receive message", message));
        }, () -> finish(record));
    }

    private void finish(MapRecord<String, String, String> record) {
        stream.acknowledge(STREAM, GROUP, record.getId());
        stream.delete(STREAM, record.getId());
    }

    private void createGroup() {
        try {
            stream.createGroup(STREAM, ReadOffset.from("0"), GROUP);
        } catch (RedisSystemException exception) {
            if (!String.valueOf(exception.getMostSpecificCause().getMessage()).contains("BUSYGROUP")) {
                throw exception;
            }
        }
    }

    private void pauseAfterError(Throwable error) {
        log.warn("Could not process a delivery", error);
        try {
            Thread.sleep(Duration.ofSeconds(1));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean hasSyncedSince(UUID userId, Instant sentAt) {
        String syncedAt = redis.opsForValue().get(syncKey(userId));
        return syncedAt != null && Instant.parse(syncedAt).isAfter(sentAt);
    }

    private static String syncKey(UUID userId) {
        return "whatsapp:synced:" + userId;
    }

    private static String acknowledgementKey(String messageId) {
        return "whatsapp:acknowledged:" + messageId;
    }
}
