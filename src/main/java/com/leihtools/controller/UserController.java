package com.leihtools.controller;

import com.leihtools.dto.ApiResponse;
import com.leihtools.dto.UserDto;
import com.leihtools.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * UserController - REST API für Benutzer-Management
 * 
 * Controller-Klasse für HTTP-Endpunkte der Benutzer-Funktionalitäten.
 * 
 * Design Patterns:
 * 1. MVC Pattern - Controller als Teil des Model-View-Controller Patterns
 * 2. Facade Pattern - Vereinfacht Service-Aufrufe für externe Clients
 * 3. DTO Pattern - Verwendet DTOs für Datenübertragung
 * 4. Exception Handling Pattern - Zentrale Fehlerbehandlung
 * 
 * @author LeihTools Team
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ===================================================================
    // Öffentliche Endpunkte (ohne Authentifizierung)
    // ===================================================================

    /**
     * Registriert einen neuen Benutzer
     * 
     * POST /api/users/register
     * 
     * @param registrationData Registrierungsdaten
     * @return Erstellter Benutzer
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationRequest registrationData) {
        try {
            UserDto user = userService.registerUser(
                registrationData.getName(),
                registrationData.getEmail(),
                registrationData.getPassword(),
                registrationData.isAdmin()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>("Benutzer erfolgreich registriert", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Registrierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Authentifiziert einen Benutzer
     * 
     * POST /api/users/login
     * 
     * @param loginData Anmeldedaten
     * @return Authentifizierter Benutzer
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody UserLoginRequest loginData) {
        try {
            return userService.authenticateUser(loginData.getEmail(), loginData.getPassword())
                    .map(user -> ResponseEntity.ok(new ApiResponse<>("Anmeldung erfolgreich", user)))
                    .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(new ApiResponse<>("Ungültige Anmeldedaten", null)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Anmeldung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Prüft ob eine E-Mail bereits registriert ist
     * 
     * GET /api/users/check-email?email=test@example.com
     * 
     * @param email E-Mail-Adresse
     * @return Verfügbarkeitsstatus
     */
    @GetMapping("/check-email")
    public ResponseEntity<?> checkEmailAvailability(@RequestParam String email) {
        boolean exists = userService.userExists(email);
        return ResponseEntity.ok(Map.of(
                "email", email,
                "available", !exists,
                "message", exists ? "E-Mail bereits registriert" : "E-Mail verfügbar"
        ));
    }

    // ===================================================================
    // Authentifizierte Endpunkte
    // ===================================================================

    /**
     * Gibt das Profil des aktuellen Benutzers zurück
     * 
     * GET /api/users/profile/{id}
     * 
     * @param id Benutzer-ID
     * @return Benutzerprofil
     */
    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long id) {
        try {
            return userService.findById(id)
                    .map(user -> ResponseEntity.ok(new ApiResponse<>("Profil gefunden", user)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden des Profils: " + e.getMessage(), null));
        }
    }

    /**
     * Aktualisiert das Benutzerprofil
     * 
     * PUT /api/users/profile/{id}
     * 
     * @param id Benutzer-ID
     * @param updateData Aktualisierungsdaten
     * @return Aktualisierter Benutzer
     */
    @PutMapping("/profile/{id}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long id, 
                                             @Valid @RequestBody UserUpdateRequest updateData) {
        try {
            UserDto updatedUser = userService.updateProfile(id, updateData.getName(), updateData.getEmail());
            return ResponseEntity.ok(new ApiResponse<>("Profil erfolgreich aktualisiert", updatedUser));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Profilaktualisierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Ändert das Passwort eines Benutzers
     * 
     * PUT /api/users/{id}/change-password
     * 
     * @param id Benutzer-ID
     * @param passwordData Passwort-Änderungsdaten
     * @return Erfolgsmeldung
     */
    @PutMapping("/{id}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable Long id, 
                                          @Valid @RequestBody PasswordChangeRequest passwordData) {
        try {
            userService.changePassword(id, passwordData.getCurrentPassword(), passwordData.getNewPassword());
            return ResponseEntity.ok(new ApiResponse<>("Passwort erfolgreich geändert", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Passwort-Änderung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Sucht Benutzer nach verschiedenen Kriterien
     * 
     * GET /api/users/search?q=searchTerm
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Benutzer
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(@RequestParam String q) {
        try {
            List<UserDto> users = userService.searchUsers(q);
            return ResponseEntity.ok(new ApiResponse<>("Suche abgeschlossen", users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Suche fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Admin-Endpunkte
    // ===================================================================

    /**
     * Gibt alle Benutzer zurück (Admin-Funktion)
     * 
     * GET /api/users/admin/all
     * 
     * @return Liste aller Benutzer
     */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<UserDto> users = userService.findAllUsers();
            return ResponseEntity.ok(new ApiResponse<>("Alle Benutzer geladen", users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Benutzer: " + e.getMessage(), null));
        }
    }

    /**
     * Befördert einen Benutzer zum Admin
     * 
     * PUT /api/users/admin/{id}/promote
     * 
     * @param id Benutzer-ID
     * @return Erfolgsmeldung
     */
    @PutMapping("/admin/{id}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> promoteToAdmin(@PathVariable Long id) {
        try {
            userService.promoteToAdmin(id);
            return ResponseEntity.ok(new ApiResponse<>("Benutzer erfolgreich zum Admin befördert", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Beförderung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Degradiert einen Admin zu einem normalen Benutzer
     * 
     * PUT /api/users/admin/{id}/demote
     * 
     * @param id Benutzer-ID
     * @return Erfolgsmeldung
     */
    @PutMapping("/admin/{id}/demote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> demoteFromAdmin(@PathVariable Long id) {
        try {
            userService.demoteFromAdmin(id);
            return ResponseEntity.ok(new ApiResponse<>("Admin erfolgreich degradiert", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Degradierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Deaktiviert einen Benutzer
     * 
     * PUT /api/users/admin/{id}/deactivate
     * 
     * @param id Benutzer-ID
     * @return Erfolgsmeldung
     */
    @PutMapping("/admin/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        try {
            userService.deactivateUser(id);
            return ResponseEntity.ok(new ApiResponse<>("Benutzer erfolgreich deaktiviert", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Deaktivierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Aktiviert einen Benutzer
     * 
     * PUT /api/users/admin/{id}/activate
     * 
     * @param id Benutzer-ID
     * @return Erfolgsmeldung
     */
    @PutMapping("/admin/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> activateUser(@PathVariable Long id) {
        try {
            userService.activateUser(id);
            return ResponseEntity.ok(new ApiResponse<>("Benutzer erfolgreich aktiviert", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Aktivierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt Benutzerstatistiken zurück
     * 
     * GET /api/users/admin/statistics
     * 
     * @return Benutzerstatistiken
     */
    @GetMapping("/admin/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserStatistics() {
        try {
            var statistics = userService.getUserStatistics();
            return ResponseEntity.ok(new ApiResponse<>("Statistiken geladen", statistics));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Statistiken: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt die aktivsten Benutzer zurück
     * 
     * GET /api/users/admin/most-active?limit=10
     * 
     * @param limit Anzahl der Ergebnisse
     * @return Liste der aktivsten Benutzer
     */
    @GetMapping("/admin/most-active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getMostActiveUsers(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<UserDto> users = userService.findMostActiveUsers(limit);
            return ResponseEntity.ok(new ApiResponse<>("Aktivste Benutzer geladen", users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der aktivsten Benutzer: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt kürzlich registrierte Benutzer zurück
     * 
     * GET /api/users/admin/recent
     * 
     * @return Liste der kürzlich registrierten Benutzer
     */
    @GetMapping("/admin/recent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getRecentlyRegistered() {
        try {
            List<UserDto> users = userService.findRecentlyRegistered();
            return ResponseEntity.ok(new ApiResponse<>("Kürzlich registrierte Benutzer geladen", users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der kürzlich registrierten Benutzer: " + e.getMessage(), null));
        }
    }
}

// ===================================================================
// Request/Response DTOs
// ===================================================================

/**
 * DTO für Benutzerregistrierung
 */
class UserRegistrationRequest {
    private String name;
    private String email;
    private String password;
    private boolean isAdmin = false;

    // Konstruktoren
    public UserRegistrationRequest() {}

    // Getter und Setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }
}

/**
 * DTO für Benutzeranmeldung
 */
class UserLoginRequest {
    private String email;
    private String password;

    // Konstruktoren
    public UserLoginRequest() {}

    // Getter und Setter
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

/**
 * DTO für Profilaktualisierung
 */
class UserUpdateRequest {
    private String name;
    private String email;

    // Konstruktoren
    public UserUpdateRequest() {}

    // Getter und Setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

/**
 * DTO für Passwort-Änderung
 */
class PasswordChangeRequest {
    private String currentPassword;
    private String newPassword;

    // Konstruktoren
    public PasswordChangeRequest() {}

    // Getter und Setter
    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}

