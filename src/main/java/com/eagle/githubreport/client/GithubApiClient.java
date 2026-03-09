package com.eagle.githubreport.client;

import com.eagle.githubreport.dto.GithubCollaborator;
import com.eagle.githubreport.dto.GithubRepo;
import com.eagle.githubreport.exception.GithubApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.List;

@Component
public class GithubApiClient {

    private final WebClient githubWebClient;

    public GithubApiClient(WebClient githubWebClient) {
        this.githubWebClient = githubWebClient;
    }

    public List<GithubRepo> fetchRepositories(String organization) {
        return githubWebClient.get()
                .uri("/orgs/{org}/repos?per_page=100", organization)
                .retrieve()
                .onStatus(status -> status.isError(),
                        response -> Mono.error(new GithubApiException("Failed to fetch repositories for org: " + organization)))
                .bodyToFlux(GithubRepo.class)
                .collectList()
                .block();
    }

    public List<GithubCollaborator> fetchCollaborators(String organization, String repoName) {
        return githubWebClient.get()
                .uri("/repos/{org}/{repo}/collaborators?per_page=100", organization, repoName)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        // If one repo fails (e.g., empty or restricted), don't crash the whole batch
                        response -> Mono.empty())
                .bodyToFlux(GithubCollaborator.class)
                .collectList()
                .block();
    }
}