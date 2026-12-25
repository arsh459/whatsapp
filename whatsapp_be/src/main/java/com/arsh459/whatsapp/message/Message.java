package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.common.BaseEntity;
import com.arsh459.whatsapp.conversation.Conversation;
import com.arsh459.whatsapp.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Map;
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

    protected Message() {
    }

    public Message(User sender, Conversation conversation, String text, List<Map<String, Object>> files) {
        this.sender = sender;
        this.conversation = conversation;
        this.text = text;
        this.files = files;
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
}
