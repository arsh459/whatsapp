package com.arsh459.whatsapp.user;

import com.arsh459.whatsapp.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String picture;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String password;

    private Instant lastSeenAt;

    protected User() {
    }

    public User(String name, String email, String picture, String status, String password) {
        this.name = name;
        this.email = email;
        this.picture = picture;
        this.status = status;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getStatus() {
        return status;
    }

    public Instant getLastSeenAt() {
        return lastSeenAt;
    }

    public void setLastSeenAt(Instant lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }

    public String getPassword() {
        return password;
    }
}
