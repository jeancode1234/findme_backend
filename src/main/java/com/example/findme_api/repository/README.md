# Module Repositories

Ce module contient tous les repositories JPA de l'application FindMe GeoLink Africa. Les repositories fournissent l'interface d'accès aux données de la base de données en utilisant Spring Data JPA.

## 📁 Structure

```
repository/
├── AddressRepository.java           # Accès aux données des adresses
├── DraftAddressRepository.java      # Accès aux données des brouillons
├── PasswordResetTokenRepository.java # Accès aux tokens de réinitialisation
├── SupportMessageRepository.java   # Accès aux messages de support
└── UserRepository.java             # Accès aux données des utilisateurs
```

## 🔧 Repositories

### AddressRepository

Gère l'accès aux données des adresses utilisateur.

**Héritage**: `JpaRepository<Address, String>`

**Méthodes personnalisées**:
```java
List<Address> findByUserIdOrderByCreatedAtDesc(String userId)
Optional<Address> findByIdAndUserId(String id, String userId)
long countByUserId(String userId)
Page<Address> searchAddresses(String city, String district, String country, Pageable pageable)
long countByCity(String city)
long countNewAddressesSince(LocalDateTime startDate)
```

**Requêtes complexes**:
- `searchAddresses`: Recherche avec filtres optionnels (ville, quartier, pays) et pagination
- `countNewAddressesSince: Compte les adresses créées depuis une date donnée

**Relations**:
- Relation `@ManyToOne` avec `User`
- Index sur `userId` pour optimiser les recherches par utilisateur

### DraftAddressRepository

Gère l'accès aux données des brouillons d'adresses.

**Héritage**: `JpaRepository<DraftAddress, String>`

**Fonctionnalités**:
- CRUD standard via JpaRepository
- Stockage temporaire des adresses non finalisées
- Nettoyage automatique possible (non implémenté)

**Utilisation**:
- Sauvegarde des brouillons pendant la création d'adresse
- Récupération pour finalisation ultérieure

### PasswordResetTokenRepository

Gère l'accès aux tokens de réinitialisation de mot de passe.

**Héritage**: `JpaRepository<PasswordResetToken, String>`

**Méthodes personnalisées**:
```java
Optional<PasswordResetToken> findByToken(String token)
```

**Structure du token**:
- `id`: Identifiant unique
- `token`: Token de réinitialisation (UUID)
- `user`: Utilisateur associé
- `expiresAt`: Date d'expiration (1 heure)
- `usedAt`: Date d'utilisation (null si non utilisé)

**Règles de validation**:
- Le token ne peut être utilisé qu'une seule fois
- Le token expire après 1 heure
- Un utilisateur peut avoir plusieurs tokens valides

### SupportMessageRepository

Gère l'accès aux messages de support client.

**Héritage**: `JpaRepository<SupportMessage, String>`

**Méthodes personnalisées**:
```java
Page<SupportMessage> findByStatus(SupportStatus status, Pageable pageable)
long countByStatus(SupportStatus status)
long countSince(LocalDateTime startDate)
```

**Fonctionnalités**:
- Filtrage par statut (PENDING, RESOLVED)
- Pagination pour l'interface admin
- Statistiques pour le dashboard

**Statuts disponibles**:
- `PENDING`: Message en attente de traitement
- `RESOLVED`: Message traité

### UserRepository

Gère l'accès aux données des utilisateurs.

**Héritage**: `JpaRepository<User, String>`

**Méthodes personnalisées**:
```java
Optional<User> findByEmail(String email)
boolean existsByEmail(String email)
Page<User> searchUsers(String search, String city, String country, Pageable pageable)
long countByRole(Role role)
long countNewUsersSince(LocalDateTime startDate)
```

**Requêtes complexes**:
- `searchUsers`: Recherche avec filtres optionnels (nom, email, ville, pays) et pagination
- `countByRole`: Compte les utilisateurs par rôle
- `countNewUsersSince`: Compte les utilisateurs inscrits depuis une date donnée

**Index**:
- Index unique sur `email`
- Index sur `role` pour optimiser les statistiques

## 📊 Schéma de la base de données

### Tables principales

**users**
```
id (PK, VARCHAR)
name (VARCHAR)
email (VARCHAR, UNIQUE)
password (VARCHAR)
role (ENUM: USER, ADMIN)
status (ENUM: ACTIVE, INACTIVE)
country (VARCHAR)
city (VARCHAR)
created_at (TIMESTAMP)
updated_at (TIMESTAMP)
last_login_at (TIMESTAMP)
```

**addresses**
```
id (PK, VARCHAR)
user_id (FK → users.id)
label (VARCHAR)
country (VARCHAR)
city (VARCHAR)
district (VARCHAR)
street (VARCHAR)
house_number (VARCHAR)
postal_code (VARCHAR)
gps_latitude (DECIMAL)
gps_longitude (DECIMAL)
photo (VARCHAR)
status (ENUM: ACTIVE, INACTIVE)
created_at (TIMESTAMP)
updated_at (TIMESTAMP)
```

**draft_addresses**
```
id (PK, VARCHAR)
user_id (FK → users.id)
label (VARCHAR)
country (VARCHAR)
city (VARCHAR)
district (VARCHAR)
street (VARCHAR)
house_number (VARCHAR)
postal_code (VARCHAR)
gps_latitude (DECIMAL)
gps_longitude (DECIMAL)
photo (VARCHAR)
saved_at (TIMESTAMP)
```

**password_reset_tokens**
```
id (PK, VARCHAR)
user_id (FK → users.id)
token (VARCHAR)
expires_at (TIMESTAMP)
used_at (TIMESTAMP)
```

**support_messages**
```
id (PK, VARCHAR)
name (VARCHAR)
email (VARCHAR)
message (TEXT)
status (ENUM: PENDING, RESOLVED)
created_at (TIMESTAMP)
resolved_at (TIMESTAMP)
```

## 🔗 Relations

```
User (1) ←→ (N) Address
User (1) ←→ (N) DraftAddress
User (1) ←→ (N) PasswordResetToken
```

## 🧪 Tests

Les tests des repositories se trouvent dans `src/test/java/com/example/findme_api/repository/`:

- `AddressRepositoryTest.java` - Tests des requêtes d'adresses
- `UserRepositoryTest.java` - Tests des requêtes utilisateurs
- `SupportMessageRepositoryTest.java` - Tests des messages de support

**Note**: Les tests d'intégration nécessitent une base de données configurée (H2 ou MySQL).

## 📝 Conventions

- **Nommage**: `{Entity}Repository`
- **Héritage**: Tous étendent `JpaRepository<Entity, ID>`
- **Annotations**: `@Repository` pour l'injection Spring
- **Requêtes**: Utilisation des méthodes dérivées de Spring Data JPA
- **Requêtes complexes**: Utilisation de `@Query` avec JPQL

## 🔍 Requêtes personnalisées

### Exemple de requête complexe

```java
@Query("SELECT a FROM Address a WHERE " +
       "(:city IS NULL OR a.city = :city) AND " +
       "(:district IS NULL OR a.district = :district) AND " +
       "(:country IS NULL OR a.country = :country)")
