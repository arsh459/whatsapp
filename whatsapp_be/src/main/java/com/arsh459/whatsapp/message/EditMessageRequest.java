package com.arsh459.whatsapp.message;

import com.arsh459.whatsapp.common.Text;

public record EditMessageRequest(String message) {

    public EditMessageRequest {
        message = Text.trim(message);
    }
}
