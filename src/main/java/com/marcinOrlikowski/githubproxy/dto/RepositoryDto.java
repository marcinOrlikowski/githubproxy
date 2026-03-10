package com.marcinOrlikowski.githubproxy.dto;

import java.time.LocalDateTime;

public record RepositoryDto(
        String fullName,
        String description,
        String cloneUrl,
        Long stars,
        LocalDateTime createdAt
) {
}
