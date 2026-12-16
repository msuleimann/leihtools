# LeihTools - Architektur-Dokumentation

## Inhaltsverzeichnis

- [Überblick](#überblick)
- [Architektur-Prinzipien](#architektur-prinzipien)
- [Schichten-Architektur](#schichten-architektur)
- [Design Patterns](#design-patterns)
- [Datenmodell](#datenmodell)
- [Sicherheitsarchitektur](#sicherheitsarchitektur)
- [Performance-Optimierungen](#performance-optimierungen)
- [Erweiterbarkeit](#erweiterbarkeit)

## 🎯 Überblick

LeihTools folgt einer modernen, schichtbasierten Architektur mit klarer Trennung der Verantwortlichkeiten. Die Anwendung ist nach den Prinzipien von Clean Architecture und Domain-Driven Design strukturiert.

### Architektur-Ziele

- **Wartbarkeit**: Klare Struktur und Trennung der Concerns
- **Testbarkeit**: Lose Kopplung und Dependency Injection
- **Skalierbarkeit**: Modularer Aufbau für horizontale Skalierung
- **Erweiterbarkeit**: Plugin-fähige Architektur
- **Performance**: Optimierte Datenzugriffe und Caching-Strategien

## 📐 Architektur-Prinzipien

### 1. Separation of Concerns (SoC)
Jede Schicht hat eine klar definierte Verantwortlichkeit:
- **Presentation Layer**: Benutzer-Interaktion
- **Business Layer**: Geschäftslogik
- **Data Access Layer**: Datenpersistierung
- **Infrastructure Layer**: Technische Services

### 2. Dependency Inversion Principle (DIP)
```java
// High-level Module abhängig von Abstraktion
@Service
public class UserService {
    private final UserRepository userRepository; // Interface
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}
```

### 3. Single Responsibility Principle (SRP)
```java
// Jede Klasse hat eine einzige Verantwortlichkeit
@Entity
public class User {
    // Nur Benutzer-Daten und -Verhalten
}

@Service
public class UserService {
    // Nur Benutzer-Geschäftslogik
}

@Repository
public interface UserRepository {
    // Nur Datenzugriff
}
```

### 4. Open/Closed Principle (OCP)
```java
// Erweiterbar ohne Modifikation
public interface PaymentStrategy {
    void processPayment(Payment payment);
}

@Component
public class CreditCardPaymentStrategy implements PaymentStrategy {
    // Implementierung für Kreditkarten
}

@Component
public class PayPalPaymentStrategy implements PaymentStrategy {
    // Implementierung für PayPal
}
```

## 🏛️ Schichten-Architektur

### Schicht 1: Presentation Layer

#### CLI Interface
```java
@Component
public class LeihToolsCLI implements CommandLineRunner {
    // Benutzer-Interaktion über Kommandozeile
    // Command Pattern für Menü-Operationen
    // Input-Validierung und -Formatierung
}
```

#### REST Controllers (zukünftig)
```java
@RestController
@RequestMapping("/api/users")
public class UserController {
    // HTTP Request/Response Handling
    // DTO-Konvertierung
    // Validierung und Error Handling
}
```

**Verantwortlichkeiten:**
- Benutzer-Input verarbeiten
- Output formatieren
- Validierung von Eingaben
- Error Handling für UI

### Schicht 2: Business Layer

#### Service Classes
```java
@Service
@Transactional
public class UserService {
    // Geschäftslogik für Benutzer-Management
    // Validierung von Geschäftsregeln
    // Koordination zwischen Repositories
    // Event-Publishing
}
```

**Design Patterns:**
- **Service Layer Pattern**: Kapselung der Geschäftslogik
- **Transaction Script Pattern**: Transaktionale Operationen
- **Domain Service Pattern**: Domänen-spezifische Logik

**Verantwortlichkeiten:**
- Geschäftsregeln implementieren
- Transaktionen verwalten
- Events publizieren
- DTOs konvertieren

### Schicht 3: Data Access Layer

#### Repository Interfaces
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Standard CRUD-Operationen
    // Custom Query Methods
    // Specification-basierte Suchen
}
```

**Design Patterns:**
- **Repository Pattern**: Abstraktion des Datenzugriffs
- **Specification Pattern**: Flexible Suchkriterien
- **Unit of Work Pattern**: Transaktionale Konsistenz

**Verantwortlichkeiten:**
- Datenpersistierung
- Query-Optimierung
- Caching-Strategien
- Datenbank-Transaktionen

### Schicht 4: Domain Layer

#### Entity Classes
```java
@Entity
@Table(name = "users")
public class User {
    // Domain Model
    // Business Logic Methods
    // Invarianten und Validierung
}
```

**Design Patterns:**
- **Entity Pattern**: Geschäftsobjekte mit Identität
- **Value Object Pattern**: Unveränderliche Wertobjekte
- **Aggregate Pattern**: Konsistenz-Grenzen

**Verantwortlichkeiten:**
- Domänen-Modell definieren
- Geschäftsregeln auf Entity-Ebene
- Datenintegrität sicherstellen

## 🎨 Design Patterns

### Creational Patterns

#### 1. Factory Pattern
```java
@Configuration
public class ApplicationConfig {
    
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        // Konfiguration
        return mapper;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**Anwendung:**
- Spring Bean Factory für Objekterstellung
- Strategy-Factory für verschiedene Implementierungen

#### 2. Builder Pattern
```java
public class ToolDto {
    private String name;
    private String category;
    private BigDecimal dailyRate;
    
    public static class Builder {
        private ToolDto tool = new ToolDto();
        
        public Builder name(String name) {
            tool.name = name;
            return this;
        }
        
        public Builder category(String category) {
            tool.category = category;
            return this;
        }
        
        public ToolDto build() {
            return tool;
        }
    }
}
```

**Anwendung:**
- Komplexe DTO-Erstellung
- Test-Daten-Generierung

### Structural Patterns

#### 1. Facade Pattern
```java
@Service
public class BookingFacade {
    
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    
    public void createBookingWithPayment(BookingRequest request) {
        // Vereinfachte Schnittstelle für komplexe Operation
        Booking booking = bookingService.createBooking(request);
        Payment payment = paymentService.processPayment(booking);
        notificationService.sendConfirmation(booking);
    }
}
```

**Anwendung:**
- Vereinfachung komplexer Subsystem-Interaktionen
- CLI-Service-Integration

#### 2. Adapter Pattern
```java
@Component
public class ExternalApiAdapter {
    
    private final ExternalToolService externalService;
    
    public List<ToolDto> getExternalTools() {
        // Externe API-Antwort an interne DTOs anpassen
        List<ExternalTool> externalTools = externalService.getTools();
        return externalTools.stream()
                .map(this::adaptToToolDto)
                .collect(Collectors.toList());
    }
}
```

**Anwendung:**
- Integration externer APIs
- Legacy-System-Integration

### Behavioral Patterns

#### 1. Strategy Pattern
```java
public interface SearchStrategy {
    List<Tool> search(String criteria);
}

@Component
public class NameSearchStrategy implements SearchStrategy {
    public List<Tool> search(String criteria) {
        // Suche nach Name
    }
}

@Component
public class CategorySearchStrategy implements SearchStrategy {
    public List<Tool> search(String criteria) {
        // Suche nach Kategorie
    }
}

@Service
public class ToolSearchService {
    
    private final Map<String, SearchStrategy> strategies;
    
    public List<Tool> search(String type, String criteria) {
        SearchStrategy strategy = strategies.get(type);
        return strategy.search(criteria);
    }
}
```

**Anwendung:**
- Verschiedene Such-Algorithmen
- Validierungs-Strategien
- Zahlungs-Strategien

#### 2. Observer Pattern
```java
@Component
public class BookingEventListener {
    
    @EventListener
    public void handleBookingCreated(BookingCreatedEvent event) {
        // Benachrichtigung senden
        // Statistiken aktualisieren
        // Audit-Log erstellen
    }
    
    @EventListener
    public void handleBookingConfirmed(BookingConfirmedEvent event) {
        // Werkzeug als nicht verfügbar markieren
        // Zahlungsabwicklung starten
    }
}
```

**Anwendung:**
- Event-basierte Kommunikation
- Lose Kopplung zwischen Services
- Audit-Logging

#### 3. Command Pattern
```java
public interface Command {
    void execute();
    void undo();
}

public class CreateBookingCommand implements Command {
    
    private final BookingService bookingService;
    private final BookingRequest request;
    private Booking createdBooking;
    
    public void execute() {
        createdBooking = bookingService.createBooking(request);
    }
    
    public void undo() {
        if (createdBooking != null) {
            bookingService.cancelBooking(createdBooking.getId());
        }
    }
}
```

**Anwendung:**
- CLI-Menü-Operationen
- Undo/Redo-Funktionalität
- Batch-Operationen

#### 4. Template Method Pattern
```java
@Service
public abstract class AbstractBookingProcessor {
    
    public final void processBooking(Booking booking) {
        validateBooking(booking);
        checkAvailability(booking);
        calculatePrice(booking);
        saveBooking(booking);
        sendNotification(booking);
    }
    
    protected abstract void validateBooking(Booking booking);
    protected abstract void checkAvailability(Booking booking);
    
    // Gemeinsame Implementierung
    private void calculatePrice(Booking booking) {
        // Standard-Preisberechnung
    }
}

@Service
public class StandardBookingProcessor extends AbstractBookingProcessor {
    
    protected void validateBooking(Booking booking) {
        // Standard-Validierung
    }
    
    protected void checkAvailability(Booking booking) {
        // Standard-Verfügbarkeitsprüfung
    }
}
```

**Anwendung:**
- Buchungs-Verarbeitung
- Validierungs-Workflows
- Report-Generierung


## 🗄️ Datenmodell

### Entity-Relationship-Diagramm

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│      User       │    │     Booking     │    │      Tool       │
├─────────────────┤    ├─────────────────┤    ├─────────────────┤
│ id (PK)         │    │ id (PK)         │    │ id (PK)         │
│ name            │    │ userId (FK)     │    │ name            │
│ email           │    │ toolId (FK)     │    │ description     │
│ password        │    │ startDate       │    │ category        │
│ role            │    │ endDate         │    │ dailyRate       │
│ active          │    │ status          │    │ location        │
│ createdAt       │    │ totalAmount     │    │ available       │
│ updatedAt       │    │ createdAt       │    │ condition       │
└─────────────────┘    │ updatedAt       │    │ ownerId (FK)    │
         │              └─────────────────┘    │ createdAt       │
         │                       │             │ updatedAt       │
         │                       │             └─────────────────┘
         │                       │                      │
         │              ┌─────────────────┐             │
         │              │     Payment     │             │
         │              ├─────────────────┤             │
         │              │ id (PK)         │             │
         │              │ bookingId (FK)  │             │
         │              │ amount          │             │
         │              │ method          │             │
         │              │ status          │             │
         │              │ transactionId   │             │
         │              │ createdAt       │             │
         │              └─────────────────┘             │
         │                                              │
         └──────────────┐              ┌────────────────┘
                        │              │
                ┌─────────────────┐    │
                │     Review      │    │
                ├─────────────────┤    │
                │ id (PK)         │    │
                │ userId (FK)     │────┘
                │ toolId (FK)     │─────┘
                │ bookingId (FK)  │
                │ rating          │
                │ comment         │
                │ helpful         │
                │ createdAt       │
                └─────────────────┘
```

### Datenbank-Schema

#### User Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER',
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### Tool Table
```sql
CREATE TABLE tools (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100) NOT NULL,
    daily_rate DECIMAL(10,2) NOT NULL,
    location VARCHAR(200),
    available BOOLEAN DEFAULT TRUE,
    condition_status VARCHAR(50) DEFAULT 'GOOD',
    owner_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id)
);
```

#### Booking Table
```sql
CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    tool_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    total_amount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (tool_id) REFERENCES tools(id)
);
```

### Datenbank-Indizes

```sql
-- Performance-Optimierung
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_tool_category ON tools(category);
CREATE INDEX idx_tool_location ON tools(location);
CREATE INDEX idx_tool_available ON tools(available);
CREATE INDEX idx_booking_dates ON bookings(start_date, end_date);
CREATE INDEX idx_booking_status ON bookings(status);
CREATE INDEX idx_review_rating ON reviews(rating);
```

## 🔒 Sicherheitsarchitektur

### Authentifizierung und Autorisierung

#### Spring Security Konfiguration
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .build();
    }
}
```

#### Passwort-Sicherheit
```java
@Service
public class UserService {
    
    private final PasswordEncoder passwordEncoder;
    
    public User createUser(UserRegistrationDto dto) {
        String hashedPassword = passwordEncoder.encode(dto.getPassword());
        // BCrypt mit Salt für sichere Passwort-Speicherung
    }
}
```

### Rollen-basierte Zugriffskontrolle (RBAC)

```java
public enum UserRole {
    USER("USER", Set.of(
        Permission.READ_TOOLS,
        Permission.CREATE_BOOKING,
        Permission.MANAGE_OWN_TOOLS
    )),
    
    ADMIN("ADMIN", Set.of(
        Permission.READ_TOOLS,
        Permission.MANAGE_ALL_TOOLS,
        Permission.MANAGE_USERS,
        Permission.VIEW_STATISTICS
    ));
}
```

### Input-Validierung

```java
@Entity
public class User {
    
    @NotBlank(message = "Name ist erforderlich")
    @Size(min = 2, max = 100, message = "Name muss zwischen 2 und 100 Zeichen lang sein")
    private String name;
    
    @Email(message = "Ungültige E-Mail-Adresse")
    @NotBlank(message = "E-Mail ist erforderlich")
    private String email;
    
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$",
             message = "Passwort muss mindestens 8 Zeichen, einen Großbuchstaben, einen Kleinbuchstaben und eine Zahl enthalten")
    private String password;
}
```

## ⚡ Performance-Optimierungen

### Datenbankoptimierungen

#### 1. Connection Pooling
```properties
# HikariCP Konfiguration
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
```

#### 2. JPA-Optimierungen
```java
@Entity
@NamedEntityGraph(
    name = "Tool.withOwner",
    attributeNodes = @NamedAttributeNode("owner")
)
public class Tool {
    // Eager Loading für spezifische Queries
}

@Repository
public interface ToolRepository extends JpaRepository<Tool, Long> {
    
    @EntityGraph("Tool.withOwner")
    @Query("SELECT t FROM Tool t WHERE t.available = true")
    List<Tool> findAvailableToolsWithOwner();
}
```

#### 3. Caching-Strategien
```java
@Service
@CacheConfig(cacheNames = "tools")
public class ToolService {
    
    @Cacheable(key = "#category")
    public List<Tool> getToolsByCategory(String category) {
        // Häufig abgerufene Daten cachen
    }
    
    @CacheEvict(key = "#tool.category")
    public Tool updateTool(Tool tool) {
        // Cache invalidieren bei Updates
    }
}
```

### Anwendungsoptimierungen

#### 1. Lazy Loading
```java
@Entity
public class User {
    
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Booking> bookings;
    
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Review> reviews;
}
```

#### 2. Batch-Operationen
```java
@Repository
public class BookingRepository {
    
    @Modifying
    @Query("UPDATE Booking b SET b.status = :status WHERE b.endDate < :date")
    int updateExpiredBookings(@Param("status") BookingStatus status, 
                             @Param("date") LocalDate date);
}
```

## 🔧 Erweiterbarkeit

### Plugin-Architektur

#### 1. Service Provider Interface (SPI)
```java
public interface PaymentProvider {
    String getName();
    boolean supports(PaymentMethod method);
    PaymentResult processPayment(PaymentRequest request);
}

@Component
public class PayPalPaymentProvider implements PaymentProvider {
    // PayPal-spezifische Implementierung
}

@Component
public class StripePaymentProvider implements PaymentProvider {
    // Stripe-spezifische Implementierung
}
```

#### 2. Event-basierte Erweiterungen
```java
@Component
public class CustomBookingListener {
    
    @EventListener
    public void handleBookingCreated(BookingCreatedEvent event) {
        // Custom Business Logic
        // Integration mit externen Systemen
        // Benachrichtigungen
    }
}
```

### Microservices-Vorbereitung

#### 1. Service-Grenzen definieren
```
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│  User Service   │  │  Tool Service   │  │Booking Service  │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ - Registration  │  │ - CRUD Tools    │  │ - Create Booking│
│ - Authentication│  │ - Search        │  │ - Manage Status │
│ - Profile Mgmt  │  │ - Categories    │  │ - Availability  │
└─────────────────┘  └─────────────────┘  └─────────────────┘
```

#### 2. API-Gateway-Vorbereitung
```java
@RestController
@RequestMapping("/api/v1")
public class ApiGatewayController {
    
    private final UserServiceClient userService;
    private final ToolServiceClient toolService;
    private final BookingServiceClient bookingService;
    
    // Routing und Aggregation
}
```

### Monitoring und Observability

#### 1. Health Checks
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    @Override
    public Health health() {
        try {
            // Datenbank-Verbindung prüfen
            return Health.up()
                .withDetail("database", "Available")
                .build();
        } catch (Exception e) {
            return Health.down()
                .withDetail("database", "Unavailable")
                .withException(e)
                .build();
        }
    }
}
```

#### 2. Metriken
```java
@Service
public class BookingService {
    
    private final MeterRegistry meterRegistry;
    private final Counter bookingCounter;
    
    public BookingService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.bookingCounter = Counter.builder("bookings.created")
            .description("Number of bookings created")
            .register(meterRegistry);
    }
    
    public Booking createBooking(BookingRequest request) {
        bookingCounter.increment();
        // Booking-Logik
    }
}
```

## 📊 Qualitätsmetriken

### Code-Qualität
- **Cyclomatic Complexity**: < 10 pro Methode
- **Test Coverage**: > 80%
- **Code Duplication**: < 5%
- **Technical Debt Ratio**: < 5%

### Performance-Ziele
- **Response Time**: < 200ms für 95% der Requests
- **Throughput**: > 1000 Requests/Sekunde
- **Memory Usage**: < 512MB für Standard-Workload
- **Database Connections**: < 20 gleichzeitige Verbindungen

### Skalierbarkeits-Ziele
- **Horizontal Scaling**: Unterstützung für Load Balancing
- **Database Scaling**: Read Replicas und Sharding-Vorbereitung
- **Caching**: Multi-Level Caching-Strategie
- **CDN-Ready**: Statische Assets externalisierbar

---

Diese Architektur-Dokumentation bietet eine umfassende Übersicht über die technischen Entscheidungen und Implementierungsdetails von LeihTools. Sie dient als Referenz für Entwickler und als Grundlage für zukünftige Erweiterungen.

