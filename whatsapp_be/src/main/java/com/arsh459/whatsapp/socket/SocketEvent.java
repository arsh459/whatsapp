package com.arsh459.whatsapp.socket;

public record SocketEvent(String room, String name, Object data, String excludedSession) {
}
