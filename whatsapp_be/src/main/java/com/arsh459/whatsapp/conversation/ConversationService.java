package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.common.ApiException;
import com.arsh459.whatsapp.common.Text;
import com.arsh459.whatsapp.config.AppProperties;
import com.arsh459.whatsapp.user.User;
import com.arsh459.whatsapp.user.UserService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ConversationService {

    private static final int MAX_GROUP_NAME_LENGTH = 50;
    private static final int MAX_GROUP_MEMBERS = 100;

    private final ConversationRepository conversations;
    private final ReceiptRepository receipts;
    private final UserService userService;
    private final AppProperties properties;
    private final ApplicationEventPublisher events;

    public ConversationService(
            ConversationRepository conversations,
            ReceiptRepository receipts,
            UserService userService,
            AppProperties properties,
            ApplicationEventPublisher events) {
        this.conversations = conversations;
        this.receipts = receipts;
        this.userService = userService;
        this.properties = properties;
        this.events = events;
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
        return describe(conversation, senderId);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getConversations(UUID userId) {
        return describe(conversations.findAllByMember(userId), userId);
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

    public ConversationResponse createGroup(UUID adminId, GroupRequest request) {
        List<User> members = Stream.concat(Stream.of(adminId), request.users().stream())
                .distinct()
                .map(userService::getUser)
                .toList();
        if (members.size() < 2) {
            throw ApiException.badRequest("Please add at least one member");
        }
        requireRoomFor(members.size());
        Conversation group = new Conversation(
                validGroupName(request.name()), properties.defaultPicture(), true, members);
        group.setAdmin(members.getFirst());
        conversations.saveAndFlush(group);
        startReceipts(group, members);
        publishChange(group, List.of());
        return describe(group, adminId);
    }

    public ConversationResponse renameGroup(UUID groupId, UUID userId, GroupRequest request) {
        Conversation group = getManagedGroup(groupId, userId);
        group.setName(validGroupName(request.name()));
        publishChange(group, List.of());
        return describe(group, userId);
    }

    public ConversationResponse changeGroupPicture(UUID groupId, UUID userId, String picture) {
        Conversation group = getManagedGroup(groupId, userId);
        group.setPicture(picture);
        publishChange(group, List.of());
        return describe(group, userId);
    }

    public ConversationResponse addMembers(UUID groupId, UUID userId, GroupRequest request) {
        Conversation group = getManagedGroup(groupId, userId);
        List<User> added = request.users().stream()
                .filter(id -> !group.hasMember(id))
                .map(userService::getUser)
                .toList();
        requireRoomFor(group.getUsers().size() + added.size());
        group.getUsers().addAll(added);
        startReceipts(group, added);
        publishChange(group, List.of());
        return describe(group, userId);
    }

    public void removeMember(UUID groupId, UUID userId, UUID memberId) {
        Conversation group = userId.equals(memberId) ? getGroup(groupId, userId) : getManagedGroup(groupId, userId);
        if (!group.hasMember(memberId)) {
            throw ApiException.notFound("This person is not in the group");
        }
        group.getUsers().removeIf(user -> user.getId().equals(memberId));
        if (group.getUsers().isEmpty()) {
            conversations.delete(group);
        } else {
            if (group.isAdmin(memberId)) {
                group.setAdmin(group.getUsers().iterator().next());
            }
            receipts.remove(groupId, memberId);
        }
        publishChange(group, List.of(memberId));
    }

    @Transactional(readOnly = true)
    public void requireManagedGroup(UUID groupId, UUID userId) {
        getManagedGroup(groupId, userId);
    }

    public void markRead(UUID conversationId, UUID userId) {
        Conversation conversation = getMemberConversation(conversationId, userId);
        Instant now = Instant.now();
        receipts.markRead(conversationId, userId, now);
        publishReceipt(conversation, new ConversationEvent.ReceiptUpdate(conversationId, userId, now, now));
    }

    public void markDelivered(Conversation conversation, UUID userId, Instant at) {
        receipts.markDelivered(conversation.getId(), userId, at);
        publishReceipt(conversation,
                new ConversationEvent.ReceiptUpdate(conversation.getId(), userId, at, null));
    }

    public void markAllDelivered(UUID userId) {
        conversations.findAllById(receipts.findUndeliveredConversationIds(userId))
                .forEach(conversation -> markDelivered(conversation, userId, Instant.now()));
    }

    private void startReceipts(Conversation conversation, Collection<User> members) {
        Instant now = Instant.now();
        members.forEach(member -> receipts.markRead(conversation.getId(), member.getId(), now));
    }

    private void publishReceipt(Conversation conversation, ConversationEvent.ReceiptUpdate receipt) {
        events.publishEvent(new ConversationEvent.ReceiptUpdated(receipt, conversation.memberIds()));
    }

    private void publishChange(Conversation conversation, List<UUID> formerMembers) {
        List<UUID> recipients = new ArrayList<>(conversation.memberIds());
        recipients.addAll(formerMembers);
        events.publishEvent(new ConversationEvent.Changed(conversation.getId(), recipients));
    }

    private Conversation getGroup(UUID groupId, UUID userId) {
        Conversation conversation = getMemberConversation(groupId, userId);
        if (!conversation.isGroup()) {
            throw ApiException.badRequest("This conversation is not a group");
        }
        return conversation;
    }

    private Conversation getManagedGroup(UUID groupId, UUID userId) {
        Conversation group = getGroup(groupId, userId);
        if (!group.isAdmin(userId)) {
            throw ApiException.forbidden("Only the group admin can do this");
        }
        return group;
    }

    private ConversationResponse describe(Conversation conversation, UUID viewerId) {
        return describe(List.of(conversation), viewerId).getFirst();
    }

    private List<ConversationResponse> describe(List<Conversation> found, UUID viewerId) {
        Map<UUID, Map<UUID, Receipt>> receiptsByConversation = receipts
                .findByConversationIdIn(found.stream().map(Conversation::getId).toList()).stream()
                .collect(Collectors.groupingBy(Receipt::getConversationId,
                        Collectors.toMap(Receipt::getUserId, Function.identity())));
        Map<UUID, Long> unread = receipts.countUnread(viewerId).stream()
                .collect(Collectors.toMap(
                        ReceiptRepository.UnreadCount::getConversationId,
                        ReceiptRepository.UnreadCount::getUnread));
        return found.stream()
                .map(conversation -> ConversationResponse.from(
                        conversation,
                        receiptsByConversation.getOrDefault(conversation.getId(), Map.of()),
                        unread.getOrDefault(conversation.getId(), 0L)))
                .toList();
    }

    private static String validGroupName(String name) {
        if (Text.isEmpty(name) || name.length() > MAX_GROUP_NAME_LENGTH) {
            throw ApiException.badRequest("Please make sure the group name is between 1 and 50 characters long");
        }
        return name;
    }

    private static void requireRoomFor(int members) {
        if (members > MAX_GROUP_MEMBERS) {
            throw ApiException.badRequest("A group can have at most 100 members");
        }
    }

    private Conversation createDirectConversation(UUID senderId, UUID receiverId) {
        User sender = userService.getUser(senderId);
        User receiver = userService.getUser(receiverId);
        return conversations.saveAndFlush(new Conversation(
                "conversation name", receiver.getPicture(), false, List.of(sender, receiver)));
    }
}
