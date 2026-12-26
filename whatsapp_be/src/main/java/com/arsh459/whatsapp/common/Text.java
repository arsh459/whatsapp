package com.arsh459.whatsapp.common;

public final class Text {

    private Text() {
    }

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public static String containsPattern(String keyword) {
        return "%" + keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    public static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }
}
