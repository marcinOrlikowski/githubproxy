package com.marcinOrlikowski.githubproxy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public record GithubResponse(
        @JsonProperty("full_name")
        String fullName,
        String description,
        @JsonProperty("clone_url")
        String cloneUrl,
        @JsonProperty("stargazers_count")
        Long stars,
        @JsonProperty("created_at")
        LocalDateTime createdAt
) {
}
