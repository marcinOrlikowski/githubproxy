package com.marcinOrlikowski.githubproxy.dto;

import java.time.LocalDateTime;

public record ErrorDto(
        int status,
        String error,
        String message,
        LocalDateTime timestamp
) {
}
