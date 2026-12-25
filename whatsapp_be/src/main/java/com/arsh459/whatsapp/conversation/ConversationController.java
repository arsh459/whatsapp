package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.security.CurrentUserId;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/conversation")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    public ConversationResponse open(
            @RequestBody OpenConversationRequest request,
            @CurrentUserId UUID currentUserId) {
        return conversationService.openConversation(currentUserId, request.receiverId());
    }

    @GetMapping
    public List<ConversationResponse> list(@CurrentUserId UUID currentUserId) {
        return conversationService.getConversations(currentUserId);
    }
}
