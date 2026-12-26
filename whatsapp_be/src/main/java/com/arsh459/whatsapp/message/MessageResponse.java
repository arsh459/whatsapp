package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.user.UserSummary;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageResponse<C>(
        @JsonProperty("_id") UUID id,
        UserSummary sender,
        String message,
        C conversation,
        List<Map<String, Object>> files,
        QuotedMessage replyTo,
        Map<UUID, String> reactions,
        boolean edited,
        boolean deleted,
        Instant createdAt,
        Instant updatedAt) {

    public static <C> MessageResponse<C> of(Message message, C conversation) {
        return new MessageResponse<>(message.getId(), UserSummary.from(message.getSender()), message.getText(),
                conversation, message.getFiles(),
                message.getReplyTo() == null ? null : QuotedMessage.from(message.getReplyTo()),
                Map.copyOf(message.getReactions()), message.isEdited(), message.isDeleted(),
                message.getCreatedAt(), message.getUpdatedAt());
    }
}
