package com.marcinOrlikowski.githubproxy.service;

import com.marcinOrlikowski.githubproxy.client.GithubClient;
import com.marcinOrlikowski.githubproxy.dto.GithubResponse;
import com.marcinOrlikowski.githubproxy.dto.RepositoryDto;
import com.marcinOrlikowski.githubproxy.exceptions.RepositoryAlreadyExistsException;
import com.marcinOrlikowski.githubproxy.exceptions.RepositoryNotFoundException;
import com.marcinOrlikowski.githubproxy.mapper.GithubRepositoryMapper;
import com.marcinOrlikowski.githubproxy.model.RepositoryEntity;
import com.marcinOrlikowski.githubproxy.repository.RepositoryEntityRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class GithubServiceTest {
    private GithubService githubService;
    private RepositoryEntityRepository entityRepository;
    private GithubRepositoryMapper mapper;
    private GithubClient githubClient;

    @BeforeEach
    void setup() {
        this.mapper = Mappers.getMapper(GithubRepositoryMapper.class);
        this.githubClient = Mockito.mock(GithubClient.class);
        this.entityRepository = Mockito.mock(RepositoryEntityRepository.class);
        this.githubService = new GithubService(entityRepository, githubClient, mapper);
    }

    @Test
    void getRepository_ShouldReturnDto_WhenDataCorrect() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        GithubResponse response = new GithubResponse("fullName", "desc", "url", 0L, time);
        when(githubClient.getRepository(any(), any()))
                .thenReturn(response);

        RepositoryDto result = githubService.getRepository(owner, repositoryName);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals("fullName", result.fullName()),
                () -> assertEquals("desc", result.description()),
                () -> assertEquals("url", result.cloneUrl()),
                () -> assertEquals(0L, result.stars()),
                () -> assertEquals(LocalDateTime.of(2050, 1, 1, 10, 0), result.createdAt())
        );
        verify(githubClient).getRepository(owner, repositoryName);
    }

    @Test
    void getRepositoryAndSave_ShouldSaveAndReturnDto_WhenDataCorrect() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        GithubResponse response = new GithubResponse("owner/repositoryName", "desc",
                "url", 0L, LocalDateTime.now());
        RepositoryEntity entity = mapper.toEntity(response);
        when(githubClient.getRepository(any(), any()))
                .thenReturn(response);
        when(entityRepository.save(any()))
                .thenReturn(entity);

        RepositoryDto result = githubService.getRepositoryAndSave(owner, repositoryName);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals("owner/repositoryName", result.fullName())
        );
        verify(githubClient).getRepository(owner, repositoryName);
        verify(entityRepository).save(any(RepositoryEntity.class));
    }

    @Test
    void getRepositoryAndSave_ShouldThrowException_WhenRepositoryAlreadyExistsFound() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        RepositoryEntity repository = new RepositoryEntity();
        when(entityRepository.findByOwnerAndRepositoryName(any(), any()))
                .thenReturn(Optional.of(repository));

        RepositoryAlreadyExistsException exception = Assertions.assertThrows(RepositoryAlreadyExistsException.class,
                () -> githubService.getRepositoryAndSave(owner, repositoryName));

        assertAll(
                () -> assertEquals("This repository already exists in local database", exception.getMessage()),
                () -> assertEquals(HttpStatus.CONFLICT, exception.getStatus())
        );
        verify(entityRepository).findByOwnerAndRepositoryName(owner, repositoryName);
        verifyNoMoreInteractions(entityRepository);
    }

    @Test
    void getLocalRepository_ShouldReturnDto_WhenRepositoryExists() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        RepositoryEntity repository = new RepositoryEntity(1L, "owner", "name", "fullName", "desc", "url", 50L, time);
        when(entityRepository.findByOwnerAndRepositoryName(any(), any()))
                .thenReturn(Optional.of(repository));

        RepositoryDto result = githubService.getLocalRepository(owner, repositoryName);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals("fullName", result.fullName()),
                () -> assertEquals("desc", result.description()),
                () -> assertEquals("url", result.cloneUrl()),
                () -> assertEquals(50L, result.stars()),
                () -> assertEquals(LocalDateTime.of(2050, 1, 1, 10, 0), result.createdAt())
        );
        verify(entityRepository).findByOwnerAndRepositoryName(owner, repositoryName);
        verifyNoMoreInteractions(entityRepository);
    }

    @Test
    void getLocalRepository_ShouldThrowException_WhenRepositoryNotFound() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        when(entityRepository.findByOwnerAndRepositoryName(any(), any()))
                .thenReturn(Optional.empty());

        RepositoryNotFoundException exception = assertThrows(RepositoryNotFoundException.class,
                () -> githubService.getLocalRepository(owner, repositoryName));

        assertAll(
                () -> assertEquals("Repository not found", exception.getMessage()),
                () -> assertEquals(HttpStatus.NOT_FOUND, exception.getStatus())
        );
        verify(entityRepository).findByOwnerAndRepositoryName(owner, repositoryName);
        verifyNoMoreInteractions(entityRepository);
    }

    @Test
    void deleteLocalRepository_ShouldDeleteEntity_WhenRepositoryExists() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        RepositoryEntity repository = new RepositoryEntity(1L, "owner", "name",
                "fullName", "desc", "url", 50L, time);
        when(entityRepository.findByOwnerAndRepositoryName(any(), any()))
                .thenReturn(Optional.of(repository));

        githubService.deleteLocalRepository(owner, repositoryName);

        verify(entityRepository).findByOwnerAndRepositoryName(owner, repositoryName);
        verify(entityRepository).delete(any(RepositoryEntity.class));
        verifyNoMoreInteractions(entityRepository);
    }

    @Test
    void deleteLocalRepository_ShouldThrowException_WhenRepositoryNotFound() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        when(entityRepository.findByOwnerAndRepositoryName(any(), any()))
                .thenReturn(Optional.empty());

        RepositoryNotFoundException exception = assertThrows(RepositoryNotFoundException.class,
                () -> githubService.deleteLocalRepository(owner, repositoryName));

        assertAll(
                () -> assertEquals("Repository not found", exception.getMessage()),
                () -> assertEquals(HttpStatus.NOT_FOUND, exception.getStatus())
        );
    }

    @Test
    void updateLocalRepository_ShouldUpdateAndReturnDto_WhenRepositoryExists() {
        String owner = "owner";
        String repositoryName = "repositoryName";
        LocalDateTime oldTime = LocalDateTime.of(2050, 1, 1, 10, 0);
        LocalDateTime newTime = LocalDateTime.of(2150, 1, 1, 10, 0);
        RepositoryEntity oldRepository = new RepositoryEntity(1L, "oldOwner", "oldName",
                "oldFullName", "oldDesc", "oldUrl", 50L, oldTime);
        RepositoryEntity newRepository = new RepositoryEntity(1L, "newOwner", "newName",
                "newOwner/newRepositoryName", "newDesc", "newUrl", 999L, newTime);
        GithubResponse response = new GithubResponse("newOwner/newRepositoryName", "newDesc",
                "newUrl", 999L, newTime);

        when(entityRepository.findByOwnerAndRepositoryName(any(), any()))
                .thenReturn(Optional.of(oldRepository));
        when(githubClient.getRepository(any(), any()))
                .thenReturn(response);
        when(entityRepository.save(any()))
                .thenReturn(newRepository);

        RepositoryDto result = githubService.updateLocalRepository(owner, repositoryName);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals("newOwner/newRepositoryName", result.fullName()),
                () -> assertEquals("newDesc", result.description()),
                () -> assertEquals("newUrl", result.cloneUrl()),
                () -> assertEquals(999L, result.stars()),
                () -> assertEquals(LocalDateTime.of(2150, 1, 1, 10, 0), result.createdAt())
        );
        verify(entityRepository).findByOwnerAndRepositoryName(owner, repositoryName);
        verify(entityRepository).save(any(RepositoryEntity.class));
        verify(githubClient).getRepository(owner, repositoryName);
        verifyNoMoreInteractions(entityRepository);
        verifyNoMoreInteractions(githubClient);
    }
}
