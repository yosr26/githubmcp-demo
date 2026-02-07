package com.example.githubmcp;

import com.example.githubmcp.model.McpRequest;
import com.example.githubmcp.model.McpResponse;
import com.example.githubmcp.service.McpService;
import com.example.githubmcp.service.GitHubService;
import com.example.githubmcp.config.GitHubConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;

/**
 * Stdio transport for MCP
 * This allows Claude Desktop to communicate with the server
 * 
 * Usage in Claude Desktop config:
 * {
 * "mcpServers": {
 * "github": {
 * "command": "java",
 * "args": ["-jar", "path/to/github-mcp-server.jar", "--stdio"]
 * }
 * }
 * }
 */
public class StdioMcpServer {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        // Check if stdio mode is requested
        boolean stdioMode = args.length > 0 && "--stdio".equals(args[0]);

        if (!stdioMode) {
            // Start HTTP server instead
            GithubMcpApplication.main(args);
            return;
        }

        // Initialize services manually (without Spring Boot for stdio)
        String githubToken = System.getenv("GITHUB_TOKEN");

        WebClient webClient = WebClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Accept", "application/vnd.github.v3+json")
                .defaultHeader("User-Agent", "GitHub-MCP-Server")
                .defaultHeader("Authorization", githubToken != null && !githubToken.isEmpty()
                        ? "Bearer " + githubToken
                        : "")
                .build();

        GitHubService gitHubService = new GitHubService(webClient);
        McpService mcpService = new McpService(gitHubService);

        // Start stdio loop
        runStdioLoop(mcpService);
    }

    private static void runStdioLoop(McpService mcpService) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
                PrintWriter writer = new PrintWriter(System.out, true)) {

            System.err.println("MCP Server started in stdio mode");

            String line;
            while ((line = reader.readLine()) != null) {
                try {
                    // Parse incoming JSON-RPC request
                    McpRequest request = objectMapper.readValue(line, McpRequest.class);
                    System.err.println("Received: " + request.getMethod());

                    // Process request
                    McpResponse response = processRequest(request, mcpService);

                    // Write response as JSON to stdout
                    String jsonResponse = objectMapper.writeValueAsString(response);
                    writer.println(jsonResponse);
                    writer.flush();

                } catch (Exception e) {
                    System.err.println("Error processing request: " + e.getMessage());
                    // Send error response
                    McpResponse errorResponse = McpResponse.error(
                            -32603,
                            "Internal error: " + e.getMessage(),
                            "unknown");
                    writer.println(objectMapper.writeValueAsString(errorResponse));
                    writer.flush();
                }
            }

        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static McpResponse processRequest(McpRequest request, McpService mcpService) {
        // Validate JSON-RPC version
        if (!"2.0".equals(request.getJsonrpc())) {
            return McpResponse.error(-32600, "Invalid Request: jsonrpc must be '2.0'", request.getId());
        }

        if (request.getMethod() == null || request.getMethod().isEmpty()) {
            return McpResponse.error(-32600, "Invalid Request: method is required", request.getId());
        }

        // Route to appropriate method
        return switch (request.getMethod()) {
            case "initialize" -> mcpService.initialize(request.getParams(), request.getId());
            case "tools/list" -> mcpService.listTools(request.getId());
            case "tools/call" -> mcpService.callTool(request.getParams(), request.getId());
            default -> McpResponse.error(-32601, "Method not found: " + request.getMethod(), request.getId());
        };
    }
}