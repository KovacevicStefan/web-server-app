package com.test.webServerApp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.notification")
public record NotificationConfig(
        String from,
        String bcc,
        String subject
) {}
