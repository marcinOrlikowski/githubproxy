package com.marcinOrlikowski.githubproxy.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GithubException extends RuntimeException {
    private final HttpStatus status;

    public GithubException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
