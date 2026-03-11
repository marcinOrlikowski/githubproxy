package com.marcinOrlikowski.githubproxy.controller;

import com.marcinOrlikowski.githubproxy.dto.RepositoryDto;
import com.marcinOrlikowski.githubproxy.service.GithubService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class GithubController {
    private final GithubService githubService;

    @GetMapping("/repositories/{owner}/{repository-name}")
    RepositoryDto getRepository(
            @PathVariable("owner") String owner,
            @PathVariable("repository-name") String repositoryName
    ) {
        return githubService.getRepository(owner, repositoryName);
    }

    @GetMapping("/local/repositories/{owner}/{repository-name}")
    RepositoryDto getLocalRepository(
            @PathVariable("owner") String owner,
            @PathVariable("repository-name") String repositoryName
    ) {
        return githubService.getLocalRepository(owner, repositoryName);
    }

    @PostMapping("/repositories/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.CREATED)
    RepositoryDto getRepositoryAndSave(
            @PathVariable("owner") String owner,
            @PathVariable("repository-name") String repositoryName
    ) {
        return githubService.getRepositoryAndSave(owner, repositoryName);
    }

    @DeleteMapping("/repositories/{owner}/{repository-name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteLocalRepository(
            @PathVariable("owner") String owner,
            @PathVariable("repository-name") String repositoryName
    ) {
        githubService.deleteLocalRepository(owner, repositoryName);
    }

    @PutMapping("/repositories/{owner}/{repository-name}")
    RepositoryDto updateLocalRepository(
            @PathVariable("owner") String owner
            , @PathVariable("repository-name") String repositoryName
    ) {
        return githubService.updateLocalRepository(owner, repositoryName);
    }
}
