package com.marcinOrlikowski.githubproxy.exceptions;

import org.springframework.http.HttpStatus;

public class RepositoryNotFoundException extends GithubException {
    public RepositoryNotFoundException() {
        super("Repository not found", HttpStatus.NOT_FOUND);
    }
}
