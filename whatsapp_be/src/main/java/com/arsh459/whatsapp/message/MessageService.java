package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.common.Text;
import com.arsh459.whatsapp.conversation.Conversation;
import com.arsh459.whatsapp.conversation.ConversationService;
import com.arsh459.whatsapp.conversation.ConversationSummary;
import com.arsh459.whatsapp.user.UserService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MessageService {

    private final MessageRepository messages;
    private final ConversationService conversationService;
    private final UserService userService;

    public MessageService(
            MessageRepository messages,
            ConversationService conversationService,
            UserService userService) {
        this.messages = messages;
        this.conversationService = conversationService;
        this.userService = userService;
    }

    public MessageResponse<ConversationSummary> send(UUID senderId, SendMessageRequest request) {
        if (request.conversationId() == null || (Text.isEmpty(request.message()) && request.files() == null)) {
            throw ApiException.badRequest("please provide conversation id and message body");
        }
        Conversation conversation = conversationService.getMemberConversation(request.conversationId(), senderId);
        Message message = messages.saveAndFlush(new Message(
                userService.getUser(senderId),
                conversation,
                request.message(),
                request.files() == null ? List.of() : request.files()));
        conversation.setLatestMessage(message);
        return MessageResponse.of(message, ConversationSummary.from(conversation));
    }

    @Transactional(readOnly = true)
    public Optional<MessageResponse<ConversationSummary>> findSentMessage(UUID messageId, UUID senderId) {
        return messages.findByIdAndSenderId(messageId, senderId)
                .map(message -> MessageResponse.of(message, ConversationSummary.from(message.getConversation())));
    }

    @Transactional(readOnly = true)
    public List<MessageResponse<ConversationSummary>> getMessages(UUID conversationId, UUID userId) {
        ConversationSummary conversation =
                ConversationSummary.from(conversationService.getMemberConversation(conversationId, userId));
        return messages.findByConversationIdOrderByCreatedAt(conversationId).stream()
                .map(message -> MessageResponse.of(message, conversation))
                .toList();
    }
}
