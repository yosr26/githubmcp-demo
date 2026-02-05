package com.example.githubmcp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Modèle pour un commit GitHub
 * 
 * Correspond à la structure de données retournée par l'API GitHub
 * Documentation: https://docs.github.com/en/rest/commits/commits
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Commit {

    @JsonProperty("sha")
    private String sha;

    @JsonProperty("commit")
    private CommitDetail commit;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("author")
    private Author author;

    @JsonProperty("committer")
    private Author committer;

    // Constructeurs
    public Commit() {
    }

    // Getters et Setters
    public String getSha() {
        return sha;
    }

    public void setSha(String sha) {
        this.sha = sha;
    }

    public CommitDetail getCommit() {
        return commit;
    }

    public void setCommit(CommitDetail commit) {
        this.commit = commit;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public void setHtmlUrl(String htmlUrl) {
        this.htmlUrl = htmlUrl;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    public Author getCommitter() {
        return committer;
    }

    public void setCommitter(Author committer) {
        this.committer = committer;
    }

    @Override
    public String toString() {
        return "Commit{" +
                "sha='" + sha + '\'' +
                ", message='" + (commit != null ? commit.getMessage() : null) + '\'' +
                ", author='" + (commit != null && commit.getAuthor() != null ? commit.getAuthor().getName() : null)
                + '\'' +
                '}';
    }

    /**
     * Classe interne pour les détails du commit
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CommitDetail {
        @JsonProperty("message")
        private String message;

        @JsonProperty("author")
        private CommitAuthor author;

        @JsonProperty("committer")
        private CommitAuthor committer;

        @JsonProperty("tree")
        private Tree tree;

        @JsonProperty("comment_count")
        private Integer commentCount;

        // Getters et Setters
        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public CommitAuthor getAuthor() {
            return author;
        }

        public void setAuthor(CommitAuthor author) {
            this.author = author;
        }

        public CommitAuthor getCommitter() {
            return committer;
        }

        public void setCommitter(CommitAuthor committer) {
            this.committer = committer;
        }

        public Tree getTree() {
            return tree;
        }

        public void setTree(Tree tree) {
            this.tree = tree;
        }

        public Integer getCommentCount() {
            return commentCount;
        }

        public void setCommentCount(Integer commentCount) {
            this.commentCount = commentCount;
        }
    }

    /**
     * Classe interne pour l'auteur du commit
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CommitAuthor {
        @JsonProperty("name")
        private String name;

        @JsonProperty("email")
        private String email;

        @JsonProperty("date")
        private String date;

        // Getters et Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }
    }

    /**
     * Classe interne pour l'utilisateur GitHub (auteur/committer)
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Author {
        @JsonProperty("login")
        private String login;

        @JsonProperty("id")
        private Long id;

        @JsonProperty("avatar_url")
        private String avatarUrl;

        @JsonProperty("html_url")
        private String htmlUrl;

        @JsonProperty("type")
        private String type;

        // Getters et Setters
        public String getLogin() {
            return login;
        }

        public void setLogin(String login) {
            this.login = login;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getAvatarUrl() {
            return avatarUrl;
        }

        public void setAvatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
        }

        public String getHtmlUrl() {
            return htmlUrl;
        }

        public void setHtmlUrl(String htmlUrl) {
            this.htmlUrl = htmlUrl;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    /**
     * Classe interne pour l'arbre Git
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Tree {
        @JsonProperty("sha")
        private String sha;

        @JsonProperty("url")
        private String url;

        // Getters et Setters
        public String getSha() {
            return sha;
        }

        public void setSha(String sha) {
            this.sha = sha;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}