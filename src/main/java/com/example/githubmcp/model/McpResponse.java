package com.example.githubmcp.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Modèle pour les réponses MCP (JSON-RPC 2.0)
 * 
 * Format de succès:
 * {
 * "jsonrpc": "2.0",
 * "result": {...},
 * "id": "request-id"
 * }
 * 
 * Format d'erreur:
 * {
 * "jsonrpc": "2.0",
 * "error": {
 * "code": -32000,
 * "message": "Error message"
 * },
 * "id": "request-id"
 * }
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpResponse {

    @JsonProperty("jsonrpc")
    private String jsonrpc = "2.0";

    @JsonProperty("result")
    private Object result;

    @JsonProperty("error")
    private McpError error;

    @JsonProperty("id")
    private String id;

    // Constructeurs
    public McpResponse() {
    }

    /**
     * Constructeur pour une réponse de succès
     */
    public McpResponse(Object result, String id) {
        this.jsonrpc = "2.0";
        this.result = result;
        this.id = id;
    }

    /**
     * Constructeur pour une réponse d'erreur
     */
    public McpResponse(McpError error, String id) {
        this.jsonrpc = "2.0";
        this.error = error;
        this.id = id;
    }

    public McpResponse(String jsonrpc, Object result, McpError error, String id) {
        this.jsonrpc = jsonrpc;
        this.result = result;
        this.error = error;
        this.id = id;
    }

    // Getters et Setters
    public String getJsonrpc() {
        return jsonrpc;
    }

    public void setJsonrpc(String jsonrpc) {
        this.jsonrpc = jsonrpc;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public McpError getError() {
        return error;
    }

    public void setError(McpError error) {
        this.error = error;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * Méthode utilitaire pour créer une réponse de succès
     */
    public static McpResponse success(Object result, String id) {
        return new McpResponse(result, id);
    }

    /**
     * Méthode utilitaire pour créer une réponse d'erreur
     */
    public static McpResponse error(int code, String message, String id) {
        return new McpResponse(new McpError(code, message), id);
    }

    @Override
    public String toString() {
        return "McpResponse{" +
                "jsonrpc='" + jsonrpc + '\'' +
                ", result=" + result +
                ", error=" + error +
                ", id='" + id + '\'' +
                '}';
    }
}