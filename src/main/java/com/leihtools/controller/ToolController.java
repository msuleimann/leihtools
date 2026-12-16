package com.leihtools.controller;

import com.leihtools.dto.ApiResponse;
import com.leihtools.dto.ToolDto;
import com.leihtools.service.ToolService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * ToolController - REST API für Werkzeug-Management
 * 
 * Controller-Klasse für HTTP-Endpunkte der Werkzeug-Funktionalitäten.
 * 
 * Design Patterns:
 * 1. MVC Pattern - Controller als Teil des Model-View-Controller Patterns
 * 2. Facade Pattern - Vereinfacht Service-Aufrufe für externe Clients
 * 3. DTO Pattern - Verwendet DTOs für Datenübertragung
 * 
 * @author LeihTools Team
 */
@RestController
@RequestMapping("/api/tools")
@CrossOrigin(origins = "*")
public class ToolController {

    private final ToolService toolService;

    @Autowired
    public ToolController(ToolService toolService) {
        this.toolService = toolService;
    }

    // ===================================================================
    // Öffentliche Endpunkte (Werkzeuge anzeigen)
    // ===================================================================

    /**
     * Gibt alle verfügbaren Werkzeuge zurück
     * 
     * GET /api/tools
     * 
     * @return Liste verfügbarer Werkzeuge
     */
    @GetMapping
    public ResponseEntity<?> getAllAvailableTools() {
        try {
            List<ToolDto> tools = toolService.findAllAvailableTools();
            return ResponseEntity.ok(new ApiResponse<>("Verfügbare Werkzeuge geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Werkzeuge: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt ein Werkzeug anhand der ID zurück
     * 
     * GET /api/tools/{id}
     * 
     * @param id Werkzeug-ID
     * @return Werkzeug-Details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getToolById(@PathVariable Long id) {
        try {
            return toolService.findById(id)
                    .map(tool -> ResponseEntity.ok(new ApiResponse<>("Werkzeug gefunden", tool)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden des Werkzeugs: " + e.getMessage(), null));
        }
    }

    /**
     * Sucht Werkzeuge nach verschiedenen Kriterien
     * 
     * GET /api/tools/search?q=searchTerm
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Werkzeuge
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchTools(@RequestParam String q) {
        try {
            List<ToolDto> tools = toolService.searchTools(q);
            return ResponseEntity.ok(new ApiResponse<>("Suche abgeschlossen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Suche fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Erweiterte Suche mit Filtern
     * 
     * GET /api/tools/search/advanced?category=elektro&location=berlin&minPrice=10&maxPrice=50
     * 
     * @param category Kategorie (optional)
     * @param location Standort (optional)
     * @param minPrice Mindestpreis (optional)
     * @param maxPrice Höchstpreis (optional)
     * @return Liste der gefilterten Werkzeuge
     */
    @GetMapping("/search/advanced")
    public ResponseEntity<?> searchToolsAdvanced(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        try {
            ToolSearchFilters filters = new ToolSearchFilters();
            filters.setCategory(category);
            filters.setLocation(location);
            filters.setMinPrice(minPrice);
            filters.setMaxPrice(maxPrice);
            
            // Vereinfachte Implementierung - in der Praxis würde hier die Service-Methode aufgerufen
            List<ToolDto> tools = toolService.findAllAvailableTools(); // Placeholder
            return ResponseEntity.ok(new ApiResponse<>("Erweiterte Suche abgeschlossen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Erweiterte Suche fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt Werkzeuge nach Kategorie zurück
     * 
     * GET /api/tools/category/{category}
     * 
     * @param category Kategorie
     * @return Liste der Werkzeuge in der Kategorie
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<?> getToolsByCategory(@PathVariable String category) {
        try {
            List<ToolDto> tools = toolService.findByCategory(category);
            return ResponseEntity.ok(new ApiResponse<>("Werkzeuge in Kategorie '" + category + "' geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Kategorie: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt Werkzeuge nach Standort zurück
     * 
     * GET /api/tools/location/{location}
     * 
     * @param location Standort
     * @return Liste der Werkzeuge am Standort
     */
    @GetMapping("/location/{location}")
    public ResponseEntity<?> getToolsByLocation(@PathVariable String location) {
        try {
            List<ToolDto> tools = toolService.findByLocation(location);
            return ResponseEntity.ok(new ApiResponse<>("Werkzeuge in '" + location + "' geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden des Standorts: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt alle verfügbaren Kategorien zurück
     * 
     * GET /api/tools/categories
     * 
     * @return Liste der Kategorien
     */
    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories() {
        try {
            List<String> categories = toolService.findAllCategories();
            return ResponseEntity.ok(new ApiResponse<>("Kategorien geladen", categories));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Kategorien: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt alle verfügbaren Standorte zurück
     * 
     * GET /api/tools/locations
     * 
     * @return Liste der Standorte
     */
    @GetMapping("/locations")
    public ResponseEntity<?> getAllLocations() {
        try {
            List<String> locations = toolService.findAllLocations();
            return ResponseEntity.ok(new ApiResponse<>("Standorte geladen", locations));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Standorte: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt die beliebtesten Werkzeuge zurück
     * 
     * GET /api/tools/popular?limit=10
     * 
     * @param limit Anzahl der Ergebnisse
     * @return Liste der beliebtesten Werkzeuge
     */
    @GetMapping("/popular")
    public ResponseEntity<?> getPopularTools(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<ToolDto> tools = toolService.findPopularTools(limit);
            return ResponseEntity.ok(new ApiResponse<>("Beliebte Werkzeuge geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der beliebten Werkzeuge: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt die bestbewerteten Werkzeuge zurück
     * 
     * GET /api/tools/top-rated?limit=10
     * 
     * @param limit Anzahl der Ergebnisse
     * @return Liste der bestbewerteten Werkzeuge
     */
    @GetMapping("/top-rated")
    public ResponseEntity<?> getTopRatedTools(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<ToolDto> tools = toolService.findTopRatedTools(limit);
            return ResponseEntity.ok(new ApiResponse<>("Bestbewertete Werkzeuge geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der bestbewerteten Werkzeuge: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt kürzlich hinzugefügte Werkzeuge zurück
     * 
     * GET /api/tools/recent
     * 
     * @return Liste der kürzlich hinzugefügten Werkzeuge
     */
    @GetMapping("/recent")
    public ResponseEntity<?> getRecentlyAddedTools() {
        try {
            List<ToolDto> tools = toolService.findRecentlyAdded();
            return ResponseEntity.ok(new ApiResponse<>("Kürzlich hinzugefügte Werkzeuge geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der kürzlich hinzugefügten Werkzeuge: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt ähnliche Werkzeuge zurück
     * 
     * GET /api/tools/{id}/similar
     * 
     * @param id Referenz-Werkzeug-ID
     * @return Liste ähnlicher Werkzeuge
     */
    @GetMapping("/{id}/similar")
    public ResponseEntity<?> getSimilarTools(@PathVariable Long id) {
        try {
            List<ToolDto> tools = toolService.findSimilarTools(id);
            return ResponseEntity.ok(new ApiResponse<>("Ähnliche Werkzeuge geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden ähnlicher Werkzeuge: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Authentifizierte Endpunkte (Werkzeug-Management)
    // ===================================================================

    /**
     * Erstellt ein neues Werkzeug
     * 
     * POST /api/tools
     * 
     * @param toolData Werkzeugdaten
     * @return Erstelltes Werkzeug
     */
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createTool(@Valid @RequestBody ToolCreateRequest toolData) {
        try {
            ToolDto tool = toolService.createTool(
                toolData.getName(),
                toolData.getDescription(),
                toolData.getCategory(),
                toolData.getLocation(),
                toolData.getDailyRate()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>("Werkzeug erfolgreich erstellt", tool));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Werkzeug-Erstellung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Aktualisiert ein Werkzeug
     * 
     * PUT /api/tools/{id}
     * 
     * @param id Werkzeug-ID
     * @param updateData Aktualisierungsdaten
     * @return Aktualisiertes Werkzeug
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> updateTool(@PathVariable Long id, 
                                       @Valid @RequestBody ToolUpdateRequest updateData) {
        try {
            ToolDto tool = toolService.updateTool(
                id,
                updateData.getName(),
                updateData.getDescription(),
                updateData.getDailyRate()
            );
            
            return ResponseEntity.ok(new ApiResponse<>("Werkzeug erfolgreich aktualisiert", tool));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Werkzeug-Aktualisierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Setzt die Verfügbarkeit eines Werkzeugs
     * 
     * PUT /api/tools/{id}/availability
     * 
     * @param id Werkzeug-ID
     * @param availabilityData Verfügbarkeitsdaten
     * @return Erfolgsmeldung
     */
    @PutMapping("/{id}/availability")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> setToolAvailability(@PathVariable Long id, 
                                                @RequestBody ToolAvailabilityRequest availabilityData) {
        try {
            toolService.setAvailability(id, availabilityData.isAvailable());
            String message = availabilityData.isAvailable() ? 
                "Werkzeug als verfügbar markiert" : "Werkzeug als nicht verfügbar markiert";
            return ResponseEntity.ok(new ApiResponse<>(message, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Verfügbarkeits-Änderung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Löscht ein Werkzeug
     * 
     * DELETE /api/tools/{id}
     * 
     * @param id Werkzeug-ID
     * @return Erfolgsmeldung
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteTool(@PathVariable Long id) {
        try {
            toolService.deleteTool(id);
            return ResponseEntity.ok(new ApiResponse<>("Werkzeug erfolgreich gelöscht", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Werkzeug-Löschung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Empfehlungen (Authentifiziert)
    // ===================================================================

    /**
     * Gibt empfohlene Werkzeuge für einen Benutzer zurück
     * 
     * GET /api/tools/recommendations/{userId}
     * 
     * @param userId Benutzer-ID
     * @return Liste empfohlener Werkzeuge
     */
    @GetMapping("/recommendations/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> getRecommendedTools(@PathVariable Long userId) {
        try {
            List<ToolDto> tools = toolService.getRecommendedTools(userId);
            return ResponseEntity.ok(new ApiResponse<>("Empfohlene Werkzeuge geladen", tools));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Empfehlungen: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Admin-Endpunkte
    // ===================================================================

    /**
     * Gibt Werkzeugstatistiken zurück
     * 
     * GET /api/tools/admin/statistics
     * 
     * @return Werkzeugstatistiken
     */
    @GetMapping("/admin/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getToolStatistics() {
        try {
            var statistics = toolService.getToolStatistics();
            return ResponseEntity.ok(new ApiResponse<>("Werkzeugstatistiken geladen", statistics));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Statistiken: " + e.getMessage(), null));
        }
    }
}

// ===================================================================
// Request DTOs
// ===================================================================

/**
 * DTO für Werkzeug-Erstellung
 */
class ToolCreateRequest {
    private String name;
    private String description;
    private String category;
    private String location;
    private BigDecimal dailyRate;
    private String imageUrl;

    // Konstruktoren
    public ToolCreateRequest() {}

    // Getter und Setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}

/**
 * DTO für Werkzeug-Aktualisierung
 */
class ToolUpdateRequest {
    private String name;
    private String description;
    private BigDecimal dailyRate;

    // Konstruktoren
    public ToolUpdateRequest() {}

    // Getter und Setter
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getDailyRate() { return dailyRate; }
    public void setDailyRate(BigDecimal dailyRate) { this.dailyRate = dailyRate; }
}

/**
 * DTO für Verfügbarkeits-Änderung
 */
class ToolAvailabilityRequest {
    private boolean available;

    // Konstruktoren
    public ToolAvailabilityRequest() {}

    // Getter und Setter
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}

/**
 * Suchfilter für erweiterte Werkzeugsuche
 */
class ToolSearchFilters {
    private String category;
    private String location;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private boolean availableOnly = true;
    
    // Konstruktoren
    public ToolSearchFilters() {}
    
    // Getter und Setter
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    
    public boolean isAvailableOnly() { return availableOnly; }
    public void setAvailableOnly(boolean availableOnly) { this.availableOnly = availableOnly; }
}

