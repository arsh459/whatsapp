package com.arsh459.whatsapp.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

public record UserSummary(
        @JsonProperty("_id") UUID id,
        String name,
        String email,
        String picture,
        String status) {

    public static UserSummary from(User user) {
        return new UserSummary(user.getId(), user.getName(), user.getEmail(), user.getPicture(), user.getStatus());
    }
}
