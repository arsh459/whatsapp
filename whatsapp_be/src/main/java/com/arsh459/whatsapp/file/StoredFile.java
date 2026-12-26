package com.arsh459.whatsapp.file;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StoredFile(
        @JsonProperty("public_id") String id,
        @JsonProperty("secure_url") String url,
        @JsonProperty("original_filename") String name,
        long bytes) {
}
