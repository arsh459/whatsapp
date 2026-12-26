package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.message.MessageResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConversationResponse(
        @JsonProperty("_id") UUID id,
        String name,
        String picture,
        @JsonProperty("isGroup") boolean group,
        List<ConversationMember> users,
        MessageResponse<UUID> latestMessage,
        UUID admin,
        long unread,
        Instant createdAt,
        Instant updatedAt) {

    public static ConversationResponse from(Conversation conversation, Map<UUID, Receipt> receipts, long unread) {
        return new ConversationResponse(
                conversation.getId(),
                conversation.getName(),
                conversation.getPicture(),
                conversation.isGroup(),
                conversation.getUsers().stream()
                        .map(user -> ConversationMember.from(user, receipts.get(user.getId())))
                        .toList(),
                conversation.getLatestMessage() == null
                        ? null
                        : MessageResponse.of(conversation.getLatestMessage(), conversation.getId()),
                conversation.getAdmin() == null ? null : conversation.getAdmin().getId(),
                unread,
                conversation.getCreatedAt(),
                conversation.getUpdatedAt());
    }
}
