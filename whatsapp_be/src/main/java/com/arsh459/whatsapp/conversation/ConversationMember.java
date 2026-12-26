package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.user.User;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConversationMember(
        @JsonProperty("_id") UUID id,
        String name,
        String email,
        String picture,
        String status,
        Instant lastSeenAt,
        Instant deliveredAt,
        Instant readAt) {

    public static ConversationMember from(User user, Receipt receipt) {
        return new ConversationMember(user.getId(), user.getName(), user.getEmail(), user.getPicture(),
                user.getStatus(), user.getLastSeenAt(),
                receipt == null ? null : receipt.getDeliveredAt(),
                receipt == null ? null : receipt.getReadAt());
    }
}
