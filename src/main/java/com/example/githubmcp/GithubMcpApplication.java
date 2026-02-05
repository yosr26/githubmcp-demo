package com.example.githubmcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application GitHub MCP Server
 * 
 * Cette application expose l'API GitHub via le protocole MCP (Model Context
 * Protocol)
 * développé par Anthropic pour permettre aux LLMs d'interagir avec des sources
 * de données
 * externes de manière standardisée.
 * 
 * Architecture:
 * - McpController : Gère les requêtes JSON-RPC 2.0
 * - McpService : Définit et exécute les outils MCP
 * - GitHubService : Communique avec l'API GitHub
 * 
 * Endpoints principaux:
 * - GET /mcp/info : Informations sur le serveur
 * - POST /mcp : Point d'entrée pour toutes les requêtes MCP
 * - GET /mcp/health : Health check
 * 
 * @author GitHub MCP Team
 * @version 1.0.0
 */
@SpringBootApplication
public class GithubMcpApplication {

    public static void main(String[] args) {
        SpringApplication.run(GithubMcpApplication.class, args);

        System.out.println("=".repeat(60));
        System.out.println("🚀 GitHub MCP Server started successfully!");
        System.out.println("=".repeat(60));
        System.out.println("📍 Server running on: http://localhost:8080");
        System.out.println("📊 Server info: http://localhost:8080/mcp/info");
        System.out.println("💚 Health check: http://localhost:8080/mcp/health");
        System.out.println("=".repeat(60));
        System.out.println("📖 Available MCP tools:");
        System.out.println("   1. get_user_repositories");
        System.out.println("   2. get_repository_commits");
        System.out.println("   3. get_repository_info");
        System.out.println("=".repeat(60));
        System.out.println("🔧 Test with curl:");
        System.out.println("   curl -X POST http://localhost:8080/mcp \\");
        System.out.println("     -H 'Content-Type: application/json' \\");
        System.out.println("     -d '{\"jsonrpc\":\"2.0\",\"method\":\"tools/list\",\"id\":\"1\"}'");
        System.out.println("=".repeat(60));
    }
}