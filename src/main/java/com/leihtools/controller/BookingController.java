package com.leihtools.controller;

import com.leihtools.dto.ApiResponse;
import com.leihtools.entity.Booking;
import com.leihtools.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * BookingController - REST API für Buchungs-Management
 * 
 * Controller-Klasse für HTTP-Endpunkte der Buchungs-Funktionalitäten.
 * 
 *
 */
@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // ===================================================================
    // Buchungs-CRUD-Operationen
    // ===================================================================

    /**
     * Erstellt eine neue Buchung
     * 
     * POST /api/bookings
     * 
     * @param bookingData Buchungsdaten
     * @return Erstellte Buchung
     */
    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingCreateRequest bookingData) {
        try {
            Booking booking = bookingService.createBooking(
                bookingData.getUserId(),
                bookingData.getToolId(),
                bookingData.getStartDate(),
                bookingData.getEndDate(),
                bookingData.getNotes()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>("Buchung erfolgreich erstellt", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Buchung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt eine Buchung anhand der ID zurück
     * 
     * GET /api/bookings/{id}
     * 
     * @param id Buchungs-ID
     * @return Buchungs-Details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        try {
            return bookingService.findById(id)
                    .map(booking -> ResponseEntity.ok(new ApiResponse<>("Buchung gefunden", booking)))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Buchung: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt alle Buchungen eines Benutzers zurück
     * 
     * GET /api/bookings/user/{userId}
     * 
     * @param userId Benutzer-ID
     * @return Liste der Buchungen
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsByUser(@PathVariable Long userId) {
        try {
            List<Booking> bookings = bookingService.findBookingsByUser(userId);
            return ResponseEntity.ok(new ApiResponse<>("Buchungen des Benutzers geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt zukünftige Buchungen eines Benutzers zurück
     * 
     * GET /api/bookings/user/{userId}/upcoming
     * 
     * @param userId Benutzer-ID
     * @return Liste der zukünftigen Buchungen
     */
    @GetMapping("/user/{userId}/upcoming")
    public ResponseEntity<?> getUpcomingBookings(@PathVariable Long userId) {
        try {
            List<Booking> bookings = bookingService.findUpcomingBookings(userId);
            return ResponseEntity.ok(new ApiResponse<>("Zukünftige Buchungen geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der zukünftigen Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt aktuelle Buchungen eines Benutzers zurück
     * 
     * GET /api/bookings/user/{userId}/current
     * 
     * @param userId Benutzer-ID
     * @return Liste der aktuellen Buchungen
     */
    @GetMapping("/user/{userId}/current")
    public ResponseEntity<?> getCurrentBookings(@PathVariable Long userId) {
        try {
            List<Booking> bookings = bookingService.findCurrentBookings(userId);
            return ResponseEntity.ok(new ApiResponse<>("Aktuelle Buchungen geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der aktuellen Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt vergangene Buchungen eines Benutzers zurück
     * 
     * GET /api/bookings/user/{userId}/past
     * 
     * @param userId Benutzer-ID
     * @return Liste der vergangenen Buchungen
     */
    @GetMapping("/user/{userId}/past")
    public ResponseEntity<?> getPastBookings(@PathVariable Long userId) {
        try {
            List<Booking> bookings = bookingService.findPastBookings(userId);
            return ResponseEntity.ok(new ApiResponse<>("Vergangene Buchungen geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der vergangenen Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt alle Buchungen für ein Werkzeug zurück
     * 
     * GET /api/bookings/tool/{toolId}
     * 
     * @param toolId Werkzeug-ID
     * @return Liste der Buchungen
     */
    @GetMapping("/tool/{toolId}")
    public ResponseEntity<?> getBookingsByTool(@PathVariable Long toolId) {
        try {
            List<Booking> bookings = bookingService.findBookingsByTool(toolId);
            return ResponseEntity.ok(new ApiResponse<>("Buchungen für Werkzeug geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der Werkzeug-Buchungen: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Buchungs-Status-Management
    // ===================================================================

    /**
     * Bestätigt eine Buchung
     * 
     * PUT /api/bookings/{id}/confirm
     * 
     * @param id Buchungs-ID
     * @return Bestätigte Buchung
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmBooking(@PathVariable Long id) {
        try {
            Booking booking = bookingService.confirmBooking(id);
            return ResponseEntity.ok(new ApiResponse<>("Buchung erfolgreich bestätigt", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Buchungsbestätigung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Storniert eine Buchung
     * 
     * PUT /api/bookings/{id}/cancel
     * 
     * @param id Buchungs-ID
     * @param cancellationData Stornierungsdaten
     * @return Stornierte Buchung
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id, 
                                          @RequestBody BookingCancellationRequest cancellationData) {
        try {
            Booking booking = bookingService.cancelBooking(id, cancellationData.getReason());
            return ResponseEntity.ok(new ApiResponse<>("Buchung erfolgreich storniert", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Buchungsstornierung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Startet eine Buchung
     * 
     * PUT /api/bookings/{id}/start
     * 
     * @param id Buchungs-ID
     * @return Gestartete Buchung
     */
    @PutMapping("/{id}/start")
    public ResponseEntity<?> startBooking(@PathVariable Long id) {
        try {
            Booking booking = bookingService.startBooking(id);
            return ResponseEntity.ok(new ApiResponse<>("Buchung erfolgreich gestartet", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Buchungsstart fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    /**
     * Schließt eine Buchung ab
     * 
     * PUT /api/bookings/{id}/complete
     * 
     * @param id Buchungs-ID
     * @return Abgeschlossene Buchung
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeBooking(@PathVariable Long id) {
        try {
            Booking booking = bookingService.completeBooking(id);
            return ResponseEntity.ok(new ApiResponse<>("Buchung erfolgreich abgeschlossen", booking));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("Buchungsabschluss fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Verfügbarkeitsprüfung
    // ===================================================================

    /**
     * Prüft ob ein Werkzeug in einem Zeitraum verfügbar ist
     * 
     * GET /api/bookings/availability/check?toolId=1&startDate=2024-01-01&endDate=2024-01-07
     * 
     * @param toolId Werkzeug-ID
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @return Verfügbarkeitsstatus
     */
    @GetMapping("/availability/check")
    public ResponseEntity<?> checkToolAvailability(
            @RequestParam Long toolId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        try {
            boolean available = bookingService.isToolAvailable(toolId, startDate, endDate);
            
            return ResponseEntity.ok(Map.of(
                    "toolId", toolId,
                    "startDate", startDate,
                    "endDate", endDate,
                    "available", available,
                    "message", available ? "Werkzeug ist verfügbar" : "Werkzeug ist bereits gebucht"
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Verfügbarkeitsprüfung fehlgeschlagen: " + e.getMessage(), null));
        }
    }

    // ===================================================================
    // Admin-Endpunkte
    // ===================================================================

    /**
     * Gibt alle ausstehenden Buchungen zurück
     * 
     * GET /api/bookings/admin/pending
     * 
     * @return Liste der ausstehenden Buchungen
     */
    @GetMapping("/admin/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getPendingBookings() {
        try {
            List<Booking> bookings = bookingService.findPendingBookings();
            return ResponseEntity.ok(new ApiResponse<>("Ausstehende Buchungen geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der ausstehenden Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt abgelaufene Buchungen zurück
     * 
     * GET /api/bookings/admin/expired
     * 
     * @return Liste der abgelaufenen Buchungen
     */
    @GetMapping("/admin/expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getExpiredBookings() {
        try {
            List<Booking> bookings = bookingService.findExpiredBookings();
            return ResponseEntity.ok(new ApiResponse<>("Abgelaufene Buchungen geladen", bookings));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler beim Laden der abgelaufenen Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Verarbeitet abgelaufene Buchungen automatisch
     * 
     * POST /api/bookings/admin/process-expired
     * 
     * @return Erfolgsmeldung
     */
    @PostMapping("/admin/process-expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> processExpiredBookings() {
        try {
            bookingService.processExpiredBookings();
            return ResponseEntity.ok(new ApiResponse<>("Abgelaufene Buchungen erfolgreich verarbeitet", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>("Fehler bei der Verarbeitung abgelaufener Buchungen: " + e.getMessage(), null));
        }
    }

    /**
     * Gibt Buchungsstatistiken zurück
     * 
     * GET /api/bookings/admin/statistics
     * 
     * @return Buchungsstatistiken
     */
    @GetMapping("/admin/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getBookingStatistics() {
        try {
            var statistics = bookingService.getBookingStatistics();
            return ResponseEntity.ok(new ApiResponse<>("Buchungsstatistiken geladen", statistics));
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
 * DTO für Buchungs-Erstellung
 */
class BookingCreateRequest {
    private Long userId;
    private Long toolId;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
    
    private String notes;

    // Konstruktoren
    public BookingCreateRequest() {}

    // Getter und Setter
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getToolId() { return toolId; }
    public void setToolId(Long toolId) { this.toolId = toolId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

/**
 * DTO für Buchungs-Stornierung
 */
class BookingCancellationRequest {
    private String reason;

    // Konstruktoren
    public BookingCancellationRequest() {}

    // Getter und Setter
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}

/**
 * Utility-Klasse für Map-Erstellung
 */
class Map {
    public static java.util.Map<String, Object> of(Object... keyValuePairs) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            map.put((String) keyValuePairs[i], keyValuePairs[i + 1]);
        }
        return map;
    }
}

