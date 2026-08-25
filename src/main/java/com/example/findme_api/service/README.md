# Module Services

Ce module contient toute la logique métier de l'application FindMe GeoLink Africa. Les services font le pont entre les contrôleurs et les repositories, en appliquant les règles métier et en orchestrant les opérations.

## 📁 Structure

```
service/
├── AddressService.java        # Gestion des adresses utilisateur
├── AdminService.java          # Fonctionnalités administrateur
├── AuthService.java          # Authentification et gestion utilisateur
├── FileStorageService.java   # Gestion des fichiers uploadés
├── GeoService.java           # Données géographiques
├── PdfExportService.java     # Génération de PDF
└── SupportService.java       # Support client
```

## 🔧 Services

### AddressService

Gestion complète des adresses utilisateur.

**Responsabilités**:
- Création, modification, suppression d'adresses
- Gestion des brouillons d'adresses
- Application de la limite de 4 adresses par utilisateur
- Mapping entre entités et DTOs

**Méthodes principales**:
```java
AddressListResponse getUserAddresses(String userId)
AddressResponse getAddressById(String id, String userId)
AddressResponse createAddress(CreateAddressRequest request, String userId)
AddressResponse updateAddress(String id, UpdateAddressRequest request, String userId)
void deleteAddress(String id, String userId)
String saveDraft(DraftAddressRequest request, String userId)
```

**Règles métier**:
- Maximum 4 adresses actives par utilisateur
- Vérification de l'appartenance de l'adresse à l'utilisateur
- Gestion automatique des timestamps

**Dépendances**:
- `AddressRepository` - Accès aux données
- `DraftAddressRepository` - Gestion des brouillons
- `UserRepository` - Validation des utilisateurs

### AdminService

Fonctionnalités réservées aux administrateurs.

**Responsabilités**:
- Gestion des utilisateurs (liste, détails, suppression)
- Gestion des adresses (liste, suppression)
- Gestion des messages de support
- Génération de statistiques du dashboard

**Méthodes principales**:
```java
AdminUserListResponse listUsers(Integer page, Integer limit, String search, String city, String region)
UserResponse getUserById(String id)
void deleteUser(String id)
AdminAddressListResponse listAddresses(Integer page, Integer limit, String city, String district, String region)
void deleteAddress(String id)
AdminSupportListResponse listSupportMessages(Integer page, Integer limit, String status)
SupportMessageResponse updateSupportStatus(String id, UpdateSupportStatusRequest request)
DashboardStatsResponse getDashboardStats()
```

**Fonctionnalités spéciales**:
- Pagination des résultats
- Filtres de recherche (par ville, région, statut)
- Statistiques en temps réel
- Données mockées pour le dashboard (top villes, couverture par région)

**Dépendances**:
- `UserRepository` - Gestion des utilisateurs
- `AddressRepository` - Gestion des adresses
- `SupportMessageRepository` - Gestion des messages de support

### AuthService

Gestion complète de l'authentification et des comptes utilisateurs.

**Responsabilités**:
- Inscription de nouveaux utilisateurs
- Connexion et validation des identifiants
- Gestion des tokens JWT
- Réinitialisation des mots de passe
- Récupération du profil utilisateur

**Méthodes principales**:
```java
AuthResponse register(RegisterRequest request)
AuthResponse login(LoginRequest request)
void forgotPassword(ForgotPasswordRequest request)
void resetPassword(ResetPasswordRequest request)
UserResponse getCurrentUser(String userId)
```

**Règles métier**:
- Vérification de l'unicité des emails
- Hashage des mots de passe avec BCrypt
- Génération de tokens JWT avec rôle et ID utilisateur
- Validation du statut du compte (ACTIVE)
- Gestion des tokens de réinitialisation avec expiration

**Dépendances**:
- `UserRepository` - Accès aux données utilisateur
- `PasswordEncoder` - Hashage des mots de passe
- `JwtService` - Génération des tokens
- `PasswordResetTokenRepository` - Gestion des tokens de réinitialisation

### FileStorageService

Gestion des fichiers uploadés par les utilisateurs.

**Responsabilités**:
- Validation des fichiers (type, taille, extension)
- Stockage des fichiers sur le serveur
- Génération de noms de fichiers uniques

