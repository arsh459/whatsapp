package com.arsh459.whatsapp.user;

import com.arsh459.whatsapp.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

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

    public String getPassword() {
        return password;
    }
}
