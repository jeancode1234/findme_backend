# Module Exception

Ce module contient toutes les exceptions personnalisées et le gestionnaire global d'exceptions de l'application FindMe GeoLink Africa. Il centralise la gestion des erreurs pour fournir des réponses d'erreur cohérentes et informatives aux clients de l'API.

## 📁 Structure

```
exception/
├── AddressLimitReachedException.java   # Exception limite d'adresses atteinte
├── EmailAlreadyExistsException.java    # Exception email déjà utilisé
├── ForbiddenException.java             # Exception accès refusé
├── GlobalExceptionHandler.java         # Gestionnaire global d'exceptions
├── InvalidCredentialsException.java   # Exception identifiants invalides
└── ResourceNotFoundException.java      # Exception ressource introuvable
```

## 🔧 Exceptions

### AddressLimitReachedException

Exception levée lorsqu'un utilisateur atteint la limite maximale d'adresses.

**Utilisation**: Création d'une nouvelle adresse

**Limite**: Maximum 4 adresses actives par utilisateur

**Message par défaut**: "Vous avez atteint la limite maximale de 4 adresses."

**Code HTTP**: 400 Bad Request

**Code erreur**: `ADDRESS_LIMIT_REACHED`

**Exemple d'utilisation**:
```java
if (addressRepository.countByUserId(userId) >= 4) {
    throw new AddressLimitReachedException();
}
```

### EmailAlreadyExistsException

Exception levée lorsqu'un utilisateur tente de s'inscrire avec un email déjà utilisé.

**Utilisation**: Inscription d'un nouvel utilisateur

**Message par défaut**: "Cet email est déjà utilisé."

**Code HTTP**: 409 Conflict

**Code erreur**: `EMAIL_ALREADY_EXISTS`

**Exemple d'utilisation**:
```java
if (userRepository.existsByEmail(request.getEmail())) {
    throw new EmailAlreadyExistsException();
}
```

### ForbiddenException

Exception levée lorsqu'un utilisateur tente d'accéder à une ressource sans les droits nécessaires.

**Utilisation**: Accès à une ressource protégée

**Message par défaut**: "Accès refusé."

**Code HTTP**: 403 Forbidden

**Code erreur**: `FORBIDDEN`

**Exemple d'utilisation**:
```java
if (!address.getUserId().equals(userId)) {
    throw new ForbiddenException();
}
```

### InvalidCredentialsException

Exception levée lorsque les identifiants de connexion sont invalides.

**Utilisation**: Connexion utilisateur, réinitialisation de mot de passe

**Message par défaut**: "Identifiants invalides."

**Code HTTP**: 401 Unauthorized

**Code erreur**: `INVALID_CREDENTIALS`

**Exemple d'utilisation**:
```java
if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
    throw new InvalidCredentialsException();
}
```

### ResourceNotFoundException

Exception levée lorsqu'une ressource demandée n'existe pas.

**Utilisation**: Accès à une ressource par ID

**Message par défaut**: "Ressource non trouvée."

**Code HTTP**: 404 Not Found

**Code erreur**: `RESOURCE_NOT_FOUND`

**Exemple d'utilisation**:
```java
return addressRepository.findByIdAndUserId(id, userId)
        .orElseThrow(() -> new ResourceNotFoundException());
```

## 🔧 GlobalExceptionHandler

Gestionnaire global d'exceptions qui capture toutes les exceptions de l'application et les transforme en réponses API cohérentes.

**Responsabilités**:
- Capture des exceptions personnalisées
- Capture des exceptions Spring (validation, sécurité)
- Capture des exceptions générales
- Transformation en réponses API standardisées
- Logging des erreurs

### Méthodes de gestion

#### Exceptions personnalisées

```java
@ExceptionHandler(AddressLimitReachedException.class)
public ResponseEntity<ApiResponse<Void>> handleAddressLimitReached(AddressLimitReachedException ex)

@ExceptionHandler(EmailAlreadyExistsException.class)
public ResponseEntity<ApiResponse<Void>> handleEmailAlreadyExists(EmailAlreadyExistsException ex)

@ExceptionHandler(ForbiddenException.class)
public ResponseEntity<ApiResponse<Void>> handleForbidden(ForbiddenException ex)

@ExceptionHandler(InvalidCredentialsException.class)
public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials(InvalidCredentialsException ex)

@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex)
```

#### Exceptions de validation

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex)
```

**Gestion**: Extraction des erreurs de validation Bean Validation et transformation en format API.

**Format de réponse**:
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Erreurs de validation",
    "fields": {
      "email": "Email invalide",
      "password": "Le mot de passe doit contenir au moins 8 caractères"
    }
  }
}
```

#### Exceptions de sécurité

```java
@ExceptionHandler(AccessDeniedException.class)
public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex)

@ExceptionHandler(AuthenticationException.class)
public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex)
```

#### Exceptions générales

```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex)
```

**Gestion**: Capture de toutes les exceptions non gérées pour éviter les erreurs 500 non documentées.

## 📦 ApiResponse

Structure de réponse standardisée pour les erreurs.

