package com.leihtools.service;

import com.leihtools.entity.Booking;
import com.leihtools.entity.Tool;
import com.leihtools.entity.User;
import com.leihtools.repository.BookingRepository;
import com.leihtools.repository.ToolRepository;
import com.leihtools.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * BookingService - Buchungs-Service mit Observer Pattern
 * 
 * Service-Klasse für Buchungs-Management mit Observer Pattern
 * für Event-basierte Benachrichtigungen bei Buchungsänderungen.
 * 
 * Design Patterns:
 * 1. Observer Pattern - Event-System für Buchungsänderungen
 * 2. Service Layer Pattern - Kapselt Geschäftslogik
 * 3. Command Pattern - Für Buchungsoperationen
 * 4. State Pattern - Für Buchungsstatus-Management
 * 
 * @author LeihTools Team
 */
@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ToolRepository toolRepository;
    private final List<BookingObserver> observers;
    private final BookingValidationService validationService;

    @Autowired
    public BookingService(BookingRepository bookingRepository,
                         UserRepository userRepository,
                         ToolRepository toolRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.toolRepository = toolRepository;
        this.observers = new ArrayList<>();
        this.validationService = new BookingValidationService(bookingRepository);
        
        // Standard-Observer registrieren
        registerObserver(new BookingNotificationObserver());
        registerObserver(new BookingStatisticsObserver());
        registerObserver(new ToolAvailabilityObserver(toolRepository));
    }

    // ===================================================================
    // Observer Pattern Implementation
    // ===================================================================

    /**
     * Registriert einen Observer für Buchungsevents
     * 
     * @param observer Observer
     */
    public void registerObserver(BookingObserver observer) {
        observers.add(observer);
    }

    /**
     * Entfernt einen Observer
     * 
     * @param observer Observer
     */
    public void removeObserver(BookingObserver observer) {
        observers.remove(observer);
    }

    /**
     * Benachrichtigt alle Observer über ein Buchungsevent
     * 
     * @param event Buchungsevent
     */
    private void notifyObservers(BookingEvent event) {
        for (BookingObserver observer : observers) {
            try {
                observer.onBookingEvent(event);
            } catch (Exception e) {
                // Log error but continue with other observers
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }

    // ===================================================================
    // Buchungs-CRUD-Operationen
    // ===================================================================

    /**
     * Erstellt eine neue Buchung
     * 
     * @param userId Benutzer-ID
     * @param toolId Werkzeug-ID
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @param notes Notizen
     * @return Erstellte Buchung
     */
    public Booking createBooking(Long userId, Long toolId, LocalDate startDate, 
                                LocalDate endDate, String notes) {
        // Entitäten laden
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Werkzeug nicht gefunden"));
        
        // Validierung
        validationService.validateBookingRequest(tool, startDate, endDate);
        
        // Buchung erstellen
        Booking booking = new Booking(user, tool, startDate, endDate);
        booking.setNotes(notes);
        
        Booking savedBooking = bookingRepository.save(booking);
        
        // Observer benachrichtigen
        notifyObservers(new BookingEvent(BookingEventType.CREATED, savedBooking));
        
        return savedBooking;
    }

    /**
     * Bestätigt eine Buchung
     * 
     * @param bookingId Buchungs-ID
     * @return Bestätigte Buchung
     */
    public Booking confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Buchung nicht gefunden"));
        
        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new RuntimeException("Nur ausstehende Buchungen können bestätigt werden");
        }
        
        // Verfügbarkeit nochmals prüfen
        validationService.validateToolAvailability(booking.getTool(), 
                                                  booking.getStartDate(), 
                                                  booking.getEndDate());
        
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking savedBooking = bookingRepository.save(booking);
        
        // Observer benachrichtigen
        notifyObservers(new BookingEvent(BookingEventType.CONFIRMED, savedBooking));
        
        return savedBooking;
    }

    /**
     * Storniert eine Buchung
     * 
     * @param bookingId Buchungs-ID
     * @param reason Stornierungsgrund
     * @return Stornierte Buchung
     */
    public Booking cancelBooking(Long bookingId, String reason) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Buchung nicht gefunden"));
        
        if (!booking.isCancellable()) {
            throw new RuntimeException("Buchung kann nicht storniert werden");
        }
        
        booking.cancel(reason);
        Booking savedBooking = bookingRepository.save(booking);
        
        // Observer benachrichtigen
        notifyObservers(new BookingEvent(BookingEventType.CANCELLED, savedBooking));
        
        return savedBooking;
    }

    /**
     * Startet eine Buchung (setzt Status auf ACTIVE)
     * 
     * @param bookingId Buchungs-ID
     * @return Gestartete Buchung
     */
    public Booking startBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Buchung nicht gefunden"));
        
        if (booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new RuntimeException("Nur bestätigte Buchungen können gestartet werden");
        }
        
        if (!booking.getStartDate().equals(LocalDate.now()) && 
            !booking.getStartDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Buchung kann erst am Startdatum gestartet werden");
        }
        
        booking.setStatus(Booking.BookingStatus.ACTIVE);
        Booking savedBooking = bookingRepository.save(booking);
        
        // Observer benachrichtigen
        notifyObservers(new BookingEvent(BookingEventType.STARTED, savedBooking));
        
        return savedBooking;
    }

    /**
     * Schließt eine Buchung ab
     * 
     * @param bookingId Buchungs-ID
     * @return Abgeschlossene Buchung
     */
    public Booking completeBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Buchung nicht gefunden"));
        
        if (booking.getStatus() != Booking.BookingStatus.ACTIVE) {
            throw new RuntimeException("Nur aktive Buchungen können abgeschlossen werden");
        }
        
        booking.setStatus(Booking.BookingStatus.COMPLETED);
        Booking savedBooking = bookingRepository.save(booking);
        
        // Observer benachrichtigen
        notifyObservers(new BookingEvent(BookingEventType.COMPLETED, savedBooking));
        
        return savedBooking;
    }

    // ===================================================================
    // Abfrage-Operationen
    // ===================================================================

    /**
     * Findet eine Buchung anhand der ID
     * 
     * @param id Buchungs-ID
     * @return Buchung
     */
    @Transactional(readOnly = true)
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    /**
     * Findet alle Buchungen eines Benutzers
     * 
     * @param userId Benutzer-ID
     * @return Liste der Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findBookingsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        return bookingRepository.findByUserWithToolOrderByCreatedAtDesc(user);
    }

    /**
     * Findet zukünftige Buchungen eines Benutzers
     * 
     * @param userId Benutzer-ID
     * @return Liste der zukünftigen Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findUpcomingBookings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        return bookingRepository.findUpcomingBookingsByUser(user);
    }

    /**
     * Findet aktuelle Buchungen eines Benutzers
     * 
     * @param userId Benutzer-ID
     * @return Liste der aktuellen Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findCurrentBookings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        return bookingRepository.findCurrentBookingsByUser(user);
    }

    /**
     * Findet vergangene Buchungen eines Benutzers
     * 
     * @param userId Benutzer-ID
     * @return Liste der vergangenen Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findPastBookings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        return bookingRepository.findPastBookingsByUser(user);
    }

    /**
     * Findet alle Buchungen für ein Werkzeug
     * 
     * @param toolId Werkzeug-ID
     * @return Liste der Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findBookingsByTool(Long toolId) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Werkzeug nicht gefunden"));
        return bookingRepository.findByToolOrderByStartDateAsc(tool);
    }

    /**
     * Prüft ob ein Werkzeug in einem Zeitraum verfügbar ist
     * 
     * @param toolId Werkzeug-ID
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @return true wenn verfügbar
     */
    @Transactional(readOnly = true)
    public boolean isToolAvailable(Long toolId, LocalDate startDate, LocalDate endDate) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Werkzeug nicht gefunden"));
        
        return bookingRepository.isToolAvailableInDateRange(tool, startDate, endDate);
    }

    // ===================================================================
    // Admin-Operationen
    // ===================================================================

    /**
     * Findet alle ausstehenden Buchungen
     * 
     * @return Liste der ausstehenden Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findPendingBookings() {
        return bookingRepository.findPendingBookings();
    }

    /**
     * Findet abgelaufene Buchungen
     * 
     * @return Liste der abgelaufenen Buchungen
     */
    @Transactional(readOnly = true)
    public List<Booking> findExpiredBookings() {
        return bookingRepository.findExpiredBookings();
    }

    /**
     * Verarbeitet abgelaufene Buchungen automatisch
     */
    public void processExpiredBookings() {
        List<Booking> expiredBookings = findExpiredBookings();
        
        for (Booking booking : expiredBookings) {
            booking.setStatus(Booking.BookingStatus.EXPIRED);
            bookingRepository.save(booking);
            
            // Observer benachrichtigen
            notifyObservers(new BookingEvent(BookingEventType.EXPIRED, booking));
        }
    }

    // ===================================================================
    // Statistiken
    // ===================================================================

    /**
     * Berechnet Buchungsstatistiken
     * 
     * @return Buchungsstatistiken
     */
    @Transactional(readOnly = true)
    public BookingStatistics getBookingStatistics() {
        long totalBookings = bookingRepository.count();
        long pendingBookings = bookingRepository.countByStatus(Booking.BookingStatus.PENDING);
        long confirmedBookings = bookingRepository.countByStatus(Booking.BookingStatus.CONFIRMED);
        long activeBookings = bookingRepository.countByStatus(Booking.BookingStatus.ACTIVE);
        long completedBookings = bookingRepository.countByStatus(Booking.BookingStatus.COMPLETED);
        long cancelledBookings = bookingRepository.countByStatus(Booking.BookingStatus.CANCELLED);
        
        return new BookingStatistics(totalBookings, pendingBookings, confirmedBookings, 
                                   activeBookings, completedBookings, cancelledBookings);
    }
}

