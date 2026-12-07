package com.test.webServerApp.exception;

import java.time.LocalDateTime;

public record ErrorBody(
        Integer http_code,
        String description,
        LocalDateTime timestamp
) {
}
