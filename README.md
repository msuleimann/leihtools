# 🔧 LeihTools - Werkzeugverleih-Plattform

Eine moderne CLI-basierte Plattform für den Verleih von Werkzeugen zwischen Privatpersonen, entwickelt mit Spring Boot und containerisiert mit Docker.

*A modern CLI-based platform for tool rental between private individuals, developed with Spring Boot and containerized with Docker.*

## 📋 Inhaltsverzeichnis / Table of Contents

- [Überblick / Overview](#überblick--overview)
- [Features](#features)
- [Technologie-Stack](#technologie-stack)
- [Schnellstart / Quick Start](#schnellstart--quick-start)
- [Installation](#installation)
- [Verwendung / Usage](#verwendung--usage)
- [Docker](#docker)
- [Architektur / Architecture](#architektur--architecture)
- [Design Patterns](#design-patterns)
- [API-Dokumentation](#api-dokumentation)
- [Entwicklung / Development](#entwicklung--development)
- [Beitragen / Contributing](#beitragen--contributing)
- [Lizenz / License](#lizenz--license)

## 🎯 Überblick / Overview

**Deutsch:**
LeihTools ist eine umfassende Plattform für den Werkzeugverleih, die es Benutzern ermöglicht, Werkzeuge zu verleihen und zu mieten. Die Anwendung bietet eine benutzerfreundliche CLI-Oberfläche und ist vollständig containerisiert für einfache Bereitstellung.

**English:**
LeihTools is a comprehensive platform for tool rental that allows users to lend and rent tools. The application provides a user-friendly CLI interface and is fully containerized for easy deployment.

### 🌟 Hauptfunktionen / Key Features

- **Benutzer-Management**: Registrierung, Anmeldung, Profilverwaltung
- **Werkzeug-Verwaltung**: CRUD-Operationen, Kategorisierung, Suche
- **Buchungs-System**: Verfügbarkeitsprüfung, Buchungsmanagement
- **Bewertungs-System**: Werkzeug- und Benutzerbewertungen
- **Admin-Bereich**: Benutzer- und Systemverwaltung
- **CLI-Interface**: Intuitive Kommandozeilen-Oberfläche
- **Docker-Support**: Vollständige Containerisierung

## 🛠️ Technologie-Stack

### Backend
- **Java 17** - Programmiersprache
- **Spring Boot 3.2.0** - Application Framework
- **Spring Data JPA** - Datenzugriff
- **Spring Security** - Authentifizierung und Autorisierung
- **H2 Database** - In-Memory Datenbank
- **Maven** - Build-Management

### DevOps & Deployment
- **Docker** - Containerisierung
- **Docker Compose** - Multi-Container Orchestrierung

### Design Patterns
- **MVC Pattern** - Architektur-Pattern
- **Repository Pattern** - Datenzugriff
- **Service Layer Pattern** - Geschäftslogik
- **Factory Pattern** - Objekterstellung
- **Strategy Pattern** - Algorithmus-Abstraktion
- **Observer Pattern** - Event-System
- **Builder Pattern** - Objektkonstruktion




## 🚀 Schnellstart / Quick Start

### Voraussetzungen / Prerequisites

- **Java 17** oder höher
- **Maven 3.6+**
- **Docker** (optional, für Container-Deployment)

### Mit Docker (Empfohlen / Recommended)


### Ohne Docker / Without Docker

```bash
# Repository klonen / Clone repository
git clone https://github.com/msuleimann/leihtools.git
cd leihtools

# Abhängigkeiten installieren / Install dependencies
mvn clean install

# Anwendung starten / Start application
mvn spring-boot:run
```

## 📦 Installation

### 1. Repository klonen / Clone Repository

```bash
git clone https://github.com/msuleimann/leihtools.git
cd leihtools
```

### 2. Java und Maven prüfen / Check Java and Maven

```bash
java -version  # Sollte Java 17+ anzeigen
mvn -version   # Sollte Maven 3.6+ anzeigen
```

### 3. Projekt kompilieren / Compile Project

```bash
mvn clean compile
```

### 4. Tests ausführen / Run Tests

```bash
mvn test
```

### 5. Anwendung starten / Start Application

#### Option A: Mit Maven / With Maven
```bash
mvn spring-boot:run
```

#### Option B: Als JAR / As JAR
```bash
mvn clean package
java -jar target/leihtools-1.0.0.jar
```

#### Option C: Mit Docker / With Docker

## 💻 Verwendung / Usage

### CLI-Interface

Nach dem Start der Anwendung wird automatisch das CLI-Interface geöffnet:

```
============================================================
    WILLKOMMEN BEI LEIHTOOLS
    Ihre Plattform für Werkzeugverleih
============================================================

=== HAUPTMENÜ ===
1. Anmelden
2. Registrieren
3. Werkzeuge durchsuchen (Gast)
4. Kategorien anzeigen
5. Beliebte Werkzeuge anzeigen
6. E-Mail-Verfügbarkeit prüfen
0. Beenden

Ihre Wahl:
```

### Hauptfunktionen / Main Functions

#### 1. Benutzer-Registrierung / User Registration
- Neue Benutzer können sich registrieren
- E-Mail-Validierung und Passwort-Sicherheit
- Automatische Rollenzuweisung

#### 2. Werkzeug-Management / Tool Management
- Werkzeuge hinzufügen, bearbeiten, löschen
- Kategorisierung und Beschreibung
- Verfügbarkeitsstatus verwalten

#### 3. Buchungs-System / Booking System
- Verfügbare Werkzeuge suchen
- Buchungen erstellen und verwalten
- Status-Tracking (Ausstehend, Bestätigt, Aktiv, Abgeschlossen)

#### 4. Admin-Funktionen / Admin Functions
- Benutzer-Verwaltung
- System-Statistiken
- Buchungs-Überwachung

### Beispiel-Workflow / Example Workflow

```bash
1. Anwendung starten → CLI öffnet sich
2. Registrieren → Neuen Account erstellen
3. Anmelden → Mit Credentials einloggen
4. Werkzeug hinzufügen → Eigenes Werkzeug zur Plattform hinzufügen
5. Werkzeuge durchsuchen → Verfügbare Werkzeuge finden
6. Buchung erstellen → Werkzeug für bestimmten Zeitraum buchen
7. Buchung verwalten → Status verfolgen und abschließen
```


## 🐳 Docker

### Docker-Befehle / Docker Commands

#### Docker Compose
```bash
# Alle Services starten / Start all services
docker-compose up -d

# Logs anzeigen / View logs
docker-compose logs -f leihtools-app

# Services stoppen / Stop services
docker-compose down

# Mit Volumes löschen / Remove with volumes
docker-compose down -v
```

### Docker-Features

- **Multi-Stage Build**: Optimierte Image-Größe
- **Non-Root User**: Erhöhte Sicherheit
- **Health Checks**: Container-Überwachung
- **Volume Support**: Persistente Daten
- **Environment Configuration**: Flexible Konfiguration

## 🏗️ Architektur / Architecture

### Schichten-Architektur / Layered Architecture

```
┌─────────────────────────────────────┐
│           CLI Interface             │  ← Benutzer-Interaktion
├─────────────────────────────────────┤
│         REST Controllers            │  ← HTTP API (zukünftig)
├─────────────────────────────────────┤
│          Service Layer              │  ← Geschäftslogik
├─────────────────────────────────────┤
│         Repository Layer            │  ← Datenzugriff
├─────────────────────────────────────┤
│          Entity Layer               │  ← Datenmodell
├─────────────────────────────────────┤
│           H2 Database               │  ← Datenspeicherung
└─────────────────────────────────────┘
```

### Komponenten-Übersicht / Component Overview

#### 1. **Entity Layer**
- `User` - Benutzer-Entität
- `Tool` - Werkzeug-Entität
- `Booking` - Buchungs-Entität
- `Review` - Bewertungs-Entität
- `Payment` - Zahlungs-Entität

#### 2. **Repository Layer**
- Spring Data JPA Repositories
- Custom Query Methods
- Datenzugriffs-Abstraktion

#### 3. **Service Layer**
- `UserService` - Benutzer-Geschäftslogik
- `ToolService` - Werkzeug-Management
- `BookingService` - Buchungs-Verarbeitung

#### 4. **Controller Layer**
- REST API Endpoints
- Request/Response Handling
- Validierung und Error Handling

#### 5. **CLI Layer**
- Kommandozeilen-Interface
- Benutzer-Interaktion
- Menü-Navigation

### Datenmodell / Data Model

```
User (1) ──────── (*) Booking (*) ──────── (1) Tool
  │                     │                     │
  │                     │                     │
  └── (1) ────── (*) Review (*) ──────── (1) ┘
                        │
                        │
                   (1) Payment
```

#### Beziehungen / Relationships
- **User ↔ Booking**: Ein Benutzer kann mehrere Buchungen haben
- **Tool ↔ Booking**: Ein Werkzeug kann mehrere Buchungen haben
- **User ↔ Review**: Ein Benutzer kann mehrere Bewertungen schreiben
- **Tool ↔ Review**: Ein Werkzeug kann mehrere Bewertungen erhalten
- **Booking ↔ Payment**: Eine Buchung hat eine Zahlung
- **Booking ↔ Review**: Eine Buchung kann eine Bewertung haben


## 🎨 Design Patterns

### Implementierte Patterns / Implemented Patterns

#### 1. **MVC Pattern (Model-View-Controller)**
```java
@Controller  // Controller
@Service     // Model (Business Logic)
// CLI       // View (User Interface)
```
- **Zweck**: Trennung von Präsentation, Geschäftslogik und Daten
- **Implementierung**: Spring MVC mit CLI als View-Layer

#### 2. **Repository Pattern**
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```
- **Zweck**: Abstraktion des Datenzugriffs
- **Vorteil**: Testbarkeit und Flexibilität

#### 3. **Service Layer Pattern**
```java
@Service
@Transactional
public class UserService {
    // Geschäftslogik
}
```
- **Zweck**: Kapselung der Geschäftslogik
- **Vorteil**: Wiederverwendbarkeit und Wartbarkeit

#### 4. **Factory Pattern**
```java
@Configuration
public class ApplicationConfig {
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}
```
- **Zweck**: Objekterstellung abstrahieren
- **Implementierung**: Spring Bean Factory

#### 5. **Strategy Pattern**
```java
interface UserValidationStrategy {
    void validateRegistration(String name, String email, String password);
}
```
- **Zweck**: Austauschbare Algorithmen
- **Anwendung**: Validierungsstrategien

#### 6. **Observer Pattern**
```java
@EventListener
public void handleBookingCreated(BookingCreatedEvent event) {
    // Event-Behandlung
}
```
- **Zweck**: Lose Kopplung bei Events
- **Implementierung**: Spring Event System

#### 7. **Builder Pattern**
```java
public class ToolDto {
    public static class Builder {
        // Builder-Implementierung
    }
}
```
- **Zweck**: Flexible Objektkonstruktion
- **Anwendung**: DTO-Erstellung

#### 8. **Command Pattern**
```java
// CLI-Menü-Operationen als Commands
switch (choice) {
    case 1 -> handleLogin();
    case 2 -> handleRegistration();
}
```
- **Zweck**: Operationen als Objekte
- **Anwendung**: CLI-Menü-System

## 📖 API-Dokumentation

### REST Endpoints

#### User Management
```http
POST   /api/users/register     # Benutzer registrieren
POST   /api/users/login        # Benutzer anmelden
GET    /api/users/profile      # Profil anzeigen
PUT    /api/users/profile      # Profil aktualisieren
PUT    /api/users/password     # Passwort ändern
```

#### Tool Management
```http
GET    /api/tools              # Alle Werkzeuge
POST   /api/tools              # Werkzeug erstellen
GET    /api/tools/{id}         # Werkzeug anzeigen
PUT    /api/tools/{id}         # Werkzeug aktualisieren
DELETE /api/tools/{id}         # Werkzeug löschen
GET    /api/tools/search       # Werkzeuge suchen
```

#### Booking Management
```http
GET    /api/bookings           # Alle Buchungen
POST   /api/bookings           # Buchung erstellen
GET    /api/bookings/{id}      # Buchung anzeigen
PUT    /api/bookings/{id}/confirm    # Buchung bestätigen
PUT    /api/bookings/{id}/cancel     # Buchung stornieren
PUT    /api/bookings/{id}/complete   # Buchung abschließen
```

## 🔧 Entwicklung / Development

### Entwicklungsumgebung einrichten / Setup Development Environment

```bash
# Repository klonen / Clone repository
git clone https://github.com/msuleimann/leihtools.git
cd leihtools

# IDE öffnen / Open IDE
# IntelliJ IDEA, Eclipse, oder VS Code

# Maven-Abhängigkeiten laden / Load Maven dependencies
mvn clean install

# Anwendung im Debug-Modus starten / Start in debug mode
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

### Code-Struktur / Code Structure

```
src/main/java/com/leihtools/
├── LeihToolsApplication.java      # Hauptklasse
├── cli/                           # CLI-Interface
│   └── LeihToolsCLI.java
├── config/                        # Konfiguration
│   ├── ApplicationConfig.java
│   └── SecurityConfig.java
├── controller/                    # REST Controllers
│   ├── UserController.java
│   ├── ToolController.java
│   └── BookingController.java
├── dto/                          # Data Transfer Objects
│   ├── UserDto.java
│   ├── ToolDto.java
│   └── ApiResponse.java
├── entity/                       # JPA Entitäten
│   ├── User.java
│   ├── Tool.java
│   ├── Booking.java
│   ├── Review.java
│   └── Payment.java
├── repository/                   # Data Access Layer
│   ├── UserRepository.java
│   ├── ToolRepository.java
│   └── BookingRepository.java
├── service/                      # Business Logic
│   ├── UserService.java
│   ├── ToolService.java
│   └── BookingService.java
└── exception/                    # Exception Handling
    └── CustomExceptions.java
```

### Testing

```bash
# Alle Tests ausführen / Run all tests
mvn test

# Spezifische Tests / Specific tests
mvn test -Dtest=UserServiceTest

# Integration Tests / Integration tests
mvn test -Dtest=*IntegrationTest

# Test Coverage / Test coverage
mvn jacoco:report
```

### Code-Qualität / Code Quality

```bash
# Checkstyle
mvn checkstyle:check

# SpotBugs
mvn spotbugs:check

# PMD
mvn pmd:check
```

## 🤝 Beitragen / Contributing

### Entwicklungs-Workflow / Development Workflow

1. **Fork** das Repository
2. **Branch** erstellen (`git checkout -b feature/amazing-feature`)
3. **Commit** Änderungen (`git commit -m 'Add amazing feature'`)
4. **Push** zum Branch (`git push origin feature/amazing-feature`)
5. **Pull Request** erstellen

### Code-Standards / Code Standards

- **Java Code Style**: Google Java Style Guide
- **Commit Messages**: Conventional Commits
- **Documentation**: Javadoc für alle öffentlichen Methoden
- **Testing**: Mindestens 80% Code Coverage
