package com.arsh459.whatsapp.message;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

public record MessageMatch(@JsonProperty("_id") UUID id, Instant createdAt) {
}
