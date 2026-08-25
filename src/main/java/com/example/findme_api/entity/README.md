# Module Entity

Ce module contient toutes les entités JPA de l'application FindMe GeoLink Africa. Les entités représentent les tables de la base de données et sont mappées via Hibernate/JPA.

## 📁 Structure

```
entity/
├── Address.java                # Entité adresse utilisateur
├── DraftAddress.java           # Entité brouillon d'adresse
├── PasswordResetToken.java     # Entité token de réinitialisation
├── SupportMessage.java         # Entité message de support
└── User.java                   # Entité utilisateur
```

## 🔧 Entités

### User

Représente un utilisateur de l'application.

**Table**: `users`

**Champs**:
```java
String id                          // ID unique (UUID, PK)
String name                        // Nom complet
String email                       // Email (unique)
String password                    // Mot de passe hashé
Role role                         // Rôle (USER, ADMIN)
UserStatus status                 // Statut (ACTIVE, INACTIVE)
String country                     // Pays de résidence
String city                        // Ville de résidence
LocalDateTime createdAt            // Date de création
LocalDateTime updatedAt            // Date de dernière mise à jour
LocalDateTime lastLoginAt          // Date de dernière connexion
```

**Relations**:
- `@OneToMany` avec `Address` (un utilisateur peut avoir plusieurs adresses)
- `@OneToMany` avec `DraftAddress` (un utilisateur peut avoir plusieurs brouillons)
- `@OneToMany` avec `PasswordResetToken` (un utilisateur peut avoir plusieurs tokens)

**Annotations JPA**:
- `@Entity` - Marque la classe comme entité JPA
- `@Table(name = "users")` - Spécifie le nom de la table
- `@Id` - Identifiant primaire
- `@Column(nullable = false, unique = true)` - Contraintes de colonne
- `@Enumerated(EnumType.STRING)` - Stockage des enums comme chaînes

**Index**:
- Index unique sur `email`
- Index sur `role` pour optimiser les requêtes

### Address

Représente une adresse utilisateur.

**Table**: `addresses`

**Champs**:
```java
String id                          // ID unique (UUID, PK)
User user                          // Utilisateur propriétaire (FK)
String label                       // Libellé de l'adresse
String country                     // Pays
String city                        // Ville
String district                    // Quartier
String street                      // Rue
String houseNumber                 // Numéro de maison
String postalCode                  // Code postal
BigDecimal gpsLatitude             // Latitude GPS
BigDecimal gpsLongitude            // Longitude GPS
String photo                       // URL de la photo
AddressStatus status              // Statut (ACTIVE, INACTIVE)
LocalDateTime createdAt            // Date de création
LocalDateTime updatedAt            // Date de dernière mise à jour
```

**Relations**:
- `@ManyToOne` avec `User` (une adresse appartient à un utilisateur)

**Annotations JPA**:
- `@ManyToOne(fetch = FetchType.LAZY)` - Chargement différé de l'utilisateur
- `@JoinColumn(name = "user_id", nullable = false)` - Clé étrangère
- `@PrePersist` - Hook avant la création (initialisation des timestamps)
- `@PreUpdate` - Hook avant la mise à jour (mise à jour du timestamp)

**Contraintes**:
- `user_id` ne peut pas être null
- `gpsLatitude` entre -90 et 90
- `gpsLongitude` entre -180 et 180

### DraftAddress

Représente un brouillon d'adresse non finalisé.

**Table**: `draft_addresses`

**Champs**:
```java
String id                          // ID unique (UUID, PK)
User user                          // Utilisateur propriétaire (FK)
String label                       // Libellé du brouillon
String country                     // Pays
String city                        // Ville
String district                    // Quartier
String street                      // Rue
String houseNumber                 // Numéro de maison
String postalCode                  // Code postal
BigDecimal gpsLatitude             // Latitude GPS
BigDecimal gpsLongitude            // Longitude GPS
String photo                       // URL de la photo
LocalDateTime savedAt              // Date de sauvegarde
```

**Relations**:
- `@ManyToOne` avec `User`

**Utilisation**: Stockage temporaire pendant la création d'adresse avant finalisation.

### PasswordResetToken

Représente un token de réinitialisation de mot de passe.

**Table**: `password_reset_tokens`

**Champs**:
```java
String id                          // ID unique (UUID, PK)
User user                          // Utilisateur associé (FK)
String token                       // Token de réinitialisation (UUID)
LocalDateTime expiresAt            // Date d'expiration (1 heure)
LocalDateTime usedAt              // Date d'utilisation (null si non utilisé)
```

**Relations**:
- `@ManyToOne` avec `User`

**Règles**:
- Le token expire après 1 heure
- Le token ne peut être utilisé qu'une seule fois
- Un utilisateur peut avoir plusieurs tokens valides

### SupportMessage

Représente un message de support client.

**Table**: `support_messages`

**Champs**:
```java
String id                          // ID unique (UUID, PK)
String name                        // Nom de l'utilisateur
String email                       // Email de l'utilisateur
String message                     // Message du support
SupportStatus status              // Statut (PENDING, RESOLVED)
LocalDateTime createdAt            // Date de création
LocalDateTime resolvedAt           // Date de résolution (null si non résolu)
```

