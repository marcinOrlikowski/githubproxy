package com.marcinOrlikowski.githubproxy.mapper;

import com.marcinOrlikowski.githubproxy.dto.GithubResponse;
import com.marcinOrlikowski.githubproxy.dto.RepositoryDto;
import com.marcinOrlikowski.githubproxy.model.RepositoryEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GithubRepositoryMapper {
    RepositoryDto toDto(GithubResponse response);

    RepositoryDto toDto(RepositoryEntity entity);

    RepositoryEntity toEntity(GithubResponse response);
}
