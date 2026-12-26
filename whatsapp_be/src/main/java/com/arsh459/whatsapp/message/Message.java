package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.common.BaseEntity;
import com.arsh459.whatsapp.conversation.Conversation;
import com.arsh459.whatsapp.user.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "messages")
public class Message extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @Column(name = "message")
    private String text;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<Map<String, Object>> files;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_to_id")
    private Message replyTo;

    private Instant editedAt;

    private Instant deletedAt;

    @ElementCollection
    @CollectionTable(name = "message_reactions", joinColumns = @JoinColumn(name = "message_id"))
    @MapKeyColumn(name = "user_id")
    @Column(name = "emoji", nullable = false)
    private Map<UUID, String> reactions = new HashMap<>();

    protected Message() {
    }

    public Message(
            User sender,
            Conversation conversation,
            String text,
            List<Map<String, Object>> files,
            Message replyTo) {
        this.sender = sender;
        this.conversation = conversation;
        this.text = text;
        this.files = files;
        this.replyTo = replyTo;
    }

    public void edit(String newText) {
        text = newText;
        editedAt = Instant.now();
    }

    public void delete() {
        text = "";
        files = List.of();
        replyTo = null;
        reactions.clear();
        deletedAt = Instant.now();
    }

    public void react(UUID userId, String emoji) {
        if (emoji.isEmpty()) {
            reactions.remove(userId);
        } else {
            reactions.put(userId, emoji);
        }
    }

    public User getSender() {
        return sender;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public String getText() {
        return text;
    }

    public List<Map<String, Object>> getFiles() {
        return files;
    }

    public Message getReplyTo() {
        return replyTo;
    }

    public Map<UUID, String> getReactions() {
        return reactions;
    }

    public boolean isEdited() {
        return editedAt != null;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
