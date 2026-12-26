package com.arsh459.whatsapp.message;

import java.util.List;
import java.util.UUID;

public record MessageUpdated(MessageResponse<UUID> message, List<UUID> recipients) {
}
