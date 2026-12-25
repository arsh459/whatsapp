package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.conversation.ConversationSummary;
import com.arsh459.whatsapp.security.CurrentUserId;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/message")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public MessageResponse<ConversationSummary> send(
            @RequestBody SendMessageRequest request,
            @CurrentUserId UUID currentUserId) {
        return messageService.send(currentUserId, request);
    }

    @GetMapping("/{conversationId}")
    public List<MessageResponse<ConversationSummary>> list(
            @PathVariable UUID conversationId,
            @CurrentUserId UUID currentUserId) {
        return messageService.getMessages(conversationId, currentUserId);
    }
}