// ===================================================================
// Observer Pattern Implementation
// ===================================================================

/**
 * Observer Interface für Buchungsevents
 */
interface BookingObserver {
    void onBookingEvent(BookingEvent event);
}

/**
 * Buchungsevent-Klasse
 */
class BookingEvent {
    private final BookingEventType type;
    private final Booking booking;
    private final String timestamp;
    
    public BookingEvent(BookingEventType type, Booking booking) {
        this.type = type;
        this.booking = booking;
        this.timestamp = java.time.LocalDateTime.now().toString();
    }
    
    // Getter
    public BookingEventType getType() { return type; }
    public Booking getBooking() { return booking; }
    public String getTimestamp() { return timestamp; }
}

/**
 * Buchungsevent-Typen
 */
enum BookingEventType {
    CREATED, CONFIRMED, STARTED, COMPLETED, CANCELLED, EXPIRED
}

/**
 * Observer für Buchungsbenachrichtigungen
 */
class BookingNotificationObserver implements BookingObserver {
    
    @Override
    public void onBookingEvent(BookingEvent event) {
        switch (event.getType()) {
            case CREATED:
                System.out.println("📅 Neue Buchung erstellt: " + event.getBooking().getId());
                break;
            case CONFIRMED:
                System.out.println("✅ Buchung bestätigt: " + event.getBooking().getId());
                break;
            case STARTED:
                System.out.println("🚀 Buchung gestartet: " + event.getBooking().getId());
                break;
            case COMPLETED:
                System.out.println("🏁 Buchung abgeschlossen: " + event.getBooking().getId());
                break;
            case CANCELLED:
                System.out.println("❌ Buchung storniert: " + event.getBooking().getId());
                break;
            case EXPIRED:
                System.out.println("⏰ Buchung abgelaufen: " + event.getBooking().getId());
                break;
        }
    }
}

