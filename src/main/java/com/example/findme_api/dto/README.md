# Module DTO (Data Transfer Objects)

Ce module contient tous les objets de transfert de données (DTO) de l'application FindMe GeoLink Africa. Les DTOs servent d'interface entre les contrôleurs et les services, isolant les entités de la base de données de l'API exposée.

## 📁 Structure

```
dto/
├── address/          # DTOs pour les opérations d'adresses
├── admin/            # DTOs pour les opérations administrateur
├── auth/             # DTOs pour l'authentification
├── geo/              # DTOs pour les données géographiques
└── support/          # DTOs pour le support client
```

## 🔧 DTOs par Module

### Module `address`

DTOs pour la gestion des adresses utilisateur.

#### CreateAddressRequest
**Utilisation**: Création d'une nouvelle adresse

**Champs**:
```java
String label                           // Libellé de l'adresse (optionnel)
String country                         // Pays (requis)
String city                            // Ville (requis)
String district                        // Quartier (requis)
String street                          // Rue (requis)
String houseNumber                     // Numéro de maison (requis)
String postalCode                      // Code postal (optionnel)
GpsCoordinates gps                    // Coordonnées GPS (requis)
String photo                           // URL de la photo (requis)
```

**Validation**:
- `@NotBlank` sur country, city, district, street, houseNumber, gps, photo
- `@DecimalMin` et `@DecimalMax` sur latitude (-90 à 90) et longitude (-180 à 180)

#### UpdateAddressRequest
**Utilisation**: Modification d'une adresse existante

**Champs**: Tous les champs sont optionnels pour permettre les mises à jour partielles

#### DraftAddressRequest
**Utilisation**: Sauvegarde d'un brouillon d'adresse

**Champs**: Tous les champs sont optionnels

#### AddressResponse
**Utilisation**: Réponse avec les détails d'une adresse

**Champs**:
```java
String id
String userId
String userName
String label
String country
String city
String district
String street
String houseNumber
String postalCode
GpsCoordinates gps
String photo
String status
LocalDateTime createdAt
LocalDateTime updatedAt
```

#### AddressListResponse
**Utilisation**: Liste des adresses d'un utilisateur

**Champs**:
```java
int total                              // Nombre total d'adresses
int remaining                          // Nombre d'adresses restantes (max 4)
List<AddressResponse> addresses
```

#### DraftResponse
**Utilisation**: Réponse après sauvegarde d'un brouillon

**Champs**:
```java
String draftId
LocalDateTime savedAt
```

#### PdfExportResponse
**Utilisation**: Réponse après génération de PDF

**Champs**:
```java
String downloadUrl
LocalDateTime expiresAt
```

### Module `admin`

DTOs pour les opérations administrateur.

#### UpdateSupportStatusRequest
**Utilisation**: Mise à jour du statut d'un message de support

**Champs**:
```java
SupportStatus status                    // PENDING ou RESOLVED (requis)
```

#### AdminUserListResponse
**Utilisation**: Liste des utilisateurs pour l'admin

**Champs**:
```java
PaginationResponse pagination
List<UserResponse> users
```

#### AdminAddressListResponse
**Utilisation**: Liste des adresses pour l'admin

**Champs**:
```java
PaginationResponse pagination
List<AddressResponse> addresses
```

#### AdminSupportListResponse
**Utilisation**: Liste des messages de support pour l'admin

**Champs**:
```java
PaginationResponse pagination
List<SupportMessageResponse> messages
```

#### DashboardStatsResponse
**Utilisation**: Statistiques du dashboard admin

**Champs**:
```java
Stats stats
List<TopCity> topCities
List<CoverageByRegion> coverageByRegion
List<RecentActivity> recentActivity
```

#### PaginationResponse
**Utilisation**: Informations de pagination

**Champs**:
```java
int page
int limit
long total
int totalPages
```

#### SupportMessageResponse
**Utilisation**: Détails d'un message de support

**Champs**:
```java
String id
String name
String email
String message
String status
LocalDateTime createdAt
LocalDateTime resolvedAt
```

### Module `auth`

DTOs pour l'authentification et la gestion utilisateur.

#### RegisterRequest
**Utilisation**: Inscription d'un nouvel utilisateur

**Champs**:
```java
String name                             // Nom complet (requis)
String email                            // Email (requis, unique)
String password                         // Mot de passe (requis, validation complexe)
```

**Validation**:
- `@NotBlank` sur name, email, password
- `@Email` sur email
- Validation personnalisée sur password (min 8 caractères, 1 majuscule, 1 chiffre)

#### LoginRequest
**Utilisation**: Connexion utilisateur

**Champs**:
```java
String email                            // Email (requis)
String password                         // Mot de passe (requis)
```

#### AuthResponse
**Utilisation**: Réponse après inscription ou connexion

**Champs**:
```java
UserResponse user
String token                             // Token JWT
```

#### UserResponse
**Utilisation**: Informations utilisateur

