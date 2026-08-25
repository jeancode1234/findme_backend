# Module Security

Ce module contient toute la configuration de sécurité de l'application FindMe GeoLink Africa, incluant l'authentification JWT, la configuration Spring Security et la gestion des tokens.

## 📁 Structure

```
security/
├── JwtAuthenticationFilter.java   # Filtre d'authentification JWT
├── JwtService.java               # Service de gestion des tokens JWT
└── SecurityConfig.java           # Configuration Spring Security
```

## 🔧 Composants

### JwtService

Service centralisé pour la génération et la validation des tokens JWT.

**Responsabilités**:
- Génération de tokens JWT
- Extraction des informations des tokens
- Validation des tokens
- Gestion de l'expiration

**Méthodes principales**:
```java
String generateToken(String userId, String email, String role)
String extractUsername(String token)
String extractUserId(String token)
String extractRole(String token)
<T> T extractClaim(String token, Function<Claims, T> claimsResolver)
boolean isTokenValid(String token, String username)
```

**Structure du token JWT**:
```json
{
  "sub": "user@example.com",
  "userId": "uuid-de-l-utilisateur",
  "email": "user@example.com",
  "role": "USER",
  "iat": 1234567890,
  "exp": 1234567890
}
```

**Claims personnalisés**:
- `userId`: Identifiant unique de l'utilisateur
- `email`: Email de l'utilisateur
- `role`: Rôle de l'utilisateur (USER ou ADMIN)

**Configuration**:
- `spring.jwt.secret`: Clé secrète pour la signature (à configurer en production)
- `spring.jwt.expiration`: Durée de validité du token (en millisecondes, défaut: 24h)

**Algorithme**: HMAC SHA256

### JwtAuthenticationFilter

Filtre Spring Security qui intercepte chaque requête HTTP pour valider le token JWT.

**Responsabilités**:
- Extraction du token de l'en-tête `Authorization`
- Validation du token
- Chargement de l'authentification dans le contexte Spring Security
- Gestion des erreurs d'authentification

**Fonctionnement**:
1. Extrait le token de l'en-tête `Authorization: Bearer {token}`
2. Valide le token via `JwtService`
3. Extrait le nom d'utilisateur et le rôle
4. Crée un `UsernamePasswordAuthenticationToken`
5. Définit l'authentification dans le `SecurityContext`

**Exceptions gérées**:
- Token absent → 401 Unauthorized
- Token invalide → 401 Unauthorized
- Token expiré → 401 Unauthorized

### SecurityConfig

Configuration principale de Spring Security.

**Responsabilités**:
- Configuration des règles d'accès par endpoint
- Configuration du filtre JWT
- Gestion de CORS
- Configuration du gestionnaire d'authentification
- Gestion des exceptions de sécurité

**Règles d'accès**:

**Endpoints publics** (sans authentification):
```java
POST /api/auth/register
POST /api/auth/login
POST /api/auth/forgot-password
POST /api/auth/reset-password
GET /api/geo/**
POST /api/support
```

**Endpoints utilisateurs** (authentification requise):
```java
GET /api/addresses/**
POST /api/addresses/**
PUT /api/addresses/**
DELETE /api/addresses/**
GET /api/auth/me
POST /api/auth/logout
```

**Endpoints administrateurs** (rôle ADMIN requis):
```java
GET /api/admin/**
DELETE /api/admin/**
PATCH /api/admin/**
```

**Configuration CORS**:
- Origines autorisées: Configurable via `spring.cors.allowed-origins`
- Méthodes autorisées: GET, POST, PUT, DELETE, PATCH, OPTIONS
- En-têtes autorisés: Authorization, Content-Type, etc.

## 🔐 Flux d'authentification

### Inscription

```
Client → POST /api/auth/register
       → AuthService.register()
       → UserRepository.save()
       → JwtService.generateToken()
       → Retour: {user, token}
```

### Connexion

```
Client → POST /api/auth/login
       → AuthService.login()
       → UserRepository.findByEmail()
       → PasswordEncoder.matches()
       → JwtService.generateToken()
       → Retour: {user, token}
```

