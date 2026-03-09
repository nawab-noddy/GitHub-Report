package com.eagle.githubreport.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${github.api-url:https://api.github.com}")
    private String githubApiUrl;

    @Value("${github.token}")
    private String githubToken;

    @Bean
    public WebClient githubWebClient(WebClient.Builder builder) {
        return builder.baseUrl(githubApiUrl)
                .defaultHeader("Authorization", "Bearer " + githubToken)
                .defaultHeader("Accept", "application/vnd.github.v3+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }
}