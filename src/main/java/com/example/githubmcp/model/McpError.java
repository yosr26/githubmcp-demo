package com.example.githubmcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Modèle pour les erreurs MCP (JSON-RPC 2.0)
 * 
 * Codes d'erreur standard JSON-RPC:
 * -32700: Parse error
 * -32600: Invalid Request
 * -32601: Method not found
 * -32602: Invalid params
 * -32603: Internal error
 * -32000 to -32099: Server error (custom)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpError {

    @JsonProperty("code")
    private int code;

    @JsonProperty("message")
    private String message;

    @JsonProperty("data")
    private Object data;

    // Constructeurs
    public McpError() {
    }

    public McpError(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public McpError(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // Getters et Setters
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    // Méthodes utilitaires pour créer des erreurs courantes
    public static McpError parseError(String detail) {
        return new McpError(-32700, "Parse error: " + detail);
    }

    public static McpError invalidRequest(String detail) {
        return new McpError(-32600, "Invalid Request: " + detail);
    }

    public static McpError methodNotFound(String method) {
        return new McpError(-32601, "Method not found: " + method);
    }

    public static McpError invalidParams(String detail) {
        return new McpError(-32602, "Invalid params: " + detail);
    }

    public static McpError internalError(String detail) {
        return new McpError(-32603, "Internal error: " + detail);
    }

    public static McpError toolExecutionError(String toolName, String detail) {
        return new McpError(-32000, "Tool execution failed for '" + toolName + "': " + detail);
    }

    @Override
    public String toString() {
        return "McpError{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}