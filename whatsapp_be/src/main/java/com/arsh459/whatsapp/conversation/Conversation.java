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
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
    @OrderBy("name, id")
    private Set<User> users = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "latest_message_id")
    private Message latestMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    protected Conversation() {
    }

    public Conversation(String name, String picture, boolean group, Collection<User> users) {
        this.name = name;
        this.picture = picture;
        this.group = group;
        this.users.addAll(users);
    }

    public boolean hasMember(UUID userId) {
        return users.stream().anyMatch(user -> user.getId().equals(userId));
    }

    public List<UUID> memberIds() {
        return users.stream().map(User::getId).toList();
    }

    public boolean isAdmin(UUID userId) {
        return admin != null && admin.getId().equals(userId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public boolean isGroup() {
        return group;
    }

    public Set<User> getUsers() {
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

    public void setAdmin(User admin) {
        this.admin = admin;
    }
}
