package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.user.User;
import com.arsh459.whatsapp.user.UserService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ConversationService {

    private final ConversationRepository conversations;
    private final UserService userService;

    public ConversationService(ConversationRepository conversations, UserService userService) {
        this.conversations = conversations;
        this.userService = userService;
    }

    public ConversationResponse openConversation(UUID senderId, UUID receiverId) {
        if (receiverId == null) {
            throw ApiException.badRequest("Receiver not provided");
        }
        if (receiverId.equals(senderId)) {
            throw ApiException.badRequest("You cannot start a conversation with yourself");
        }
        Conversation conversation = conversations.findDirectConversations(senderId, receiverId).stream()
                .findFirst()
                .orElseGet(() -> createDirectConversation(senderId, receiverId));
        return ConversationResponse.from(conversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(UUID userId) {
        return conversations.findAllByMember(userId).stream().map(ConversationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public boolean isMember(UUID conversationId, UUID userId) {
        return conversations.existsByIdAndUsersId(conversationId, userId);
    }

    @Transactional(readOnly = true)
    public Conversation getMemberConversation(UUID conversationId, UUID userId) {
        Conversation conversation = conversations.findById(conversationId)
                .orElseThrow(() -> ApiException.notFound("Conversation does not exist"));
        if (!conversation.hasMember(userId)) {
            throw ApiException.forbidden("You are not part of this conversation");
        }
        return conversation;
    }

    private Conversation createDirectConversation(UUID senderId, UUID receiverId) {
        User sender = userService.getUser(senderId);
        User receiver = userService.getUser(receiverId);
        return conversations.saveAndFlush(new Conversation(
                "conversation name", receiver.getPicture(), false, List.of(sender, receiver)));
    }
}