/**
 * Observer für Buchungsstatistiken
 */
class BookingStatisticsObserver implements BookingObserver {
    
    @Override
    public void onBookingEvent(BookingEvent event) {
        // Hier könnten Statistiken aktualisiert werden
        System.out.println("📊 Statistiken aktualisiert für Event: " + event.getType());
    }
}

/**
 * Observer für Werkzeugverfügbarkeit
 */
class ToolAvailabilityObserver implements BookingObserver {
    
    private final ToolRepository toolRepository;
    
    public ToolAvailabilityObserver(ToolRepository toolRepository) {
        this.toolRepository = toolRepository;
    }
    
    @Override
    public void onBookingEvent(BookingEvent event) {
        Tool tool = event.getBooking().getTool();
        
        switch (event.getType()) {
            case CONFIRMED:
                // Werkzeug als nicht verfügbar markieren
                tool.setAvailable(false);
                toolRepository.save(tool);
                break;
            case COMPLETED:
            case CANCELLED:
            case EXPIRED:
                // Werkzeug wieder verfügbar machen
                tool.setAvailable(true);
                toolRepository.save(tool);
                break;
        }
    }
}

// ===================================================================
// Validierungs-Service
// ===================================================================

/**
 * Service für Buchungsvalidierung
 */
class BookingValidationService {
    
