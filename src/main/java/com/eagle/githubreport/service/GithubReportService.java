package com.eagle.githubreport.service;

import com.eagle.githubreport.client.GithubApiClient;
import com.eagle.githubreport.dto.GithubCollaborator;
import com.eagle.githubreport.dto.GithubRepo;
import com.eagle.githubreport.dto.RepoAccess;
import com.eagle.githubreport.dto.UserAccessReport;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;

@Service
public class GithubReportService {

    private final GithubApiClient apiClient;
    private final ExecutorService executorService;

    public GithubReportService(GithubApiClient apiClient) {
        this.apiClient = apiClient;
        // Using a fixed thread pool to manage concurrent I/O operations without overwhelming memory
        this.executorService = Executors.newFixedThreadPool(20);
    }

    public UserAccessReport generateAccessReport(String organization) {
        // 1. Fetch all repositories
        List<GithubRepo> repos = apiClient.fetchRepositories(organization);

        if (repos == null || repos.isEmpty()) {
            return new UserAccessReport(organization, 0, Collections.emptyMap());
        }

        // Thread-safe map to hold results from multiple threads
        Map<String, List<RepoAccess>> userAccessMap = new ConcurrentHashMap<>();

        // 2. Scatter: Dispatch concurrent tasks to fetch collaborators for each repository
        List<CompletableFuture<Void>> futures = repos.stream()
                .map(repo -> CompletableFuture.runAsync(() -> {
                    List<GithubCollaborator> collaborators = apiClient.fetchCollaborators(organization, repo.name());

                    if (collaborators != null) {
                        for (GithubCollaborator collab : collaborators) {
                            String permission = determinePermission(collab.permissions());
                            RepoAccess access = new RepoAccess(repo.name(), permission);

                            // Thread-safe addition to the list
                            userAccessMap.computeIfAbsent(collab.login(), k -> Collections.synchronizedList(new ArrayList<>()))
                                    .add(access);
                        }
                    }
                }, executorService))
                .toList();

        // 3. Gather: Block until all repository queries are complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        return new UserAccessReport(organization, userAccessMap.size(), userAccessMap);
    }

    private String determinePermission(GithubCollaborator.Permissions permissions) {
        if (permissions == null) return "read";
        if (permissions.admin()) return "admin";
        if (permissions.push()) return "write";
        return "read";
    }
}