**Méthodes principales**:
```java
String storeFile(MultipartFile file) throws IOException
```

**Règles de validation**:
- Taille maximale: 5MB
- Extensions autorisées: .jpg, .jpeg, .png, .gif
- Types MIME autorisés: image/jpeg, image/png, image/gif
- Génération de noms uniques avec UUID

**Configuration**:
- Répertoire de stockage configurable via `file.upload-dir`
- Création automatique du répertoire si inexistant

### GeoService

Fournit les données géographiques de l'application.

**Responsabilités**:
- Liste des pays disponibles
- Liste des villes avec leurs quartiers
- Reverse geocoding (coordonnées GPS → adresse)

**Méthodes principales**:
```java
CountryResponse getCountries()
CityResponse getCities()
ReverseGeocodingResponse reverseGeocode(BigDecimal lat, BigDecimal lng)
```

**Données disponibles**:
- **Pays**: Cameroun (avec code ISO, drapeau emoji, indicatif téléphonique)
- **Villes**: 10 villes camerounaises (Douala, Yaoundé, Bafoussam, Garoua, Bamenda, Bertoua, Ngaoundéré, Maroua, Kribi, Limbé)
- **Quartiers**: Liste des quartiers pour chaque ville
- **Coordonnées GPS**: Latitude et longitude pour chaque ville

**Note**: Les données sont actuellement statiques et focalisées sur le Cameroun.

### PdfExportService

Génération de fiches d'adresse au format PDF.

**Responsabilités**:
- Génération de PDF pour une adresse donnée
- Formatage professionnel des données
- Gestion des erreurs de génération

**Méthodes principales**:
```java
byte[] generateAddressPdf(String addressId, String userId) throws IOException
```

**Format du PDF**:
- Titre: "FICHE D'ADRESSE"
- Tableau avec les informations de l'adresse (label, pays, ville, quartier, rue, numéro, code postal, coordonnées GPS)
- Date de génération
- Police Helvetica (standard et bold)

**Dépendances**:
- `AddressRepository` - Récupération des données d'adresse
- iText 8 - Génération de PDF

### SupportService

Gestion des messages de support client.

**Responsabilités**:
- Création de tickets de support
- Attribution automatique du statut PENDING

**Méthodes principales**:
```java
SupportResponse createSupportMessage(SupportRequest request)
```

**Processus**:
1. Réception du message de support
2. Création d'un ticket avec ID unique
3. Attribution du statut PENDING par défaut
4. Enregistrement en base de données
5. Retour de l'ID du ticket et de la date de création

**Dépendances**:
- `SupportMessageRepository` - Stockage des messages

## 🧪 Tests

Les tests des services se trouvent dans `src/test/java/com/example/findme_api/service/`:

- `AddressServiceTest.java` - 8 tests
- `AdminServiceTest.java` - 11 tests
- `AuthServiceTest.java` - 14 tests
- `FileStorageServiceTest.java` - 6 tests
- `GeoServiceTest.java` - 6 tests
- `PdfExportServiceTest.java` - 3 tests
- `SupportServiceTest.java` - 2 tests

**Total**: 50 tests unitaires couvrant la logique métier de tous les services.

## 📝 Conventions

- **Nommage**: `{Resource}Service`
- **Injection**: Utilisation de `@RequiredArgsConstructor` de Lombok
- **Transactions**: `@Transactional` pour les opérations d'écriture
- **Exceptions**: Utilisation des exceptions personnalisées du module `exception`
- **Mapping**: Méthodes privées pour le mapping entité ↔ DTO

## 🔗 Dépendances

Les services dépendent de:
- **Repositories**: Accès aux données
- **DTOs**: Objets de transfert de données
- **Entities**: Modèles de données
- **Services externes**: JwtService, PasswordEncoder
- **Librairies tierces**: iText (PDF), Lombok (réduction de code)

## 🎯 Architecture

```
Controller → Service → Repository → Database
              ↓
           DTO Mapping
              ↓
         Business Logic
              ↓
         Exception Handling
```

Les services sont la couche centrale de l'application, contenant toute la logique métier et orchestrant les interactions entre les différentes couches.
