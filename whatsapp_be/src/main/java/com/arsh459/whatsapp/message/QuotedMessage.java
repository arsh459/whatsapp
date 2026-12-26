package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.user.UserSummary;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record QuotedMessage(
        @JsonProperty("_id") UUID id,
        UserSummary sender,
        String message,
        int fileCount,
        boolean deleted) {

    public static QuotedMessage from(Message message) {
        return new QuotedMessage(message.getId(), UserSummary.from(message.getSender()), message.getText(),
                message.getFiles().size(), message.isDeleted());
    }
}
