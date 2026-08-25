# Module Config

Ce module contient toutes les configurations de l'application FindMe GeoLink Africa. Il centralise la configuration de Spring Security, OpenAPI/Swagger, et les configurations web globales.

## 📁 Structure

```
config/
├── OpenApiConfig.java    # Configuration de la documentation Swagger/OpenAPI
├── SecurityConfig.java   # Configuration de la sécurité Spring Security
└── WebConfig.java        # Configuration web globale (CORS, etc.)
```

## 🔧 Configurations

### OpenApiConfig

Configuration de la documentation API via SpringDoc OpenAPI (Swagger UI).

**Responsabilités**:
- Configuration des informations de l'API
- Configuration de la sécurité JWT dans Swagger
- Configuration des serveurs
- Personnalisation de l'interface Swagger UI

**Informations de l'API**:
```java
- Titre: "FindMe GeoLink Africa API"
- Description: "REST API pour FindMe/GeoLink Africa - Service de gestion des adresses et géolocalisation"
- Version: "1.0.0"
- Contact: contact@geolink.cm
```

**Configuration de la sécurité JWT**:
- Schéma d'authentification: Bearer JWT
- Format: `Authorization: Bearer {token}`
- Description: "Token JWT pour l'authentification"

**Accès à la documentation**:
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

**Utilisation**:
1. Accéder à l'URL Swagger UI
2. Cliquer sur le bouton "Authorize"
3. Entrer le token JWT avec le préfixe `Bearer `
4. Cliquer sur "Authorize"
5. Tester les endpoints sécurisés

### SecurityConfig

Configuration principale de Spring Security (détaillée dans le module `security/README.md`).

**Responsabilités**:
- Configuration des règles d'accès par endpoint
- Configuration du filtre JWT
- Gestion de CORS
- Configuration du gestionnaire d'authentification
- Gestion des exceptions de sécurité

**Points clés**:
- Filtre JWT personnalisé pour l'authentification
- Règles d'accès basées sur les rôles
- Configuration CORS pour les origines autorisées
- Gestionnaire d'authentification personnalisé

### WebConfig

Configuration web globale de l'application.

**Responsabilités**:
- Configuration CORS globale
- Configuration des convertisseurs de messages
- Configuration des intercepteurs

**Configuration CORS**:
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

**Origines autorisées**: Configurable via `spring.cors.allowed-origins`

## 🔧 Configuration Properties

### Application Properties

```properties
# Application Configuration
spring.application.name=findme-api

# Server Configuration
server.port=8080

# Profiles
spring.profiles.active=dev
```

### Database Configuration

```properties
# MySQL Configuration
spring.datasource.url=jdbc:mysql://${DB_HOST:mysql}:${DB_PORT:3306}/${DB_NAME:findme}
spring.datasource.username=${DB_USERNAME:findme}
spring.datasource.password=${DB_PASSWORD:findme_password}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=${SPRING_JPA_DDL_AUTO:update}
spring.jpa.show-sql=false
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

### JWT Configuration

```properties
# JWT Configuration
spring.jwt.secret=${JWT_SECRET:CHANGE_ME_IN_PRODUCTION_USE_STRONG_SECRET}
spring.jwt.expiration=${JWT_EXPIRATION:86400000}
```

### CORS Configuration

```properties
# CORS Configuration
spring.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:3001}
```

### File Upload Configuration

```properties
# File Upload Configuration
file.upload-dir=${FILE_UPLOAD_DIR:uploads}
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
```

### Flyway Configuration

```properties
# Flyway Configuration
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.locations=classpath:db/migration
```

### Actuator Configuration

```properties
# Actuator Configuration
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when-authorized
```

## 📁 Profiles

### Profile `dev` (Développement)

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
logging.level.com.example.findme_api=DEBUG
```

### Profile `prod` (Production)

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
logging.level.com.example.findme_api=WARN
```

### Profile `test` (Tests)

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.flyway.enabled=false
```

