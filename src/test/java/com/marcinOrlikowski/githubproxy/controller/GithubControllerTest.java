package com.marcinOrlikowski.githubproxy.controller;

import com.marcinOrlikowski.githubproxy.dto.RepositoryDto;
import com.marcinOrlikowski.githubproxy.exceptions.RepositoryAlreadyExistsException;
import com.marcinOrlikowski.githubproxy.exceptions.RepositoryNotFoundException;
import com.marcinOrlikowski.githubproxy.service.GithubService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;


import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class GithubControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private GithubService githubService;

    @Test
    void getRepository_ShouldReturn200AndRepositoryDto_WhenRepositoryFetched() throws Exception {
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        RepositoryDto repositoryDto = new RepositoryDto("name", "desc", "url",
                0L, time);
        when(githubService.getRepository("marcinOrlikowski", "medicalclinic"))
                .thenReturn(repositoryDto);
        mockMvc.perform(MockMvcRequestBuilders.get("/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value(repositoryDto.fullName()))
                .andExpect(jsonPath("$.description").value(repositoryDto.description()))
                .andExpect(jsonPath("$.cloneUrl").value(repositoryDto.cloneUrl()))
                .andExpect(jsonPath("$.stars").value(repositoryDto.stars()))
                .andExpect(jsonPath("$.createdAt").value("2050-01-01T10:00:00"));
        verify(githubService).getRepository("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void getLocalRepository_ShouldReturn200AndRepositoryDto_WhenRepositoryExistsInDbv() throws Exception {
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        RepositoryDto repositoryDto = new RepositoryDto("name", "desc", "url",
                0L, time);
        when(githubService.getLocalRepository("marcinOrlikowski", "medicalclinic"))
                .thenReturn(repositoryDto);
        mockMvc.perform(MockMvcRequestBuilders.get("/local/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value(repositoryDto.fullName()))
                .andExpect(jsonPath("$.description").value(repositoryDto.description()))
                .andExpect(jsonPath("$.cloneUrl").value(repositoryDto.cloneUrl()))
                .andExpect(jsonPath("$.stars").value(repositoryDto.stars()))
                .andExpect(jsonPath("$.createdAt").value("2050-01-01T10:00:00"));
        verify(githubService).getLocalRepository("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void getLocalRepository_ShouldReturn404_WhenRepositoryNotFound() throws Exception {
        when(githubService.getLocalRepository("marcinOrlikowski", "medicalclinic"))
                .thenThrow(new RepositoryNotFoundException());
        mockMvc.perform(MockMvcRequestBuilders.get("/local/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found"));
        verify(githubService).getLocalRepository("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void getRepositoryAndSave_ShouldReturn201AndRepositoryDto_WhenSuccessfullySaved() throws Exception {
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        RepositoryDto repositoryDto = new RepositoryDto("name", "desc", "url",
                0L, time);
        when(githubService.getRepositoryAndSave("marcinOrlikowski", "medicalclinic"))
                .thenReturn(repositoryDto);
        mockMvc.perform(MockMvcRequestBuilders.post("/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value(repositoryDto.fullName()))
                .andExpect(jsonPath("$.description").value(repositoryDto.description()))
                .andExpect(jsonPath("$.cloneUrl").value(repositoryDto.cloneUrl()))
                .andExpect(jsonPath("$.stars").value(repositoryDto.stars()))
                .andExpect(jsonPath("$.createdAt").value("2050-01-01T10:00:00"));
        verify(githubService).getRepositoryAndSave("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void getRepositoryAndSave_ShouldReturn409_WhenRepositoryAlreadyExists() throws Exception {
        when(githubService.getRepositoryAndSave("marcinOrlikowski", "medicalclinic"))
                .thenThrow(new RepositoryAlreadyExistsException());
        mockMvc.perform(MockMvcRequestBuilders.post("/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("This repository already exists in local database"));
        verify(githubService).getRepositoryAndSave("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void deleteLocalRepository_ShouldReturn204_WhenRepositoryDeleted() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isNoContent());
        verify(githubService).deleteLocalRepository("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void deleteLocalRepository_ShouldReturn404_WhenRepositoryNotFoundFor() throws Exception {
        doThrow(new RepositoryNotFoundException())
                .when(githubService).deleteLocalRepository("marcinOrlikowski", "medicalclinic");

        mockMvc.perform(MockMvcRequestBuilders.delete("/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Repository not found"));
        verify(githubService).deleteLocalRepository("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }

    @Test
    void updateLocalRepository_ShouldReturn200AndRepositoryDto_WhenRepositoryUpdated() throws Exception {
        LocalDateTime time = LocalDateTime.of(2050, 1, 1, 10, 0);
        RepositoryDto updatedDto = new RepositoryDto("name", "desc", "url",
                0L, time);
        when(githubService.updateLocalRepository("marcinOrlikowski", "medicalclinic"))
                .thenReturn(updatedDto);
        mockMvc.perform(MockMvcRequestBuilders.put("/repositories/marcinOrlikowski/medicalclinic"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value(updatedDto.fullName()))
                .andExpect(jsonPath("$.description").value(updatedDto.description()))
                .andExpect(jsonPath("$.cloneUrl").value(updatedDto.cloneUrl()))
                .andExpect(jsonPath("$.stars").value(updatedDto.stars()))
                .andExpect(jsonPath("$.createdAt").value("2050-01-01T10:00:00"));
        verify(githubService).updateLocalRepository("marcinOrlikowski", "medicalclinic");
        verifyNoMoreInteractions(githubService);
    }
}
