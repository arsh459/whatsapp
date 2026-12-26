package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.common.Text;

public record ReactionRequest(String emoji) {

    public ReactionRequest {
        emoji = Text.trim(emoji);
    }
}
