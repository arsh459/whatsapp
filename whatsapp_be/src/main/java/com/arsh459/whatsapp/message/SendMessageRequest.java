package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.common.Text;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record SendMessageRequest(
        String message,
        @JsonProperty("convo_id") UUID conversationId,
        List<Map<String, Object>> files,
        @JsonProperty("reply_to") UUID replyTo) {

    public SendMessageRequest {
        message = Text.trim(message);
    }
}
