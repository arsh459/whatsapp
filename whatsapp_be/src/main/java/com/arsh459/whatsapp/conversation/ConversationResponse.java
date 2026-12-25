package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.message.MessageResponse;
import com.arsh459.whatsapp.user.UserResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConversationResponse(
        @JsonProperty("_id") UUID id,
        String name,
        String picture,
        @JsonProperty("isGroup") boolean group,
        List<UserResponse> users,
        MessageResponse<UUID> latestMessage,
        UserResponse admin,
        Instant createdAt,
        Instant updatedAt) {

    public static ConversationResponse from(Conversation conversation) {
        return new ConversationResponse(
                conversation.getId(),
                conversation.getName(),
                conversation.getPicture(),
                conversation.isGroup(),
                conversation.getUsers().stream().map(UserResponse::from).toList(),
                conversation.getLatestMessage() == null
                        ? null
                        : MessageResponse.of(conversation.getLatestMessage(), conversation.getId()),
                conversation.getAdmin() == null ? null : UserResponse.from(conversation.getAdmin()),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt());
    }
}
