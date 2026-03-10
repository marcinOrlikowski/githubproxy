package com.marcinOrlikowski.githubproxy.client;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.marcinOrlikowski.githubproxy.dto.GithubResponse;
import com.marcinOrlikowski.githubproxy.exceptions.GithubException;
import feign.FeignException;
import feign.RetryableException;
import org.apache.http.HttpHeaders;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@AutoConfigureWireMock(port = 8888)
public class GithubClientTest {
    @Autowired
    private GithubClient githubClient;
    @Autowired
    private WireMockServer wireMockServer;
    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    void tearDown() {
        WireMock.reset();
    }

    @Test
    void getRepository_ShouldReturnGithubResponse_WhenDataCorrect() throws JsonProcessingException {
        // given
        GithubResponse response = new GithubResponse("name", "desc", "url",
                1L, LocalDateTime.of(2050, 1, 1, 10, 0));

        wireMockServer.stubFor(WireMock.get("/repos/owner/repo").willReturn(
                aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(objectMapper.writeValueAsString(response))
                        .withStatus(200)
        ));
        // when
        GithubResponse result = githubClient.getRepository("owner", "repo");
        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals("name", result.fullName()),
                () -> Assertions.assertEquals("desc", result.description()),
                () -> Assertions.assertEquals("url", result.cloneUrl()),
                () -> Assertions.assertEquals(1L, result.stars()),
                () -> Assertions.assertEquals(LocalDateTime.of(2050, 1, 1, 10, 0), result.createdAt())
        );
        verify(getRequestedFor(urlEqualTo("/repos/owner/repo")));

    }

    @Test
    void getRepository_shouldThrowFeignException_WhenGithubReturn404() {
        stubFor(WireMock.get("/repos/owner/repo")
                .willReturn(aResponse()
                        .withStatus(404)));

        FeignException feignException = assertThrows(FeignException.class,
                () -> githubClient.getRepository("owner", "repo")
        );

        Assertions.assertAll(
                () -> assertEquals(404, feignException.status())
        );
        verify(getRequestedFor(urlEqualTo("/repos/owner/repo")));
    }

    @Test
    void getRepository_shouldThrowGithubException_WhenGithubReturn500() {
        stubFor(WireMock.get("/repos/owner/repo")
                .willReturn(aResponse()
                        .withStatus(500)));

        GithubException githubException = assertThrows(GithubException.class,
                () -> githubClient.getRepository("owner", "repo"));

        Assertions.assertAll(
                () -> Assertions.assertEquals(500, githubException.getStatus().value()),
                () -> Assertions.assertEquals("Internal Server Error", githubException.getStatus().getReasonPhrase())
        );
        verify(getRequestedFor(urlEqualTo("/repos/owner/repo")));

    }

    @Test
    void getRepository_ShouldRetryRequest_WhenGithubReturns503() {
        stubFor(WireMock.get("/repos/owner/repo")
                .willReturn(aResponse()
                        .withStatus(503)
                        .withBody("Service Unavailable")));

        assertThrows(RetryableException.class, () -> {
            githubClient.getRepository("owner", "repo");
        });
        verify(3, getRequestedFor(urlEqualTo("/repos/owner/repo")));
    }
}