### Requête authentifiée

```
Client → Requête avec Authorization: Bearer {token}
       → JwtAuthenticationFilter
       → JwtService.extractUserId()
       → SecurityContext.setAuthentication()
       → Controller
```

## 🧪 Tests

Les tests du module sécurité se trouvent dans `src/test/java/com/example/findme_api/security/`:

- `JwtServiceTest.java` - 12 tests couvrant:
  - Génération de tokens
  - Extraction des claims
  - Validation des tokens
  - Gestion de l'expiration
  - Extraction de l'ID utilisateur, email et rôle

## 📝 Conventions

- **Nommage**: `Jwt{Component}` pour les composants JWT
- **Annotations**: `@Service` pour les services, `@Component` pour les filtres
- **Configuration**: `@Configuration` pour la classe de configuration
- **Sécurité**: Utilisation des annotations Spring Security standard

## 🔧 Configuration

### Application Properties

```properties
# JWT Configuration
spring.jwt.secret=CHANGE_ME_IN_PRODUCTION_USE_STRONG_SECRET
spring.jwt.expiration=86400000

# CORS Configuration
spring.cors.allowed-origins=http://localhost:3000,http://localhost:3001
```

### Variables d'environnement

```env
JWT_SECRET=your-secret-key-minimum-256-bits
JWT_EXPIRATION=86400000
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001
```

## 🛡️ Bonnes pratiques de sécurité

### Production

- **Secret JWT**: Utiliser une clé secrète forte (minimum 256 bits)
- **Expiration**: Garder une expiration raisonnable (24h maximum)
- **HTTPS**: Toujours utiliser HTTPS en production
- **Secret Management**: Utiliser un gestionnaire de secrets (Vault, AWS Secrets Manager)

### Développement

- **Secret de test**: Utiliser des secrets différents pour les tests
- **Expiration courte**: Utiliser des expirations courtes pour les tests
- **Logs**: Ne jamais logger les tokens JWT

## 🔍 Débogage

### Vérifier l'authentification

```java
SecurityContext context = SecurityContextHolder.getContext();
Authentication auth = context.getAuthentication();
String userId = (String) auth.getPrincipal();
String role = auth.getAuthorities().iterator().next().getAuthority();
```

### Tester un token JWT

```java
String token = jwtService.generateToken("user123", "test@example.com", "USER");
boolean isValid = jwtService.isTokenValid(token, "test@example.com");
String userId = jwtService.extractUserId(token);
```

## 🎯 Architecture

```
Request → JwtAuthenticationFilter
         ↓
      JwtService (validation)
         ↓
   SecurityContext (authentification)
         ↓
      Controller (autorisation)
         ↓
      Response
```

## 📚 Dépendances

- **Spring Security**: Framework de sécurité Spring
- **JJWT (io.jsonwebtoken)**: Bibliothèque pour la gestion des tokens JWT
- **Spring Boot Starter Security**: Intégration Spring Security avec Spring Boot

## 🔗 Intégration

Le module sécurité s'intègre avec:
- **Controllers**: Via le filtre JWT et les annotations `@PreAuthorize`
- **Services**: Via le `SecurityContext` pour obtenir l'utilisateur connecté
- **Repositories**: Via les filtres de sécurité au niveau des requêtes

## ⚠️ Points d'attention

1. **Secret JWT**: Ne jamais commettre le secret JWT dans le code source
2. **Token expiration**: Gérer le rafraîchissement des tokens expirés
3. **Logout**: Le logout côté serveur est limité (JWT stateless)
4. **Token revocation**: Implémenter un système de blacklist si nécessaire
5. **CORS**: Configurer correctement CORS pour les origines autorisées

## 🔄 Évolutions futures

- **Refresh Tokens**: Implémenter des tokens de rafraîchissement
- **OAuth2**: Intégration avec des fournisseurs OAuth2 (Google, Facebook)
- **2FA**: Ajouter l'authentification à deux facteurs
- **Rate Limiting**: Limiter les tentatives de connexion
- **Token Blacklist**: Système de révocation de tokens
