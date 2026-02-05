# GitHub MCP Server

Un serveur MCP (Model Context Protocol) pour intégrer l'API GitHub avec Claude et d'autres clients MCP. Ce serveur expose des outils permettant de récupérer des informations sur les dépôts GitHub, les commits et les utilisateurs.

## 📋 Table des matières

- [Fonctionnalités](#fonctionnalités)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Configuration](#configuration)
- [Utilisation](#utilisation)
- [Outils disponibles](#outils-disponibles)
- [API Endpoints](#api-endpoints)
- [Tests](#tests)
- [Architecture](#architecture)
- [Dépannage](#dépannage)
- [Contribution](#contribution)
- [Licence](#licence)

## ✨ Fonctionnalités

- ✅ **Protocole MCP** : Implémentation complète du protocole JSON-RPC 2.0
- ✅ **Transport HTTP** : Serveur REST pour tests et intégrations personnalisées
- ✅ **Intégration GitHub** : Accès aux dépôts, commits et informations utilisateur
- ✅ **Gestion d'erreurs** : Gestion robuste des erreurs avec codes JSON-RPC appropriés
- ✅ **Rate limiting** : Support des tokens GitHub pour augmenter les limites de taux
- ✅ **Logging détaillé** : Logs complets pour le débogage et la surveillance

## 🔧 Prérequis

- **Java 17+** (Java 21 recommandé)
- **Maven 3.6+**
- **GitHub Personal Access Token** (optionnel mais recommandé)

## 📦 Installation

### 1. Cloner le projet
```bash
git clone https://github.com/votre-username/github-mcp-server.git
cd github-mcp-server
```

### 2. Compiler le projet
```bash
mvn clean package
```

Cela créera un fichier JAR exécutable dans `target/github-mcp-server-1.0.0.jar`

### 3. Obtenir un token GitHub (recommandé)

1. Aller sur https://github.com/settings/tokens
2. Cliquer sur "Generate new token" → "Generate new token (classic)"
3. Sélectionner les permissions : `public_repo` (lecture seule)
4. Copier le token généré (commence par `ghp_`)

## ⚙️ Configuration

### Option 1 : Variable d'environnement (recommandé)
```bash
# Windows PowerShell
$env:GITHUB_TOKEN="ghp_votre_token_ici"

# Windows CMD
set GITHUB_TOKEN=ghp_votre_token_ici

# Linux/Mac
export GITHUB_TOKEN=ghp_votre_token_ici
```

### Option 2 : Fichier application.properties

Éditer `src/main/resources/application.properties` :
```properties
github.api.token=ghp_votre_token_ici
```

⚠️ **Attention** : Ne jamais commiter le token dans Git !

### Limites de taux GitHub

| Configuration | Limite |
|---------------|--------|
| Sans token | 60 requêtes/heure |
| Avec token | 5,000 requêtes/heure |

## 🚀 Utilisation

### Démarrer le serveur HTTP
```bash
# Avec Maven
mvn spring-boot:run

# Avec JAR
java -jar target/github-mcp-server-1.0.0.jar
```

Le serveur démarre sur `http://localhost:8080`

### Vérifier que le serveur fonctionne
```bash
curl http://localhost:8080/mcp/health
```

**Réponse attendue :**
```json
{
  "status": "UP",
  "service": "GitHub MCP Server"
}
```

## 🛠️ Outils disponibles

Le serveur expose 3 outils MCP :

### 1. `get_user_repositories`

Récupère tous les dépôts publics d'un utilisateur GitHub.

**Paramètres :**
- `username` (string, requis) : Nom d'utilisateur GitHub

**Exemple :**
```json
{
  "jsonrpc": "2.0",
  "method": "tools/call",
  "params": {
    "name": "get_user_repositories",
    "arguments": {
      "username": "torvalds"
    }
  },
  "id": "1"
}
```

### 2. `get_repository_commits`

Récupère les commits récents d'un dépôt.

**Paramètres :**
- `owner` (string, requis) : Propriétaire du dépôt
- `repo` (string, requis) : Nom du dépôt
- `limit` (integer, optionnel) : Nombre de commits (défaut: 10, max: 100)

**Exemple :**
```json
{
  "jsonrpc": "2.0",
  "method": "tools/call",
  "params": {
    "name": "get_repository_commits",
    "arguments": {
      "owner": "torvalds",
      "repo": "linux",
      "limit": 5
    }
  },
  "id": "2"
}
```

### 3. `get_repository_info`

Récupère les informations détaillées d'un dépôt spécifique.

**Paramètres :**
- `owner` (string, requis) : Propriétaire du dépôt
- `repo` (string, requis) : Nom du dépôt

**Exemple :**
```json
{
  "jsonrpc": "2.0",
  "method": "tools/call",
  "params": {
    "name": "get_repository_info",
    "arguments": {
      "owner": "spring-projects",
      "repo": "spring-boot"
    }
  },
  "id": "3"
}
```

## 📡 API Endpoints

### GET `/mcp/health`

Vérification de santé du serveur.

**Réponse :**
```json
{
  "status": "UP",
  "service": "GitHub MCP Server"
}
```

### GET `/mcp/info`

Informations sur le serveur MCP.

**Réponse :**
```json
{
  "name": "GitHub MCP Server",
  "version": "1.0.0",
  "capabilities": {
    "tools": true,
    "resources": false,
    "prompts": false
  },
  "description": "MCP Server for GitHub API integration"
}
```

### POST `/mcp`

Endpoint principal pour toutes les requêtes MCP (JSON-RPC 2.0).

**Méthodes supportées :**
- `initialize` : Initialisation de la connexion MCP
- `tools/list` : Liste tous les outils disponibles
- `tools/call` : Exécute un outil spécifique

## 🧪 Tests

### Avec Postman

1. Importer la collection Postman (voir `postman_collection.json`)
2. Tester les endpoints dans l'ordre :
   - Health Check
   - Server Info
   - List Tools
   - Get User Repositories
   - Get Repository Commits
   - Get Repository Info

### Avec curl (PowerShell)
```powershell
# Health check
curl.exe http://localhost:8080/mcp/health

# Lister les outils
curl.exe -X POST http://localhost:8080/mcp `
  -H "Content-Type: application/json" `
  -d '{\"jsonrpc\":\"2.0\",\"method\":\"tools/list\",\"id\":\"1\"}'

# Récupérer les dépôts d'un utilisateur
curl.exe -X POST http://localhost:8080/mcp `
  -H "Content-Type: application/json" `
  -d '{\"jsonrpc\":\"2.0\",\"method\":\"tools/call\",\"params\":{\"name\":\"get_user_repositories\",\"arguments\":{\"username\":\"torvalds\"}},\"id\":\"2\"}'
```

## 🏗️ Architecture
```
github-mcp-server/
├── src/
│   ├── main/
│   │   ├── java/com/example/githubmcp/
│   │   │   ├── controller/
│   │   │   │   └── McpController.java          # Endpoints REST
│   │   │   ├── service/
│   │   │   │   ├── McpService.java             # Logique MCP
│   │   │   │   └── GitHubService.java          # Intégration GitHub API
│   │   │   ├── model/
│   │   │   │   ├── McpRequest.java             # Modèle de requête JSON-RPC
│   │   │   │   ├── McpResponse.java            # Modèle de réponse JSON-RPC
│   │   │   │   ├── McpError.java               # Modèle d'erreur JSON-RPC
│   │   │   │   ├── McpTool.java                # Définition d'outil
│   │   │   │   ├── McpServerInfo.java          # Info serveur
│   │   │   │   ├── Repository.java             # DTO GitHub Repository
│   │   │   │   └── Commit.java                 # DTO GitHub Commit
│   │   │   ├── config/
│   │   │   │   └── GitHubConfig.java           # Configuration WebClient
│   │   │   └── GithubMcpApplication.java       # Classe principale
│   │   └── resources/
│   │       └── application.properties          # Configuration application
│   └── test/
│       └── java/com/example/githubmcp/
│           └── GithubMcpApplicationTests.java
├── pom.xml                                     # Dépendances Maven
└── README.md
```

### Technologies utilisées

- **Spring Boot 3.x** : Framework web et injection de dépendances
- **Spring WebFlux** : Client HTTP réactif (WebClient)
- **Jackson** : Sérialisation/désérialisation JSON
- **SLF4J + Logback** : Logging
- **Maven** : Gestion des dépendances

## 🐛 Dépannage

### Le serveur ne démarre pas

**Problème :** Port 8080 déjà utilisé

**Solution :** Changer le port dans `application.properties` :
```properties
server.port=8081
```

### Erreur "GitHub API rate limit exceeded"

**Problème :** Limite de taux dépassée (60 requêtes/heure sans token)

**Solution :** Configurer un token GitHub (voir [Configuration](#configuration))

### Erreur "User not found" ou "Repository not found"

**Problème :** L'utilisateur ou le dépôt n'existe pas

**Solution :** Vérifier l'orthographe du nom d'utilisateur/dépôt

### Les commits ne s'affichent pas

**Problème :** Le dépôt est vide ou privé

**Solution :** Utiliser un dépôt public avec des commits

## 📚 Documentation de référence

- [Model Context Protocol Specification](https://spec.modelcontextprotocol.io/)
- [GitHub REST API Documentation](https://docs.github.com/en/rest)
- [JSON-RPC 2.0 Specification](https://www.jsonrpc.org/specification)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)

## 🤝 Contribution

Les contributions sont les bienvenues ! Voici comment contribuer :

1. Fork le projet
2. Créer une branche (`git checkout -b feature/amelioration`)
3. Commit les changements (`git commit -m 'Ajout nouvelle fonctionnalité'`)
4. Push vers la branche (`git push origin feature/amelioration`)
5. Ouvrir une Pull Request

## 📄 Licence

Ce projet est sous licence MIT. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

## 👨‍💻 Auteur

Votre Nom - [@votre_username](https://github.com/votre_username)

## 🙏 Remerciements

- [Anthropic](https://www.anthropic.com/) pour le protocole MCP
- [GitHub](https://github.com/) pour l'API REST
- La communauté Spring Boot

---

**Note :** Ce serveur implémente actuellement le transport HTTP pour le protocole MCP. Pour une compatibilité complète avec Claude Desktop, un transport stdio sera ajouté dans une prochaine version.
```

---

## 📝 Fichier LICENSE (MIT)

Créez aussi un fichier `LICENSE` :
```
MIT License

Copyright (c) 2025 [Votre Nom]

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.