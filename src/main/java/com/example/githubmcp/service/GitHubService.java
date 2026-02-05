package com.example.githubmcp.service;

import com.example.githubmcp.model.Repository;
import com.example.githubmcp.model.Commit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;

/**
 * Service for interacting with the GitHub API
 * 
 * Uses WebClient (reactive programming) to make HTTP calls
 * to GitHub REST API v3
 * 
 * API Documentation: https://docs.github.com/en/rest
 */
@Service
public class GitHubService {

    private static final Logger log = LoggerFactory.getLogger(GitHubService.class);

    // Timeout configuration
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);
    private static final int MAX_PER_PAGE = 100; // GitHub's maximum

    private final WebClient webClient;

    public GitHubService(WebClient webClient) {
        this.webClient = webClient;
    }

    /**
     * Fetch all public repositories for a GitHub user
     * 
     * @param username GitHub username
     * @return List of repositories
     * @throws RuntimeException if user not found or GitHub API fails
     */
    public List<Repository> getUserRepositories(String username) {
        log.info("Fetching repositories for user: {}", username);

        try {
            List<Repository> repos = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/users/{username}/repos")
                            .queryParam("per_page", MAX_PER_PAGE)
                            .queryParam("sort", "updated")
                            .queryParam("direction", "desc")
                            .build(username))
                    .retrieve()
                    .bodyToFlux(Repository.class)
                    .collectList()
                    .timeout(REQUEST_TIMEOUT)
                    .block();

            if (repos == null) {
                log.warn("No repositories found for user: {}", username);
                return List.of();
            }

            log.info("Successfully fetched {} repositories for user: {}", repos.size(), username);
            return repos;

        } catch (WebClientResponseException.NotFound e) {
            log.error("User not found: {}", username);
            throw new RuntimeException("GitHub user '" + username + "' not found", e);

        } catch (WebClientResponseException.Forbidden e) {
            log.error("GitHub API rate limit exceeded or access forbidden");
            throw new RuntimeException("GitHub API rate limit exceeded. Please configure a GitHub token.", e);

        } catch (WebClientResponseException e) {
            log.error("GitHub API error (status {}): {}", e.getStatusCode(), e.getMessage());
            throw new RuntimeException("GitHub API error: " + e.getStatusText(), e);

        } catch (Exception e) {
            log.error("Unexpected error fetching repositories: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch repositories: " + e.getMessage(), e);
        }
    }

    /**
     * Fetch recent commits from a GitHub repository
     * 
     * @param owner Repository owner username
     * @param repo  Repository name
     * @param limit Maximum number of commits to retrieve (1-100)
     * @return List of commits
     * @throws RuntimeException if repository not found or GitHub API fails
     */
    public List<Commit> getRepositoryCommits(String owner, String repo, int limit) {
        log.info("Fetching {} commits for repository: {}/{}", limit, owner, repo);

        // Validate limit
        int perPage = Math.min(Math.max(limit, 1), MAX_PER_PAGE);

        try {
            List<Commit> commits = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repo}/commits")
                            .queryParam("per_page", perPage)
                            .build(owner, repo))
                    .retrieve()
                    .bodyToFlux(Commit.class)
                    .collectList()
                    .timeout(REQUEST_TIMEOUT)
                    .block();

            if (commits == null) {
                log.warn("No commits found for repository: {}/{}", owner, repo);
                return List.of();
            }

            log.info("Successfully fetched {} commits for repository: {}/{}", commits.size(), owner, repo);
            return commits;

        } catch (WebClientResponseException.NotFound e) {
            log.error("Repository not found: {}/{}", owner, repo);
            throw new RuntimeException("GitHub repository '" + owner + "/" + repo + "' not found", e);

        } catch (WebClientResponseException.Forbidden e) {
            log.error("GitHub API rate limit exceeded or access forbidden for: {}/{}", owner, repo);
            throw new RuntimeException("GitHub API rate limit exceeded. Please configure a GitHub token.", e);

        } catch (WebClientResponseException e) {
            log.error("GitHub API error (status {}): {}", e.getStatusCode(), e.getMessage());
            throw new RuntimeException("GitHub API error: " + e.getStatusText(), e);

        } catch (Exception e) {
            log.error("Unexpected error fetching commits: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch commits: " + e.getMessage(), e);
        }
    }

    /**
     * Fetch detailed information about a specific GitHub repository
     * 
     * @param owner Repository owner username
     * @param repo  Repository name
     * @return Repository information
     * @throws RuntimeException if repository not found or GitHub API fails
     */
    public Repository getRepository(String owner, String repo) {
        log.info("Fetching repository info: {}/{}", owner, repo);

        try {
            Repository repository = webClient.get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .bodyToMono(Repository.class)
                    .timeout(REQUEST_TIMEOUT)
                    .block();

            if (repository == null) {
                log.error("Repository not found: {}/{}", owner, repo);
                throw new RuntimeException("Repository '" + owner + "/" + repo + "' not found");
            }

            log.info("Successfully fetched repository info: {}/{}", owner, repo);
            return repository;

        } catch (WebClientResponseException.NotFound e) {
            log.error("Repository not found: {}/{}", owner, repo);
            throw new RuntimeException("GitHub repository '" + owner + "/" + repo + "' not found", e);

        } catch (WebClientResponseException.Forbidden e) {
            log.error("GitHub API rate limit exceeded or access forbidden for: {}/{}", owner, repo);
            throw new RuntimeException("GitHub API rate limit exceeded. Please configure a GitHub token.", e);

        } catch (WebClientResponseException e) {
            log.error("GitHub API error (status {}): {}", e.getStatusCode(), e.getMessage());
            throw new RuntimeException("GitHub API error: " + e.getStatusText(), e);

        } catch (Exception e) {
            log.error("Unexpected error fetching repository info: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch repository info: " + e.getMessage(), e);
        }
    }

    /**
     * Check GitHub API rate limit status
     * Useful for monitoring and debugging
     */
    public void logRateLimit() {
        try {
            webClient.get()
                    .uri("/rate_limit")
                    .retrieve()
                    .toBodilessEntity()
                    .timeout(Duration.ofSeconds(10))
                    .doOnNext(response -> {
                        String remaining = response.getHeaders().getFirst("X-RateLimit-Remaining");
                        String limit = response.getHeaders().getFirst("X-RateLimit-Limit");
                        String reset = response.getHeaders().getFirst("X-RateLimit-Reset");
                        log.info("GitHub API Rate Limit - Remaining: {}/{}, Reset: {}",
                                remaining, limit, reset);
                    })
                    .subscribe();
        } catch (Exception e) {
            log.warn("Could not fetch rate limit info: {}", e.getMessage());
        }
    }
}