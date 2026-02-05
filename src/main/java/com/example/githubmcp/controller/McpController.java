package com.example.githubmcp.controller;

import com.example.githubmcp.model.McpRequest;
import com.example.githubmcp.model.McpResponse;
import com.example.githubmcp.model.McpServerInfo;
import com.example.githubmcp.service.McpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Contrôleur principal pour le protocole MCP
 * 
 * Endpoints:
 * - GET /mcp/info : Informations sur le serveur
 * - POST /mcp : Point d'entrée principal pour toutes les requêtes JSON-RPC
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/mcp")
public class McpController {

    private static final Logger log = LoggerFactory.getLogger(McpController.class);

    private final McpService mcpService;

    public McpController(McpService mcpService) {
        this.mcpService = mcpService;
    }

    /**
     * Endpoint pour obtenir les informations du serveur MCP
     * 
     * @return Informations sur le serveur (nom, version, capacités)
     */
    @GetMapping("/info")
    public ResponseEntity<McpServerInfo> getServerInfo() {
        log.info("Request received: GET /mcp/info");

        McpServerInfo info = new McpServerInfo(
                "GitHub MCP Server",
                "1.0.0",
                Map.of(
                        "tools", true,
                        "resources", false,
                        "prompts", false),
                "MCP Server for GitHub API integration - exposes GitHub repositories and commits data");

        return ResponseEntity.ok(info);
    }

    /**
     * Point d'entrée principal pour toutes les requêtes MCP (JSON-RPC 2.0)
     * 
     * Gère les méthodes:
     * - tools/list : Liste tous les outils disponibles
     * - tools/call : Exécute un outil spécifique
     * 
     * @param request Requête MCP au format JSON-RPC 2.0
     * @return Réponse MCP au format JSON-RPC 2.0
     */
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<McpResponse> handleMcpRequest(@RequestBody McpRequest request) {
        log.info("MCP request received: method={}, id={}", request.getMethod(), request.getId());
        log.debug("Full request: {}", request);

        try {
            // Validation de la requête JSON-RPC
            if (!"2.0".equals(request.getJsonrpc())) {
                log.warn("Invalid JSON-RPC version: {}", request.getJsonrpc());
                return ResponseEntity.badRequest().body(
                        McpResponse.error(-32600, "Invalid Request: jsonrpc must be '2.0'", request.getId()));
            }

            if (request.getMethod() == null || request.getMethod().isEmpty()) {
                log.warn("Missing method in request");
                return ResponseEntity.badRequest().body(
                        McpResponse.error(-32600, "Invalid Request: method is required", request.getId()));
            }

            // Router vers la méthode appropriée
            McpResponse response = switch (request.getMethod()) {
                case "initialize" -> {
                    log.info("Handling initialize request");
                    yield mcpService.initialize(request.getParams(), request.getId());
                }
                case "tools/list" -> {
                    log.info("Handling tools/list request");
                    yield mcpService.listTools(request.getId());
                }
                case "tools/call" -> {
                    log.info("Handling tools/call request");
                    yield mcpService.callTool(request.getParams(), request.getId());
                }
                default -> {
                    log.warn("Unknown method: {}", request.getMethod());
                    yield McpResponse.error(
                            -32601,
                            "Method not found: " + request.getMethod(),
                            request.getId());
                }
            };

            log.info("Request processed successfully: id={}", request.getId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing MCP request: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(
                    McpResponse.error(-32603, "Internal error: " + e.getMessage(), request.getId()));
        }
    }

    /**
     * Endpoint de test pour vérifier que le serveur fonctionne
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "GitHub MCP Server"));
    }
}