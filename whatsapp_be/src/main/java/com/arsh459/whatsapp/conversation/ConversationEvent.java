package com.arsh459.whatsapp.conversation;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public sealed interface ConversationEvent {

    List<UUID> recipients();

    record Changed(UUID conversationId, List<UUID> recipients) implements ConversationEvent {
    }

    record ReceiptUpdated(ReceiptUpdate receipt, List<UUID> recipients) implements ConversationEvent {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record ReceiptUpdate(UUID conversation, UUID user, Instant deliveredAt, Instant readAt) {
    }
}
