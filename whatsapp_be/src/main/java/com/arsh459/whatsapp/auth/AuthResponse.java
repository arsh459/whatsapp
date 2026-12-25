package com.arsh459.whatsapp.auth;

import com.arsh459.whatsapp.user.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record AuthResponse(String message, AuthenticatedUser user) {

    public record AuthenticatedUser(
            @JsonProperty("_id") UUID id,
            String name,
            String email,
            String picture,
            String status,
            String token) {
    }

    public static AuthResponse of(String message, User user, String token) {
        return new AuthResponse(message, new AuthenticatedUser(user.getId(), user.getName(), user.getEmail(),
                user.getPicture(), user.getStatus(), token));
    }
}