**Statuts**:
- `PENDING`: Message en attente de traitement
- `RESOLVED`: Message traité

## 📊 Énumérations

### Role

Rôles utilisateur dans l'application.

```java
USER    // Utilisateur standard
ADMIN   // Administrateur
```

### UserStatus

Statuts possibles d'un utilisateur.

```java
ACTIVE      // Compte actif
INACTIVE    // Compte désactivé
```

### AddressStatus

Statuts possibles d'une adresse.

```java
ACTIVE      // Adresse active
INACTIVE    // Adresse inactive (supprimée)
```

### SupportStatus

Statuts possibles d'un message de support.

```java
PENDING     // Message en attente
RESOLVED    // Message résolu
```

## 📝 Conventions

### Nommage
- **Entités**: Nom singulier en PascalCase (ex: `User`, `Address`)
- **Tables**: Nom pluriel en snake_case (ex: `users`, `addresses`)
- **Colonnes**: snake_case (ex: `created_at`, `gps_latitude`)

### Annotations JPA
- `@Entity` - Marque la classe comme entité
- `@Table(name = "table_name")` - Spécifie le nom de la table
- `@Id` - Identifiant primaire
- `@GeneratedValue` - Génération automatique de l'ID (non utilisé, UUID manuel)
- `@Column` - Configuration de la colonne (nullable, unique, length)
- `@ManyToOne` / `@OneToMany` - Définition des relations
- `@JoinColumn` - Configuration de la clé étrangère
- `@Enumerated` - Stockage des enums

### Lombok
- `@Data` - Getters, setters, toString, equals, hashCode
- `@Builder` - Pattern builder pour la construction
- `@NoArgsConstructor` - Constructeur sans arguments
- `@AllArgsConstructor` - Constructeur avec tous les arguments
- `@EntityListeners(AuditingEntityListener.class)` - Audit automatique

## 🎯 Lifecycle Hooks

### @PrePersist
Exécuté avant la création de l'entité en base.

```java
@PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
}
```

### @PreUpdate
Exécuté avant la mise à jour de l'entité.

```java
@PreUpdate
protected void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```

## 🔗 Relations

### One-to-Many (User → Address)
```java
// Dans User
@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Address> addresses = new ArrayList<>();

// Dans Address
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;
```

### Many-to-One (Address → User)
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
private User user;
```

## 🧪 Tests

Les entités sont testées indirectement via:
- **Tests des repositories**: Persistance et requêtes
- **Tests des services**: Mapping et logique métier
- **Tests d'intégration**: Base de données complète

## 📚 Dépendances

- **Spring Data JPA**: ORM et persistance
- **Hibernate**: Implémentation JPA
- **Lombok**: Réduction de code boilerplate
- **Jakarta Persistence**: API JPA

## 🔗 Intégration

Les entités s'intègrent avec:
- **Repositories**: Accès aux données via JPA
- **Services**: Logique métier et manipulation des entités
- **DTOs**: Mapping pour les réponses API

## ⚠️ Points d'attention

1. **UUID**: Utilisation d'UUID pour les IDs (génération manuelle)
2. **Timestamps**: Gestion automatique via @PrePersist/@PreUpdate
3. **Relations**: Utilisation de FetchType.LAZY pour optimiser les performances
4. **Enums**: Stockage comme chaînes (EnumType.STRING)
5. **Cascade**: Utilisation prudente de CascadeType.ALL

## 🔄 Évolutions futures

- **Auditing**: Intégration de Spring Data JPA Auditing
- **Soft Delete**: Implémentation de la suppression logique
- **Versioning**: Ajout de @Version pour l'optimistic locking
- **Cache**: Intégration de Hibernate Second Level Cache
- **Validation**: Ajout de Bean Validation au niveau entité

## 📊 Schéma de la base de données

### Diagramme des relations

```
┌─────────────┐       ┌─────────────┐
│   users     │       │  addresses  │
├─────────────┤       ├─────────────┤
│ id (PK)     │◄──────│ id (PK)     │
│ name        │       │ user_id (FK)│
│ email       │       │ label       │
│ password    │       │ country     │
│ role        │       │ city        │
│ status      │       │ district    │
│ country     │       │ street      │
│ city        │       │ house_number│
│ created_at  │       │ postal_code │
│ updated_at  │       │ gps_latitude│
│ last_login  │       │ gps_longitude│
└─────────────┘       │ photo       │
                      │ status      │
                      │ created_at  │
                      │ updated_at  │
                      └─────────────┘

┌─────────────┐       ┌─────────────┐
│draft_address│       │password_res │
├─────────────┤       ├─────────────┤
│ id (PK)     │       │ id (PK)     │
│ user_id (FK)│       │ user_id (FK)│
│ label       │       │ token       │
│ country     │       │ expires_at  │
│ city        │       │ used_at     │
│ district    │       └─────────────┘
│ street      │
│ house_number│       ┌─────────────┐
│ postal_code │       │support_msg  │
│ gps_latitude│       ├─────────────┤
│ gps_longitude│      │ id (PK)     │
│ photo       │       │ name        │
│ saved_at    │       │ email       │
└─────────────┘       │ message     │
                      │ status      │
                      │ created_at  │
                      │ resolved_at │
                      └─────────────┘
```
