package com.marcinOrlikowski.githubproxy.client;

import com.marcinOrlikowski.githubproxy.config.FeignConfig;
import com.marcinOrlikowski.githubproxy.dto.GithubResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        value = "github-proxy",
        url = "${spring.cloud.openfeign.client.config.github-proxy.url}",
        configuration = FeignConfig.class
)
public interface GithubClient {
    @GetMapping(value = "/repos/{owner}/{repo}")
    GithubResponse getRepository(@PathVariable("owner") String owner, @PathVariable("repo") String repo);
}
