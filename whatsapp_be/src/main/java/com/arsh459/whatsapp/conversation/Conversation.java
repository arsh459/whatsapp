package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.common.BaseEntity;
import com.arsh459.whatsapp.message.Message;
import com.arsh459.whatsapp.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "conversations")
public class Conversation extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String picture;

    @Column(name = "is_group", nullable = false)
    private boolean group;

    @ManyToMany
    @JoinTable(
            name = "conversation_users",
            joinColumns = @JoinColumn(name = "conversation_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    @OrderColumn(name = "position")
    private List<User> users = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_message_id")
    private Message latestMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    protected Conversation() {
    }

    public Conversation(String name, String picture, boolean group, List<User> users) {
        this.name = name;
        this.picture = picture;
        this.group = group;
        this.users.addAll(users);
    }

    public boolean hasMember(UUID userId) {
        return users.stream().anyMatch(user -> user.getId().equals(userId));
    }

    public String getName() {
        return name;
    }

    public String getPicture() {
        return picture;
    }

    public boolean isGroup() {
        return group;
    }

    public List<User> getUsers() {
        return users;
    }

    public Message getLatestMessage() {
        return latestMessage;
    }

    public void setLatestMessage(Message latestMessage) {
        this.latestMessage = latestMessage;
    }

    public User getAdmin() {
        return admin;
    }
}
