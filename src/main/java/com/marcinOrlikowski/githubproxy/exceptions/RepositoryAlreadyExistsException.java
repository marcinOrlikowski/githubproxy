package com.marcinOrlikowski.githubproxy.exceptions;

import org.springframework.http.HttpStatus;

public class RepositoryAlreadyExistsException extends GithubException {
    public RepositoryAlreadyExistsException() {
        super("This repository already exists in local database", HttpStatus.CONFLICT);
    }
}
