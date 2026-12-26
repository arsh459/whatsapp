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
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MessageService {

    private static final int MAX_EMOJI_LENGTH = 32;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_MATCHES = 200;

    private final MessageRepository messages;
    private final OutboxRepository outbox;
    private final ConversationService conversationService;
    private final UserService userService;
    private final ApplicationEventPublisher events;

    public MessageService(
            MessageRepository messages,
            OutboxRepository outbox,
            ConversationService conversationService,
            UserService userService,
            ApplicationEventPublisher events) {
        this.messages = messages;
        this.outbox = outbox;
        this.conversationService = conversationService;
        this.userService = userService;
        this.events = events;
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
                request.files() == null ? List.of() : request.files(),
                findQuoted(request.replyTo(), conversation)));
        conversation.setLatestMessage(message);
        outbox.save(new OutboxEntry(message.getId()));
        events.publishEvent(new MessageSent());
        return MessageResponse.of(message, ConversationSummary.from(conversation));
    }

    public MessageResponse<UUID> edit(UUID messageId, UUID userId, String text) {
        Message message = getOwnMessage(messageId, userId);
        if (Text.isEmpty(text) && message.getFiles().isEmpty()) {
            throw ApiException.badRequest("A message cannot be empty");
        }
        message.edit(text == null ? "" : text);
        return publish(message);
    }

    public MessageResponse<UUID> delete(UUID messageId, UUID userId) {
        Message message = getOwnMessage(messageId, userId);
        message.delete();
        return publish(message);
    }

    public MessageResponse<UUID> react(UUID messageId, UUID userId, String emoji) {
        if (emoji != null && emoji.length() > MAX_EMOJI_LENGTH) {
            throw ApiException.badRequest("This reaction is not supported");
        }
        Message message = getVisibleMessage(messageId, userId);
        message.react(userId, emoji == null ? "" : emoji);
        return publish(message);
    }

    @Transactional(readOnly = true)
    public Optional<MessageResponse<ConversationSummary>> findForDelivery(UUID messageId) {
        return messages.findById(messageId)
                .map(message -> MessageResponse.of(message, ConversationSummary.from(message.getConversation())));
    }

    public boolean markDelivered(UUID messageId, UUID userId) {
        return messages.findById(messageId)
                .filter(message -> !message.getSender().getId().equals(userId))
                .filter(message -> message.getConversation().hasMember(userId))
                .map(message -> {
                    conversationService.markDelivered(message.getConversation(), userId, message.getCreatedAt());
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public MessagePage getMessages(UUID conversationId, UUID userId, UUID before, int limit) {
        ConversationSummary conversation =
                ConversationSummary.from(conversationService.getMemberConversation(conversationId, userId));
        int size = Math.clamp(limit, 1, MAX_PAGE_SIZE);
        List<Message> newestFirst = findPage(conversationId, before, Limit.of(size + 1));
        List<MessageResponse<ConversationSummary>> page = newestFirst.stream()
                .limit(size)
                .map(message -> MessageResponse.of(message, conversation))
                .toList();
        return new MessagePage(page.reversed(), newestFirst.size() > size);
    }

    @Transactional(readOnly = true)
    public List<MessageMatch> search(UUID conversationId, UUID userId, String keyword) {
        conversationService.getMemberConversation(conversationId, userId);
        if (keyword.isBlank()) {
            throw ApiException.badRequest("Please enter something to search for");
        }
        return messages.search(conversationId, Text.containsPattern(keyword.trim()), Limit.of(MAX_MATCHES))
                .reversed();
    }

    private List<Message> findPage(UUID conversationId, UUID before, Limit limit) {
        if (before == null) {
            return messages.findByConversationIdOrderByCreatedAtDescIdDesc(conversationId, limit);
        }
        Message cursor = messages.findById(before)
                .filter(message -> message.getConversation().getId().equals(conversationId))
                .orElseThrow(() -> ApiException.badRequest("Message does not exist"));
        return messages.findOlder(conversationId, cursor.getCreatedAt(), cursor.getId(), limit);
    }

    private Message getOwnMessage(UUID messageId, UUID userId) {
        Message message = getVisibleMessage(messageId, userId);
        if (!message.getSender().getId().equals(userId)) {
            throw ApiException.forbidden("You can only change your own messages");
        }
        return message;
    }

    private Message getVisibleMessage(UUID messageId, UUID userId) {
        Message message = messages.findById(messageId)
                .orElseThrow(() -> ApiException.notFound("Message does not exist"));
        conversationService.getMemberConversation(message.getConversation().getId(), userId);
        if (message.isDeleted()) {
            throw ApiException.badRequest("This message was deleted");
        }
        return message;
    }

    private Message findQuoted(UUID messageId, Conversation conversation) {
        if (messageId == null) {
            return null;
        }
        return messages.findById(messageId)
                .filter(message -> message.getConversation().getId().equals(conversation.getId()))
                .orElseThrow(() -> ApiException.badRequest("The message you are replying to does not exist"));
    }

    private MessageResponse<UUID> publish(Message message) {
        messages.flush();
        Conversation conversation = message.getConversation();
        MessageResponse<UUID> response = MessageResponse.of(message, conversation.getId());
        events.publishEvent(new MessageUpdated(response, conversation.memberIds()));
        return response;
    }
}
