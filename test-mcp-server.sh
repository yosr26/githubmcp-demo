#!/bin/bash

# Script de test pour le serveur MCP GitHub
# Utilisation: ./test-mcp-server.sh

# Couleurs pour l'affichage
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Configuration
BASE_URL="http://localhost:8080"

echo "=============================================="
echo "🧪 Tests du serveur GitHub MCP"
echo "=============================================="
echo ""

# Fonction pour afficher un test
print_test() {
    echo -e "${BLUE}Test:${NC} $1"
}

# Fonction pour afficher une réussite
print_success() {
    echo -e "${GREEN}✓ SUCCESS${NC}"
    echo ""
}

# Fonction pour afficher un échec
print_error() {
    echo -e "${RED}✗ FAILED${NC}"
    echo ""
}

# Vérifier que le serveur est en cours d'exécution
echo -e "${YELLOW}Vérification de la disponibilité du serveur...${NC}"
if ! curl -s "$BASE_URL/mcp/health" > /dev/null; then
    echo -e "${RED}Erreur: Le serveur n'est pas accessible sur $BASE_URL${NC}"
    echo "Assurez-vous que le serveur est démarré avec: mvn spring-boot:run"
    exit 1
fi
echo -e "${GREEN}✓ Serveur accessible${NC}"
echo ""

# Test 1: Health Check
print_test "1. Health Check"
response=$(curl -s "$BASE_URL/mcp/health")
echo "Response: $response"
if echo "$response" | grep -q "UP"; then
    print_success
else
    print_error
fi

# Test 2: Server Info
print_test "2. Server Info"
response=$(curl -s "$BASE_URL/mcp/info")
echo "$response" | python3 -m json.tool 2>/dev/null || echo "$response"
if echo "$response" | grep -q "GitHub MCP Server"; then
    print_success
else
    print_error
fi

# Test 3: Tools List
print_test "3. Liste des outils MCP (tools/list)"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/list",
    "id": "test-1"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null || echo "$response"
if echo "$response" | grep -q "get_user_repositories"; then
    print_success
else
    print_error
fi

# Test 4: Get User Repositories (octocat)
print_test "4. Récupération des repos de 'octocat'"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "get_user_repositories",
      "arguments": {
        "username": "octocat"
      }
    },
    "id": "test-2"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null | head -50 || echo "$response" | head -50
if echo "$response" | grep -q "result"; then
    print_success
else
    print_error
fi

# Test 5: Get Repository Info (spring-projects/spring-boot)
print_test "5. Info du repo 'spring-projects/spring-boot'"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "get_repository_info",
      "arguments": {
        "owner": "spring-projects",
        "repo": "spring-boot"
      }
    },
    "id": "test-3"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null | head -30 || echo "$response" | head -30
if echo "$response" | grep -q "spring-boot"; then
    print_success
else
    print_error
fi

# Test 6: Get Repository Commits (torvalds/linux)
print_test "6. Derniers commits de 'torvalds/linux' (limit: 5)"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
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
    "id": "test-4"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null | head -40 || echo "$response" | head -40
if echo "$response" | grep -q "sha"; then
    print_success
else
    print_error
fi

# Test 7: Erreur - Méthode inconnue
print_test "7. Gestion d'erreur - Méthode inconnue"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "unknown/method",
    "id": "test-5"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null || echo "$response"
if echo "$response" | grep -q "error"; then
    print_success
else
    print_error
fi

# Test 8: Erreur - Paramètres invalides
print_test "8. Gestion d'erreur - Paramètres manquants"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "get_user_repositories",
      "arguments": {}
    },
    "id": "test-6"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null || echo "$response"
if echo "$response" | grep -q "error"; then
    print_success
else
    print_error
fi

# Test 9: Erreur - Utilisateur inexistant
print_test "9. Gestion d'erreur - Utilisateur inexistant"
response=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "method": "tools/call",
    "params": {
      "name": "get_user_repositories",
      "arguments": {
        "username": "this-user-definitely-does-not-exist-12345"
      }
    },
    "id": "test-7"
  }')
echo "$response" | python3 -m json.tool 2>/dev/null || echo "$response"
if echo "$response" | grep -q "error"; then
    print_success
else
    print_error
fi

echo "=============================================="
echo -e "${GREEN}✅ Tests terminés !${NC}"
echo "=============================================="