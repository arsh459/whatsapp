package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.conversation.ConversationSummary;
import java.util.List;

public record MessagePage(List<MessageResponse<ConversationSummary>> messages, boolean hasMore) {
}
