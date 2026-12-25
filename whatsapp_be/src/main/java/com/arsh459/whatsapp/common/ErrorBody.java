package com.arsh459.whatsapp.common;

public record ErrorBody(Detail error) {

    public record Detail(int status, String message) {
    }

    public static ErrorBody of(int status, String message) {
        return new ErrorBody(new Detail(status, message));
    }
}