```java
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "Message d'erreur",
    "fields": {
      "fieldName": "Erreur spécifique au champ"
    }
  }
}
```

## 📝 Conventions

### Nommage des exceptions
- **Suffixe**: Toujours terminer par `Exception`
- **Clair**: Le nom doit indiquer clairement le problème
- **Spécifique**: Une exception par cas d'erreur spécifique

### Codes d'erreur
- **Format**: `UPPER_SNAKE_CASE`
- **Descriptif**: Le code doit être explicite
- **Unique**: Chaque exception a son propre code

### Messages d'erreur
- **Clair**: Le message doit être compréhensible
- **Français**: Messages en français pour les utilisateurs
- **Actionnable**: Le message doit indiquer comment résoudre le problème

### Codes HTTP
- **400 Bad Request**: Erreurs de validation, limites atteintes
- **401 Unauthorized**: Authentification requise, identifiants invalides
- **403 Forbidden**: Droits insuffisants
- **404 Not Found**: Ressource introuvable
- **409 Conflict**: Conflit de données (email déjà utilisé)
- **500 Internal Server Error**: Erreur serveur non gérée

## 🧪 Tests

Les exceptions sont testées indirectement via:
- **Tests des services**: Levée des exceptions dans les cas d'erreur
- **Tests des contrôleurs**: Vérification des codes HTTP et messages d'erreur

## 🎯 Flux de gestion des erreurs

```
Exception levée
        ↓
GlobalExceptionHandler
        ↓
Mapping du code HTTP
        ↓
Création de ApiResponse
        ↓
Logging de l'erreur
        ↓
Retour au client
```

## 🔗 Intégration

Les exceptions s'intègrent avec:
- **Services**: Levée des exceptions lors de la logique métier
- **Controllers**: Propagation des exceptions au gestionnaire global
- **GlobalExceptionHandler**: Capture et transformation des exceptions

## 📚 Dépendances

- **Spring Web**: Gestion des exceptions Spring
- **Jakarta Validation**: Exceptions de validation Bean Validation
- **Spring Security**: Exceptions de sécurité

## ⚠️ Points d'attention

1. **Logging**: Toujours logger les exceptions pour le débogage
2. **Messages**: Ne jamais exposer d'informations sensibles dans les messages
3. **Codes**: Maintenir la cohérence des codes d'erreur
4. **Tests**: Tester tous les scénarios d'erreur
5. **Documentation**: Documenter les exceptions dans les DTOs et Swagger

## 🔄 Évolutions futures

- **Internationalisation**: Support de plusieurs langues pour les messages
- **Error Codes**: Système de codes d'erreur plus structuré
- **Error Details**: Ajout de détails supplémentaires pour le débogage
- **Rate Limiting**: Exception pour les limites de taux
- **Custom Codes**: Support de codes d'erreur personnalisés par endpoint

## 📊 Mapping Exception → Code HTTP

| Exception | Code HTTP | Code Erreur |
|-----------|-----------|-------------|
| AddressLimitReachedException | 400 | ADDRESS_LIMIT_REACHED |
| EmailAlreadyExistsException | 409 | EMAIL_ALREADY_EXISTS |
| ForbiddenException | 403 | FORBIDDEN |
| InvalidCredentialsException | 401 | INVALID_CREDENTIALS |
| ResourceNotFoundException | 404 | RESOURCE_NOT_FOUND |
| MethodArgumentNotValidException | 422 | VALIDATION_ERROR |
| AccessDeniedException | 403 | ACCESS_DENIED |
| AuthenticationException | 401 | AUTHENTICATION_FAILED |
| Exception (générique) | 500 | INTERNAL_SERVER_ERROR |

## 🎯 Bonnes pratiques

### Levée d'exceptions

```java
// ✅ Bon - Exception spécifique
if (addressRepository.countByUserId(userId) >= 4) {
    throw new AddressLimitReachedException();
}

// ❌ Mauvais - Exception générique
if (addressRepository.countByUserId(userId) >= 4) {
    throw new RuntimeException("Too many addresses");
}
```

### Messages d'erreur

```java
// ✅ Bon - Message clair et actionnable
throw new EmailAlreadyExistsException();

// ❌ Mauvais - Message vague
throw new RuntimeException("Error");
```

### Logging

```java
// ✅ Bon - Logging avec contexte
log.error("Address limit reached for user: {}", userId);
throw new AddressLimitReachedException();

// ❌ Mauvais - Pas de logging
throw new AddressLimitReachedException();
```

## 🔍 Débogage

### Activer le logging des exceptions

```properties
logging.level.com.example.findme_api.exception=DEBUG
logging.level.org.springframework.web=DEBUG
```

### Vérifier les exceptions dans les logs

```bash
# Recherche des erreurs dans les logs
grep "ERROR" application.log
```

### Tester les exceptions

```java
@Test
void testAddressLimitReached() {
    when(addressRepository.countByUserId(anyString())).thenReturn(4L);
    
    assertThrows(AddressLimitReachedException.class, () -> 
            addressService.createAddress(request, userId));
}
```
