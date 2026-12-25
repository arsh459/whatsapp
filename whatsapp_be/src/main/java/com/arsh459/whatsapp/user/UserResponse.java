package com.arsh459.whatsapp.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        @JsonProperty("_id") UUID id,
        String name,
        String email,
        String picture,
        String status,
        Instant createdAt,
        Instant updatedAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPicture(),
                user.getStatus(), user.getCreatedAt(), user.getUpdatedAt());
    }
}
