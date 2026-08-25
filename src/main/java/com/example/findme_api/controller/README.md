# Module Controllers

Ce module contient tous les contrôleurs REST de l'API FindMe GeoLink Africa. Les contrôleurs sont les points d'entrée HTTP qui gèrent les requêtes des clients.

## 📁 Structure

```
controller/
├── AddressController.java      # Gestion des adresses utilisateur
├── AdminController.java        # Fonctionnalités administrateur
├── AuthController.java        # Authentification et gestion utilisateur
├── GeoController.java          # Géolocalisation et données géographiques
├── SupportController.java      # Support client
└── ApiResponse.java            # Classe de réponse standardisée
```

## 🔗 Contrôleurs

### AddressController

**Endpoint de base**: `/api/addresses`

Gère toutes les opérations liées aux adresses des utilisateurs:

- **GET** `/api/addresses` - Liste des adresses de l'utilisateur connecté
- **GET** `/api/addresses/{id}` - Détails d'une adresse spécifique
- **POST** `/api/addresses` - Créer une nouvelle adresse
- **PUT** `/api/addresses/{id}` - Modifier une adresse existante
- **DELETE** `/api/addresses/{id}` - Supprimer une adresse
- **POST** `/api/addresses/draft` - Sauvegarder un brouillon d'adresse
- **GET** `/api/addresses/{id}/export/pdf` - Exporter une adresse en PDF

**Sécurité**: Toutes les routes nécessitent un token JWT valide dans l'en-tête `Authorization`.

**Limites**: Maximum 4 adresses par utilisateur.

### AdminController

**Endpoint de base**: `/api/admin`

Fonctionnalités réservées aux administrateurs:

- **GET** `/api/admin/users` - Liste des utilisateurs (avec pagination et filtres)
- **GET** `/api/admin/users/{id}` - Détails d'un utilisateur
- **DELETE** `/api/admin/users/{id}` - Supprimer un utilisateur
- **GET** `/api/admin/addresses` - Liste de toutes les adresses (avec filtres)
- **DELETE** `/api/admin/addresses/{id}` - Supprimer une adresse
- **GET** `/api/admin/support` - Messages de support (avec filtres)
- **PATCH** `/api/admin/support/{id}` - Mettre à jour le statut d'un message
- **GET** `/api/admin/stats` - Statistiques du dashboard

**Sécurité**: Nécessite le rôle `ADMIN`.

### AuthController

**Endpoint de base**: `/api/auth`

Gestion de l'authentification et des comptes utilisateurs:

- **POST** `/api/auth/register` - Inscription d'un nouvel utilisateur
- **POST** `/api/auth/login` - Connexion utilisateur
- **POST** `/api/auth/logout` - Déconnexion
- **GET** `/api/auth/me` - Profil de l'utilisateur connecté
- **POST** `/api/auth/forgot-password` - Demande de réinitialisation de mot de passe
- **POST** `/api/auth/reset-password` - Réinitialisation du mot de passe

**Sécurité**: Les endpoints d'inscription et de connexion sont publics. Les autres nécessitent une authentification.

### GeoController

**Endpoint de base**: `/api/geo`

Données géographiques et géolocalisation:

- **GET** `/api/geo/countries` - Liste des pays disponibles
- **GET** `/api/geo/cities` - Liste des villes par pays
- **GET** `/api/geo/reverse` - Reverse geocoding (coordonnées → adresse)

**Sécurité**: Tous les endpoints sont publics.

**Données**: Actuellement focalisé sur le Cameroun avec 10 villes principales.

### SupportController

**Endpoint de base**: `/api/support`

Support client:

- **POST** `/api/support` - Envoyer un message de support

**Sécurité**: Endpoint public.

## 📦 ApiResponse

Classe standardisée pour toutes les réponses API:

```java
{
  "success": boolean,
  "message": String (optionnel),
  "data": Object (optionnel),
  "error": {
    "code": String,
    "message": String,
    "fields": Map<String, String> (optionnel)
  }
}
```

## 🔐 Sécurité

- **JWT**: Utilisation de tokens JWT pour l'authentification
- **Authorization**: En-tête `Authorization: Bearer {token}`
- **Rôles**: `USER` (utilisateur standard) et `ADMIN` (administrateur)
- **Validation**: Validation automatique des requêtes via Bean Validation

## 🧪 Tests

Les tests des contrôleurs se trouvent dans `src/test/java/com/example/findme_api/controller/`:

- `AddressControllerTest.java`
- `AdminControllerTest.java`
- `AuthControllerTest.java`
- `GeoControllerTest.java`
- `SupportControllerTest.java`

## 📝 Conventions

- **Nommage**: `{Resource}Controller`
- **Base URL**: `/api/{resource}`
- **HTTP Methods**: Utilisation appropriée de GET, POST, PUT, DELETE, PATCH
- **Status Codes**:
  - `200 OK` - Opération réussie
  - `201 Created` - Ressource créée
  - `400 Bad Request` - Requête invalide
  - `401 Unauthorized` - Non authentifié
  - `403 Forbidden` - Pas les droits
  - `404 Not Found` - Ressource introuvable
  - `422 Unprocessable Entity` - Erreur de validation
  - `500 Internal Server Error` - Erreur serveur

## 🔗 Dépendances

Les contrôleurs dépendent de:
- **Services**: Logique métier
- **DTOs**: Objets de transfert de données
- **JwtService**: Validation des tokens
- **Validation**: Bean Validation (Jakarta)