Page<Address> searchAddresses(@Param("city") String city,
                              @Param("district") String district,
                              @Param("country") String country,
                              Pageable pageable);
```

Cette requête permet de rechercher des adresses avec des filtres optionnels.

## 🎯 Pagination

Les repositories supportent la pagination via l'interface `Pageable`:

```java
Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
Page<Address> page = addressRepository.findAll(pageable);
```

**Propriétés de la page**:
- `page`: Numéro de page (0-based)
- `limit`: Nombre d'éléments par page
- `sort`: Tri des résultats

## 📈 Statistiques

Plusieurs repositories fournissent des méthodes de comptage pour les statistiques:

- `countByUserId` - Nombre d'adresses par utilisateur
- `countByRole` - Nombre d'utilisateurs par rôle
- `countByStatus` - Nombre de messages par statut
- `countNewAddressesSince` - Adresses créées depuis une date
- `countNewUsersSince` - Utilisateurs inscrits depuis une date

## 🔧 Configuration

### Application Properties

```properties
# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# Flyway (migrations)
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

### Test Configuration

```properties
# H2 Database for testing
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.flyway.enabled=false
```

## 🎯 Architecture

```
Service → Repository → Database
           ↓
        JPA/Hibernate
           ↓
        SQL Queries
```

Les repositories sont la couche d'accès aux données, fournissant une interface orientée objet pour interagir avec la base de données relationnelle.
