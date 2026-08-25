# FindMe GeoLink Africa API

REST API complète pour FindMe/GeoLink Africa - Service de gestion des adresses et géolocalisation, implémentée avec Spring Boot.

## 📋 Table des matières

- [Technologies](#technologies)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Configuration](#configuration)
- [Docker](#docker)
- [API Endpoints](#api-endpoints)
- [Tests](#tests)
- [Swagger Documentation](#swagger-documentation)
- [Postman Collection](#postman-collection)

## 🛠 Technologies

- **Java 21** - LTS
- **Spring Boot 3.3.5**
- **Spring Data JPA** - ORM
- **Spring Security** - Sécurité avec JWT
- **Flyway** - Migrations de base de données
- **MySQL 8** - Base de données
- **Docker & Docker Compose** - Conteneurisation
- **Lombok** - Réduction de code boilerplate
- **Bean Validation** - Validation des données
- **SpringDoc OpenAPI** - Documentation Swagger
- **iText** - Génération de PDF
- **Testcontainers** - Tests d'intégration
- **JUnit 5 & Mockito** - Tests unitaires

## 📦 Prérequis

- Java 21 ou supérieur
- Maven 3.8+
- Docker & Docker Compose
- MySQL 8 (si vous n'utilisez pas Docker)

## 🚀 Installation

### 1. Cloner le projet

```bash
git clone <repository-url>
cd findme-api
```

### 2. Configuration des variables d'environnement

Copiez le fichier `.env.example` et renommez-le en `.env`:

```bash
cp .env.example .env
```

Modifiez les variables selon vos besoins:

```env
# Database Configuration
DB_HOST=mysql
DB_PORT=3306
DB_NAME=findme
DB_USERNAME=findme
DB_PASSWORD=findme_password
DB_ROOT_PASSWORD=root_password

# JWT Configuration
JWT_SECRET=CHANGE_ME_IN_PRODUCTION_USE_STRONG_SECRET
JWT_EXPIRATION=86400000

# Application Configuration
APP_PORT=8080
SPRING_PROFILE=prod

# CORS Configuration
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001
```

### 3. Lancer avec Docker Compose

```bash
docker compose up -d --build
```

Cela va:
- Construire et démarrer le conteneur MySQL
- Construire et démarrer l'application Spring Boot
- Exécuter les migrations Flyway automatiquement

### 4. Vérifier le statut

```bash
docker compose ps
docker compose logs -f findme-api
```

## 🔧 Configuration

### Profiles

- **dev**: Développement avec `ddl-auto=update` et logs détaillés
- **prod**: Production avec `ddl-auto=validate` et logs minimisés

### Ports par défaut

- **API**: 8080
- **MySQL**: 3306

### Endpoints de monitoring

- **Health Check**: `http://localhost:8080/actuator/health`
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## 📡 API Endpoints

### Authentification

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| POST | `/api/auth/register` | Inscription utilisateur | Non |
| POST | `/api/auth/login` | Connexion utilisateur | Non |
| POST | `/api/auth/logout` | Déconnexion | Oui |
| GET | `/api/auth/me` | Profil utilisateur | Oui |
| POST | `/api/auth/forgot-password` | Réinitialiser mot de passe (étape 1) | Non |
| POST | `/api/auth/reset-password` | Réinitialiser mot de passe (étape 2) | Non |

### Adresses

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| GET | `/api/addresses` | Liste des adresses utilisateur | Oui |
| POST | `/api/addresses` | Créer une adresse | Oui |
| GET | `/api/addresses/{id}` | Détails d'une adresse | Oui |
| PUT | `/api/addresses/{id}` | Modifier une adresse | Oui |
| DELETE | `/api/addresses/{id}` | Supprimer une adresse | Oui |
| POST | `/api/addresses/draft` | Sauvegarder un brouillon | Oui |
| GET | `/api/addresses/{id}/export/pdf` | Exporter en PDF | Oui |

### Géolocalisation

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| GET | `/api/geo/countries` | Liste des pays | Non |
| GET | `/api/geo/cities` | Liste des villes | Non |
| GET | `/api/geo/reverse` | Reverse geocoding | Non |

### Support

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| POST | `/api/support` | Envoyer un message | Non |

### Administration

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| GET | `/api/admin/users` | Liste des utilisateurs | Admin |
| GET | `/api/admin/users/{id}` | Détails utilisateur | Admin |
| DELETE | `/api/admin/users/{id}` | Supprimer utilisateur | Admin |
| GET | `/api/admin/addresses` | Liste des adresses | Admin |
| DELETE | `/api/admin/addresses/{id}` | Supprimer adresse | Admin |
| GET | `/api/admin/support` | Messages de support | Admin |
| PATCH | `/api/admin/support/{id}` | Mettre à jour statut | Admin |
| GET | `/api/admin/stats` | Statistiques dashboard | Admin |

## 🧪 Tests

### Exécuter tous les tests

```bash
mvn clean test
```

### Exécuter les tests avec couverture

```bash
mvn clean test jacoco:report
```

### Tests d'intégration avec Testcontainers

Les tests d'intégration utilisent Testcontainers pour démarrer un conteneur MySQL temporaire.

## 📚 Swagger Documentation

Une fois l'application démarrée, accédez à:

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html

Pour tester les endpoints sécurisés:
1. Cliquez sur le bouton "Authorize"
2. Entrez votre token JWT avec le préfixe `Bearer `
3. Cliquez sur "Authorize"

## 📬 Postman Collection

Une collection Postman complète est fournie dans `postman/FindMe-API.postman_collection.json`.

### Importer dans Postman

1. Ouvrez Postman
2. Cliquez sur "Import"
3. Sélectionnez le fichier `postman/FindMe-API.postman_collection.json`
4. La collection sera importée avec les variables d'environnement

### Variables d'environnement

La collection utilise les variables suivantes:
- `baseUrl`: URL de base de l'API (http://localhost:8080)
- `authToken`: Token JWT utilisateur
- `adminToken`: Token JWT administrateur
- `userId`: ID utilisateur
- `addressId`: ID adresse

Ces variables sont automatiquement mises à jour lors de l'exécution des requêtes d'authentification.

## 🏗 Architecture

```
src/main/java/com/example/findme_api/
├── config/           # Configuration (Security, OpenAPI, Web)
├── controller/       # REST Controllers
├── dto/             # Data Transfer Objects
│   ├── admin/
│   ├── address/
│   ├── auth/
│   ├── geo/
│   └── support/
├── entity/          # JPA Entities
├── enums/           # Enumérations
├── exception/       # Gestion d'exceptions
├── repository/      # JPA Repositories
├── security/        # JWT & Security
└── service/         # Business Logic
```

## 🔒 Sécurité

- **JWT**: Tokens JWT pour l'authentification stateless
- **BCrypt**: Hashage des mots de passe
- **CORS**: Configuration CORS configurable
- **Roles**: Rôles USER et ADMIN pour l'autorisation

## 📝 Conventions de code

- Architecture: Controller → DTO → Service → Repository → Entity
- Validation: Bean Validation avec annotations Jakarta
- Exceptions: Gestion centralisée via GlobalExceptionHandler
- Réponses: Format JSON standardisé avec ApiResponse

## 🐛 Dépannage

### Erreur de connexion MySQL

Vérifiez que Docker Compose est en cours d'exécution:

```bash
docker compose ps
```

### Erreur de migration Flyway

Si les migrations échouent, réinitialisez la base de données:

```bash
docker compose down -v
docker compose up -d --build
```

### Tests échouent localement

Assurez-vous que MySQL est accessible ou utilisez Testcontainers pour les tests.

## 📄 License

MIT License

## 👥 Contact

- **Email**: contact@geolink.cm
- **Projet**: FindMe GeoLink Africa API
