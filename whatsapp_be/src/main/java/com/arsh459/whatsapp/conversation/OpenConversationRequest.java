package com.arsh459.whatsapp.conversation;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record OpenConversationRequest(@JsonProperty("receiver_id") UUID receiverId) {
}
