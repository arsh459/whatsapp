package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.user.UserSummary;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.UUID;

public record ConversationSummary(
        @JsonProperty("_id") UUID id,
        String name,
        String picture,
        @JsonProperty("isGroup") boolean group,
        List<UserSummary> users) {

    public static ConversationSummary from(Conversation conversation) {
        return new ConversationSummary(
                conversation.getId(),
                conversation.getName(),
                conversation.getPicture(),
                conversation.isGroup(),
                conversation.getUsers().stream().map(UserSummary::from).toList());
    }
}
