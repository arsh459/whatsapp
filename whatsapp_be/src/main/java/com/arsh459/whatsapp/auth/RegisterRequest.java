package com.arsh459.whatsapp.auth;

import com.arsh459.whatsapp.common.Text;

public record RegisterRequest(String name, String email, String picture, String status, String password) {

    public RegisterRequest {
        name = Text.trim(name);
        email = Text.trim(email);
        picture = Text.trim(picture);
        status = Text.trim(status);
        password = Text.trim(password);
    }
}