## 🚀 Variables d'environnement

### Variables requises pour la production

```env
# Database
DB_HOST=mysql
DB_PORT=3306
DB_NAME=findme
DB_USERNAME=findme
DB_PASSWORD=your_secure_password
DB_ROOT_PASSWORD=root_password

# JWT
JWT_SECRET=your_very_secure_secret_key_minimum_256_bits
JWT_EXPIRATION=86400000

# Application
APP_PORT=8080
SPRING_PROFILE=prod

# CORS
CORS_ALLOWED_ORIGINS=https://yourdomain.com,https://www.yourdomain.com
```

### Variables optionnelles

```env
# File Upload
FILE_UPLOAD_DIR=/var/uploads

# Logging
LOG_LEVEL=INFO
```

## 🐳 Docker Configuration

### Docker Compose

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_ROOT_PASSWORD}
      MYSQL_DATABASE: ${DB_NAME}
      MYSQL_USER: ${DB_USERNAME}
      MYSQL_PASSWORD: ${DB_PASSWORD}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  findme-api:
    build: .
    ports:
      - "${APP_PORT:-8080}:8080"
    environment:
      - DB_HOST=mysql
      - DB_PORT=3306
      - DB_NAME=${DB_NAME}
      - DB_USERNAME=${DB_USERNAME}
      - DB_PASSWORD=${DB_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      - JWT_EXPIRATION=${JWT_EXPIRATION}
      - SPRING_PROFILE=${SPRING_PROFILE}
      - CORS_ALLOWED_ORIGINS=${CORS_ALLOWED_ORIGINS}
    depends_on:
      - mysql

volumes:
  mysql_data:
```

## 📝 Conventions

- **Nommage**: `{Resource}Config` pour les classes de configuration
- **Annotations**: `@Configuration` pour les classes de configuration
- **Beans**: `@Bean` pour les méthodes de création de beans
- **Properties**: Utilisation de `@Value` pour l'injection de propriétés

## 🔧 Débogage

### Vérifier la configuration

```java
@Component
public class ConfigDebugger {
    
    @Value("${spring.application.name}")
    private String appName;
    
    @Value("${server.port}")
    private String serverPort;
    
    @PostConstruct
    public void debug() {
        System.out.println("Application: " + appName);
        System.out.println("Port: " + serverPort);
    }
}
```

### Activer les logs de configuration

```properties
logging.level.org.springframework.boot.autoconfigure=DEBUG
logging.level.org.springframework.context.annotation=DEBUG
```

## 🎯 Architecture

```
Application Properties
         ↓
   @Configuration Classes
         ↓
   @Bean Methods
         ↓
   Spring Context
         ↓
   Application Runtime
```

## 📚 Dépendances

- **Spring Boot Configuration Processor**: Support de la configuration
- **SpringDoc OpenAPI**: Documentation API automatique
- **Spring Security**: Configuration de sécurité
- **Spring Boot Actuator**: Monitoring et métriques

## 🔗 Intégration

Le module config s'intègre avec:
- **Controllers**: Via la configuration CORS et la sécurité
- **Services**: Via la configuration des beans
- **Repositories**: Via la configuration JPA/Hibernate
- **Security**: Via SecurityConfig

## ⚠️ Points d'attention

1. **Secrets**: Ne jamais commettre les secrets dans le code source
2. **Profiles**: Utiliser les profiles appropriés pour chaque environnement
3. **CORS**: Configurer correctement CORS pour éviter les problèmes de sécurité
4. **Validation**: Valider la configuration au démarrage de l'application
5. **Documentation**: Garder la documentation Swagger à jour

## 🔄 Évolutions futures

- **Configuration Centralisée**: Utiliser Spring Cloud Config
- **Secrets Management**: Intégration avec Vault ou AWS Secrets Manager
- **Feature Flags**: Implémenter des feature toggles
- **Dynamic Configuration**: Support de la configuration dynamique
- **Monitoring**: Intégration avancée avec Prometheus/Grafana
