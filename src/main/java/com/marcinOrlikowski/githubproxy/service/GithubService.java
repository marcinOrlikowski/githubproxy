package com.marcinOrlikowski.githubproxy.service;

import com.marcinOrlikowski.githubproxy.client.GithubClient;
import com.marcinOrlikowski.githubproxy.dto.GithubResponse;
import com.marcinOrlikowski.githubproxy.dto.RepositoryDto;
import com.marcinOrlikowski.githubproxy.exceptions.RepositoryAlreadyExistsException;
import com.marcinOrlikowski.githubproxy.exceptions.RepositoryNotFoundException;
import com.marcinOrlikowski.githubproxy.mapper.GithubRepositoryMapper;
import com.marcinOrlikowski.githubproxy.model.RepositoryEntity;
import com.marcinOrlikowski.githubproxy.repository.RepositoryEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GithubService {
    private final RepositoryEntityRepository entityRepository;
    private final GithubClient githubClient;
    private final GithubRepositoryMapper mapper;

    public RepositoryDto getRepository(String owner, String repositoryName) {
        GithubResponse response = githubClient.getRepository(owner, repositoryName);
        return mapper.toDto(response);
    }

    public RepositoryDto getRepositoryAndSave(String owner, String repositoryName) {
        validateIfLocalRepositoryAlreadyExists(owner, repositoryName);
        GithubResponse response = githubClient.getRepository(owner, repositoryName);
        RepositoryEntity repository = mapper.toEntity(response);
        repository.setOwnerAndRepositoryName(response);
        RepositoryEntity saved = entityRepository.save(repository);
        return mapper.toDto(saved);
    }

    public RepositoryDto getLocalRepository(String owner, String repositoryName) {
        RepositoryEntity repository = entityRepository.findByOwnerAndRepositoryName(owner, repositoryName)
                .orElseThrow(RepositoryNotFoundException::new);
        return mapper.toDto(repository);
    }

    public void deleteLocalRepository(String owner, String repositoryName) {
        RepositoryEntity repository = entityRepository.findByOwnerAndRepositoryName(owner, repositoryName)
                .orElseThrow(RepositoryNotFoundException::new);
        entityRepository.delete(repository);
    }

    public RepositoryDto updateLocalRepository(String owner, String repositoryName) {
        RepositoryEntity repository = entityRepository.findByOwnerAndRepositoryName(owner, repositoryName)
                .orElseGet(RepositoryEntity::new);
        GithubResponse response = githubClient.getRepository(owner, repositoryName);
        repository.updateRepository(response);
        RepositoryEntity updated = entityRepository.save(repository);
        return mapper.toDto(updated);
    }

    private void validateIfLocalRepositoryAlreadyExists(String owner, String repositoryName) {
        Optional<RepositoryEntity> repository = entityRepository.findByOwnerAndRepositoryName(owner, repositoryName);
        if (repository.isPresent()) {
            throw new RepositoryAlreadyExistsException();
        }
    }
}
