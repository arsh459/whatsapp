package com.arsh459.whatsapp.conversation;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversation_receipts")
@IdClass(Receipt.Key.class)
public class Receipt {

    public record Key(UUID conversationId, UUID userId) implements Serializable {
    }

    @Id
    private UUID conversationId;

    @Id
    private UUID userId;

    private Instant deliveredAt;

    private Instant readAt;

    protected Receipt() {
    }

    public UUID getConversationId() {
        return conversationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public Instant getReadAt() {
        return readAt;
    }
}