**Champs**:
```java
String id
String name
String email
Role role
int addressCount
String country
String city
LocalDateTime createdAt
LocalDateTime lastLoginAt
```

#### ForgotPasswordRequest
**Utilisation**: Demande de réinitialisation de mot de passe

**Champs**:
```java
String email                            // Email de l'utilisateur (requis)
```

#### ResetPasswordRequest
**Utilisation**: Réinitialisation du mot de passe

**Champs**:
```java
String token                            // Token de réinitialisation (requis)
String password                         // Nouveau mot de passe (requis)
```

### Module `geo`

DTOs pour les données géographiques.

#### CountryResponse
**Utilisation**: Liste des pays disponibles

**Champs**:
```java
List<Country> countries
```

#### Country
**Champs**:
```java
String code                             // Code ISO (ex: CM)
String name                             // Nom du pays
String flag                             // Emoji du drapeau
String phonePrefix                      // Indicatif téléphonique
```

#### CityResponse
**Utilisation**: Liste des villes par pays

**Champs**:
```java
String country
String countryCode
List<City> cities
```

#### City
**Champs**:
```java
String id
String name
String region
GpsCoordinates gps
List<String> districts
```

#### ReverseGeocodingResponse
**Utilisation**: Résultat du reverse geocoding

**Champs**:
```java
String country
String countryCode
String city
String region
String district
String street
String postalCode
GpsCoordinates gps
```

### Module `support`

DTOs pour le support client.

#### SupportRequest
**Utilisation**: Envoi d'un message de support

**Champs**:
```java
String name                             // Nom de l'utilisateur (requis)
String email                            // Email (requis)
String message                          // Message (requis)
```

**Validation**:
- `@NotBlank` sur name, email, message
- `@Email` sur email

#### SupportResponse
**Utilisation**: Réponse après envoi du message

**Champs**:
```java
String ticketId                         // ID du ticket de support
LocalDateTime createdAt
```

## 📝 Conventions

### Nommage
- **Requests**: `{Action}{Resource}Request`
- **Responses**: `{Resource}Response`
- **Nested classes**: Classes statiques pour les structures complexes

### Annotations
- **Validation**: Utilisation de Bean Validation (Jakarta)
- **Builder**: Utilisation de Lombok `@Builder` pour la construction
- **DTOs**: Utilisation de Lombok `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`

### Validation
```java
@NotBlank(message = "Le champ est obligatoire")
@Email(message = "Email invalide")
@Min(value = 1, message = "La valeur doit être positive")
@Size(min = 8, message = "Minimum 8 caractères")
```

## 🎯 Avantages des DTOs

1. **Isolation**: Séparation entre les entités de base de données et l'API
2. **Validation**: Validation centralisée des données d'entrée
3. **Sécurité**: Exposition contrôlée des données (pas de champs sensibles)
4. **Flexibilité**: Possibilité de modifier l'API sans impacter la base de données
5. **Performance**: Inclusion sélective des champs nécessaires
6. **Documentation**: Structure claire de l'API via les DTOs

## 🔗 Mapping

### Entité → DTO
Les services contiennent des méthodes de mapping privées:

```java
private AddressResponse mapToAddressResponse(Address address) {
    return AddressResponse.builder()
            .id(address.getId())
            .userId(address.getUser().getId())
            .label(address.getLabel())
            // ... autres champs
            .build();
}
```

### DTO → Entité
Les services créent des entités à partir des DTOs:

```java
Address address = Address.builder()
        .id(UUID.randomUUID().toString())
        .user(user)
        .label(request.getLabel())
        // ... autres champs
        .build();
```

## 🧪 Tests

Les DTOs sont testés indirectement via:
- **Tests des contrôleurs**: Validation des requêtes/réponses
- **Tests des services**: Mapping entre DTOs et entités

## 📚 Dépendances

- **Lombok**: Réduction de code boilerplate
- **Jakarta Bean Validation**: Validation des DTOs
- **Jackson**: Sérialisation/désérialisation JSON

## 🔗 Intégration

Les DTOs s'intègrent avec:
- **Controllers**: Réception des requêtes et envoi des réponses
- **Services**: Mapping et traitement des données
- **Validation**: Validation automatique via Spring Boot

## ⚠️ Points d'attention

1. **Validation**: Toujours valider les DTOs d'entrée
2. **Mapping**: Maintenir la cohérence entre DTOs et entités
3. **Documentation**: Garder les DTOs documentés pour Swagger
4. **Performance**: Éviter les DTOs trop volumineux
5. **Sécurité**: Ne jamais exposer de champs sensibles dans les DTOs de réponse

## 🔄 Évolutions futures

- **MapStruct**: Utilisation de MapStruct pour le mapping automatique
- **Validation Groups**: Groupes de validation pour différents scénarios
- **DTO Versioning**: Gestion des versions de l'API
- **GraphQL**: Intégration de GraphQL pour des requêtes plus flexibles
