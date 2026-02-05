package com.example.githubmcp.service;

import com.example.githubmcp.model.McpResponse;
import com.example.githubmcp.model.McpTool;
import com.example.githubmcp.model.Repository;
import com.example.githubmcp.model.Commit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service MCP principal
 * 
 * Responsabilités:
 * - Définir et enregistrer les outils MCP
 * - Router les appels d'outils vers GitHubService
 * - Transformer les données pour les réponses MCP
 */
@Service
public class McpService {

    private static final Logger log = LoggerFactory.getLogger(McpService.class);

    private final GitHubService gitHubService;

    public McpService(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    /**
     * Liste tous les outils MCP disponibles
     * 
     * Répond à la méthode JSON-RPC "tools/list"
     * 
     * @param requestId ID de la requête JSON-RPC
     * @return McpResponse contenant la liste des outils
     */
    public McpResponse listTools(String requestId) {
        log.info("Listing all available MCP tools");

        List<McpTool> tools = List.of(
                createGetUserRepositoriesTool(),
                createGetRepositoryCommitsTool(),
                createGetRepositoryInfoTool());

        log.info("Returning {} tools", tools.size());
        return McpResponse.success(Map.of("tools", tools), requestId);
    }

    /**
     * Handle MCP initialization handshake
     * Responds to the "initialize" method
     */
    public McpResponse initialize(Map<String, Object> params, String requestId) {
        log.info("Initializing MCP connection");

        Map<String, Object> serverInfo = Map.of(
                "protocolVersion", "2024-11-05",
                "capabilities", Map.of(
                        "tools", Map.of("listChanged", false),
                        "resources", Map.of("subscribe", false, "listChanged", false),
                        "prompts", Map.of("listChanged", false)),
                "serverInfo", Map.of(
                        "name", "GitHub MCP Server",
                        "version", "1.0.0"));

        return McpResponse.success(serverInfo, requestId);
    }

    /**
     * Exécute un outil MCP spécifique
     * 
     * Répond à la méthode JSON-RPC "tools/call"
     * 
     * @param params    Paramètres contenant le nom de l'outil et ses arguments
     * @param requestId ID de la requête JSON-RPC
     * @return McpResponse contenant le résultat de l'exécution
     */
    public McpResponse callTool(Map<String, Object> params, String requestId) {
        try {
            // Validation des paramètres
            if (params == null || !params.containsKey("name")) {
                log.warn("Missing 'name' parameter in tools/call");
                return McpResponse.error(-32602, "Invalid params: 'name' is required", requestId);
            }

            String toolName = (String) params.get("name");
            log.info("Calling tool: {}", toolName);

            // Les arguments peuvent être null pour certains outils
            @SuppressWarnings("unchecked")
            Map<String, Object> arguments = (Map<String, Object>) params.getOrDefault("arguments", Map.of());

            log.debug("Tool arguments: {}", arguments);

            // Router vers le bon outil
            Object result = switch (toolName) {
                case "get_user_repositories" -> executeGetUserRepositories(arguments);
                case "get_repository_commits" -> executeGetRepositoryCommits(arguments);
                case "get_repository_info" -> executeGetRepositoryInfo(arguments);
                default -> {
                    log.warn("Unknown tool requested: {}", toolName);
                    throw new IllegalArgumentException("Unknown tool: " + toolName);
                }
            };

            log.info("Tool '{}' executed successfully", toolName);
            return McpResponse.success(result, requestId);

        } catch (IllegalArgumentException e) {
            log.error("Invalid tool or arguments: {}", e.getMessage());
            return McpResponse.error(-32602, "Invalid params: " + e.getMessage(), requestId);

        } catch (Exception e) {
            log.error("Error executing tool: {}", e.getMessage(), e);
            return McpResponse.error(-32000, "Tool execution failed: " + e.getMessage(), requestId);
        }
    }

    // ==================== Définition des outils ====================

    /**
     * Définit l'outil "get_user_repositories"
     */
    private McpTool createGetUserRepositoriesTool() {
        return new McpTool(
                "get_user_repositories",
                "Get all public repositories for a GitHub user. Returns repository name, description, language, stars, and fork count.",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "username", Map.of(
                                        "type", "string",
                                        "description", "GitHub username (e.g., 'torvalds', 'octocat')")),
                        "required", List.of("username")));
    }

    /**
     * Définit l'outil "get_repository_commits"
     */
    private McpTool createGetRepositoryCommitsTool() {
        return new McpTool(
                "get_repository_commits",
                "Get recent commits from a GitHub repository. Returns commit SHA, author, date, and message.",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "owner", Map.of(
                                        "type", "string",
                                        "description", "Repository owner username"),
                                "repo", Map.of(
                                        "type", "string",
                                        "description", "Repository name"),
                                "limit", Map.of(
                                        "type", "integer",
                                        "description", "Maximum number of commits to return (default: 10, max: 100)",
                                        "default", 10)),
                        "required", List.of("owner", "repo")));
    }

    /**
     * Définit l'outil "get_repository_info"
     */
    private McpTool createGetRepositoryInfoTool() {
        return new McpTool(
                "get_repository_info",
                "Get detailed information about a specific GitHub repository. Returns full repository metadata including description, stars, forks, language, license, and more.",
                Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "owner", Map.of(
                                        "type", "string",
                                        "description", "Repository owner username"),
                                "repo", Map.of(
                                        "type", "string",
                                        "description", "Repository name")),
                        "required", List.of("owner", "repo")));
    }

    // ==================== Exécution des outils ====================

    /**
     * Exécute l'outil "get_user_repositories"
     */
    private List<Repository> executeGetUserRepositories(Map<String, Object> arguments) {
        String username = (String) arguments.get("username");

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("'username' parameter is required and cannot be empty");
        }

        log.info("Fetching repositories for user: {}", username);
        List<Repository> repos = gitHubService.getUserRepositories(username);
        log.info("Found {} repositories for user: {}", repos.size(), username);

        return repos;
    }

    /**
     * Exécute l'outil "get_repository_commits"
     */
    private List<Commit> executeGetRepositoryCommits(Map<String, Object> arguments) {
        String owner = (String) arguments.get("owner");
        String repo = (String) arguments.get("repo");
        Object limitObj = arguments.get("limit");

        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("'owner' parameter is required and cannot be empty");
        }

        if (repo == null || repo.trim().isEmpty()) {
            throw new IllegalArgumentException("'repo' parameter is required and cannot be empty");
        }

        // Limit par défaut : 10
        int limit = 10;
        if (limitObj != null) {
            if (limitObj instanceof Integer) {
                limit = (Integer) limitObj;
            } else if (limitObj instanceof String) {
                try {
                    limit = Integer.parseInt((String) limitObj);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("'limit' must be a valid integer");
                }
            }
        }

        // Limiter à 100 commits maximum
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("'limit' must be between 1 and 100");
        }

        log.info("Fetching {} commits for repo: {}/{}", limit, owner, repo);
        List<Commit> commits = gitHubService.getRepositoryCommits(owner, repo, limit);
        log.info("Found {} commits for repo: {}/{}", commits.size(), owner, repo);

        return commits;
    }

    /**
     * Exécute l'outil "get_repository_info"
     */
    private Repository executeGetRepositoryInfo(Map<String, Object> arguments) {
        String owner = (String) arguments.get("owner");
        String repo = (String) arguments.get("repo");

        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("'owner' parameter is required and cannot be empty");
        }

        if (repo == null || repo.trim().isEmpty()) {
            throw new IllegalArgumentException("'repo' parameter is required and cannot be empty");
        }

        log.info("Fetching info for repo: {}/{}", owner, repo);
        Repository repository = gitHubService.getRepository(owner, repo);
        log.info("Successfully fetched info for repo: {}/{}", owner, repo);

        return repository;
    }
}