package com.arsh459.whatsapp.auth;

import com.arsh459.whatsapp.common.Text;

public record LoginRequest(String email, String password) {

    public LoginRequest {
        email = Text.trim(email);
        password = Text.trim(password);
    }
}
