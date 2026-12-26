package com.arsh459.whatsapp.conversation;

import com.arsh459.whatsapp.common.Text;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record GroupRequest(String name, List<UUID> users) {

    public GroupRequest {
        name = Text.trim(name);
        users = users == null ? List.of() : users.stream().filter(Objects::nonNull).distinct().toList();
    }
}
