package com.example.githubmcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Modèle pour la définition d'un outil MCP
 * 
 * Représente un outil (tool) exposé par le serveur MCP.
 * Les outils sont des fonctions que les clients MCP (comme Claude) peuvent
 * appeler.
 */
public class McpTool {

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("inputSchema")
    private Map<String, Object> inputSchema;

    // Constructeurs
    public McpTool() {
    }

    /**
     * @param name        Nom unique de l'outil (ex: "get_user_repositories")
     * @param description Description de ce que fait l'outil
     * @param inputSchema Schéma JSON des paramètres d'entrée
     */
    public McpTool(String name, String description, Map<String, Object> inputSchema) {
        this.name = name;
        this.description = description;
        this.inputSchema = inputSchema;
    }

    // Getters et Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Object> getInputSchema() {
        return inputSchema;
    }

    public void setInputSchema(Map<String, Object> inputSchema) {
        this.inputSchema = inputSchema;
    }

    @Override
    public String toString() {
        return "McpTool{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", inputSchema=" + inputSchema +
                '}';
    }

    /**
     * Méthode builder pour créer facilement des outils
     */
    public static class Builder {
        private String name;
        private String description;
        private Map<String, Object> inputSchema;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder inputSchema(Map<String, Object> inputSchema) {
            this.inputSchema = inputSchema;
            return this;
        }

        public McpTool build() {
            return new McpTool(name, description, inputSchema);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}