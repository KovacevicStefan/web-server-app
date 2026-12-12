package com.test.webServerApp.email;

public record Email(
        String to,
        String cc,
        String subject
) {
    public String getEmailText() {
        return "";
    }
}