    private final BookingRepository bookingRepository;
    
    public BookingValidationService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }
    
    public void validateBookingRequest(Tool tool, LocalDate startDate, LocalDate endDate) {
        // Grundlegende Validierungen
        if (startDate == null || endDate == null) {
            throw new RuntimeException("Start- und Enddatum sind erforderlich");
        }
        
        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("Startdatum muss vor dem Enddatum liegen");
        }
        
        if (startDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("Startdatum darf nicht in der Vergangenheit liegen");
        }
        
        // Werkzeugverfügbarkeit prüfen
        validateToolAvailability(tool, startDate, endDate);
    }
    
    public void validateToolAvailability(Tool tool, LocalDate startDate, LocalDate endDate) {
        if (!tool.isAvailable()) {
            throw new RuntimeException("Werkzeug ist nicht verfügbar");
        }
        
        if (!bookingRepository.isToolAvailableInDateRange(tool, startDate, endDate)) {
            throw new RuntimeException("Werkzeug ist im gewählten Zeitraum bereits gebucht");
        }
    }
}

// ===================================================================
// Statistiken DTO
// ===================================================================

/**
 * Buchungsstatistiken DTO
 */
class BookingStatistics {
    private final long totalBookings;
    private final long pendingBookings;
    private final long confirmedBookings;
    private final long activeBookings;
    private final long completedBookings;
    private final long cancelledBookings;
    
    public BookingStatistics(long totalBookings, long pendingBookings, long confirmedBookings,
                           long activeBookings, long completedBookings, long cancelledBookings) {
        this.totalBookings = totalBookings;
        this.pendingBookings = pendingBookings;
        this.confirmedBookings = confirmedBookings;
        this.activeBookings = activeBookings;
        this.completedBookings = completedBookings;
        this.cancelledBookings = cancelledBookings;
    }
    
    // Getter
    public long getTotalBookings() { return totalBookings; }
    public long getPendingBookings() { return pendingBookings; }
    public long getConfirmedBookings() { return confirmedBookings; }
    public long getActiveBookings() { return activeBookings; }
    public long getCompletedBookings() { return completedBookings; }
    public long getCancelledBookings() { return cancelledBookings; }
    
    public double getCompletionRate() {
        return totalBookings > 0 ? (double) completedBookings / totalBookings * 100 : 0;
    }
    
    public double getCancellationRate() {
        return totalBookings > 0 ? (double) cancelledBookings / totalBookings * 100 : 0;
    }
}

