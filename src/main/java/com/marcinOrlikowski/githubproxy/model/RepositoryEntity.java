package com.marcinOrlikowski.githubproxy.model;

import com.marcinOrlikowski.githubproxy.dto.GithubResponse;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "repositories")
public class RepositoryEntity {
    @Id
    @GeneratedValue
    private Long id;
    private String owner;
    private String repositoryName;
    @Column(unique = true)
    private String fullName;
    private String description;
    private String cloneUrl;
    private Long stars;
    private LocalDateTime createdAt;

    public void updateRepository(GithubResponse response) {
        setOwnerAndRepositoryName(response);
        this.fullName = response.fullName();
        this.description = response.description();
        this.cloneUrl = response.cloneUrl();
        this.stars = response.stars();
        this.createdAt = response.createdAt();
    }

    public void setOwnerAndRepositoryName(GithubResponse response) {
        this.owner = getOwnerNameFromFullName(response.fullName());
        this.repositoryName = getRepositoryNameFromFullName(response.fullName());
    }

    private String getOwnerNameFromFullName(String fullName) {
        return fullName.split("/")[0];
    }

    private String getRepositoryNameFromFullName(String fullName) {
        return fullName.split("/")[1];
    }
}
