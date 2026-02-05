package com.example.githubmcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Modèle pour les informations du serveur MCP
 * 
 * Retourné par l'endpoint /mcp/info
 */
public class McpServerInfo {

    @JsonProperty("name")
    private String name;

    @JsonProperty("version")
    private String version;

    @JsonProperty("capabilities")
    private Map<String, Boolean> capabilities;

    @JsonProperty("description")
    private String description;

    // Constructeurs
    public McpServerInfo() {
    }

    public McpServerInfo(String name, String version, Map<String, Boolean> capabilities) {
        this.name = name;
        this.version = version;
        this.capabilities = capabilities;
    }

    public McpServerInfo(String name, String version, Map<String, Boolean> capabilities, String description) {
        this.name = name;
        this.version = version;
        this.capabilities = capabilities;
        this.description = description;
    }

    // Getters et Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Map<String, Boolean> getCapabilities() {
        return capabilities;
    }

    public void setCapabilities(Map<String, Boolean> capabilities) {
        this.capabilities = capabilities;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "McpServerInfo{" +
                "name='" + name + '\'' +
                ", version='" + version + '\'' +
                ", capabilities=" + capabilities +
                ", description='" + description + '\'' +
                '}';
    }
}