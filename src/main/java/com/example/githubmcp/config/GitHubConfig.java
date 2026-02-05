package com.example.githubmcp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Configuration pour WebClient
 * 
 * Configure le client HTTP réactif pour communiquer avec l'API GitHub
 */
@Configuration
public class GitHubConfig {

    @Value("${github.api.url:https://api.github.com}")
    private String githubApiUrl;

    @Value("${github.api.token:}")
    private String githubToken;

    /**
     * Crée et configure un bean WebClient pour l'API GitHub
     * 
     * @return WebClient configuré avec l'URL de base et le token (si disponible)
     */
    @Bean
    public WebClient webClient() {
        WebClient.Builder builder = WebClient.builder()
                .baseUrl(githubApiUrl)
                .defaultHeader("Accept", "application/vnd.github.v3+json")
                .defaultHeader("User-Agent", "GitHub-MCP-Server");

        // Ajouter le token d'authentification si disponible
        if (githubToken != null && !githubToken.isEmpty()) {
            builder.defaultHeader("Authorization", "Bearer " + githubToken);
        }

        return builder.build();
    }
}