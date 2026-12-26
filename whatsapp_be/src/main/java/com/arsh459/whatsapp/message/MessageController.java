package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.conversation.ConversationSummary;
import com.arsh459.whatsapp.security.CurrentUserId;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public MessagePage list(
            @PathVariable UUID conversationId,
            @RequestParam(required = false) UUID before,
            @RequestParam(defaultValue = "30") int limit,
            @CurrentUserId UUID currentUserId) {
        return messageService.getMessages(conversationId, currentUserId, before, limit);
    }

    @GetMapping("/{conversationId}/search")
    public List<MessageMatch> search(
            @PathVariable UUID conversationId,
            @RequestParam String keyword,
            @CurrentUserId UUID currentUserId) {
        return messageService.search(conversationId, currentUserId, keyword);
    }

    @PutMapping("/{messageId}")
    public MessageResponse<UUID> edit(
            @PathVariable UUID messageId,
            @RequestBody EditMessageRequest request,
            @CurrentUserId UUID currentUserId) {
        return messageService.edit(messageId, currentUserId, request.message());
    }

    @DeleteMapping("/{messageId}")
    public MessageResponse<UUID> delete(@PathVariable UUID messageId, @CurrentUserId UUID currentUserId) {
        return messageService.delete(messageId, currentUserId);
    }

    @PutMapping("/{messageId}/reaction")
    public MessageResponse<UUID> react(
            @PathVariable UUID messageId,
            @RequestBody ReactionRequest request,
            @CurrentUserId UUID currentUserId) {
        return messageService.react(messageId, currentUserId, request.emoji());
    }
}
