package com.leihtools.repository;

import com.leihtools.entity.Booking;
import com.leihtools.entity.Tool;
import com.leihtools.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * BookingRepository - Buchungs-Datenzugriff
 * 
 * Repository für Datenbankoperationen mit Booking-Entitäten.
 * Erweitert JpaRepository für Standard-CRUD-Operationen.
 *
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Findet alle Buchungen eines Benutzers
     * 
     * @param user Benutzer
     * @return Liste der Buchungen des Benutzers
     */
    List<Booking> findByUser(User user);

    /**
     * Findet alle Buchungen eines Benutzers sortiert nach Erstellungsdatum
     * 
     * @param user Benutzer
     * @return Liste der Buchungen des Benutzers (neueste zuerst)
     */
    List<Booking> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Findet alle Buchungen eines Benutzers mit eagerly geladenen Tools
     * 
     * @param user Benutzer
     * @return Liste der Buchungen des Benutzers mit Tools (neueste zuerst)
     */
    @Query("SELECT b FROM Booking b JOIN FETCH b.tool WHERE b.user = :user ORDER BY b.createdAt DESC")
    List<Booking> findByUserWithToolOrderByCreatedAtDesc(@Param("user") User user);

    /**
     * Findet alle Buchungen für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Liste der Buchungen für das Werkzeug
     */
    List<Booking> findByTool(Tool tool);

    /**
     * Findet alle Buchungen für ein Werkzeug sortiert nach Startdatum
     * 
     * @param tool Werkzeug
     * @return Liste der Buchungen für das Werkzeug (chronologisch)
     */
    List<Booking> findByToolOrderByStartDateAsc(Tool tool);

    /**
     * Findet Buchungen nach Status
     * 
     * @param status Buchungsstatus
     * @return Liste der Buchungen mit dem Status
     */
    List<Booking> findByStatus(Booking.BookingStatus status);

    /**
     * Findet aktive Buchungen (bestätigt oder aktiv)
     * 
     * @return Liste der aktiven Buchungen
     */
    @Query("SELECT b FROM Booking b WHERE b.status IN ('CONFIRMED', 'ACTIVE')")
    List<Booking> findActiveBookings();

    /**
     * Findet ausstehende Buchungen
     * 
     * @return Liste der ausstehenden Buchungen
     */
    List<Booking> findByStatusOrderByCreatedAtAsc(Booking.BookingStatus status);

    /**
     * Findet Buchungen in einem Datumsbereich
     * 
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @return Liste der Buchungen im Zeitraum
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.startDate <= :endDate AND b.endDate >= :startDate
        """)
    List<Booking> findBookingsInDateRange(@Param("startDate") LocalDate startDate, 
                                         @Param("endDate") LocalDate endDate);

    /**
     * Prüft ob ein Werkzeug in einem Zeitraum verfügbar ist
     * 
     * @param tool Werkzeug
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @return true wenn verfügbar (keine überschneidenden Buchungen)
     */
    @Query("""
        SELECT COUNT(b) = 0 FROM Booking b 
        WHERE b.tool = :tool 
        AND b.status IN ('CONFIRMED', 'ACTIVE')
        AND b.startDate <= :endDate 
        AND b.endDate >= :startDate
        """)
    boolean isToolAvailableInDateRange(@Param("tool") Tool tool,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    /**
     * Findet überschneidende Buchungen für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @return Liste der überschneidenden Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.tool = :tool 
        AND b.status IN ('CONFIRMED', 'ACTIVE')
        AND b.startDate <= :endDate 
        AND b.endDate >= :startDate
        """)
    List<Booking> findOverlappingBookings(@Param("tool") Tool tool,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * Findet Buchungen eines Benutzers nach Status
     * 
     * @param user Benutzer
     * @param status Status
     * @return Liste der Buchungen
     */
    List<Booking> findByUserAndStatus(User user, Booking.BookingStatus status);

    /**
     * Findet zukünftige Buchungen eines Benutzers
     * 
     * @param user Benutzer
     * @return Liste der zukünftigen Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.user = :user 
        AND b.startDate > CURRENT_DATE
        AND b.status IN ('CONFIRMED', 'ACTIVE')
        ORDER BY b.startDate ASC
        """)
    List<Booking> findUpcomingBookingsByUser(@Param("user") User user);

    /**
     * Findet vergangene Buchungen eines Benutzers
     * 
     * @param user Benutzer
     * @return Liste der vergangenen Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.user = :user 
        AND b.endDate < CURRENT_DATE
        ORDER BY b.endDate DESC
        """)
    List<Booking> findPastBookingsByUser(@Param("user") User user);

    /**
     * Findet aktuelle Buchungen eines Benutzers (heute aktiv)
     * 
     * @param user Benutzer
     * @return Liste der aktuellen Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.user = :user 
        AND b.startDate <= CURRENT_DATE 
        AND b.endDate >= CURRENT_DATE
        AND b.status IN ('CONFIRMED', 'ACTIVE')
        """)
    List<Booking> findCurrentBookingsByUser(@Param("user") User user);

    /**
     * Findet Buchungen, die heute starten
     * 
     * @return Liste der heute startenden Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.startDate = CURRENT_DATE
        AND b.status = 'CONFIRMED'
        """)
    List<Booking> findBookingsStartingToday();

    /**
     * Findet Buchungen, die heute enden
     * 
     * @return Liste der heute endenden Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.endDate = CURRENT_DATE
        AND b.status = 'ACTIVE'
        """)
    List<Booking> findBookingsEndingToday();

    /**
     * Findet abgelaufene Buchungen (sollten abgeschlossen werden)
     * 
     * @return Liste der abgelaufenen Buchungen
     */
    @Query("""
        SELECT b FROM Booking b 
        WHERE b.endDate < CURRENT_DATE
        AND b.status IN ('CONFIRMED', 'ACTIVE')
        """)
    List<Booking> findExpiredBookings();

    /**
     * Findet Buchungen nach Erstellungsdatum
     * 
     * @param date Datum
     * @return Liste der Buchungen
     */
    List<Booking> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Findet kürzlich erstellte Buchungen
     * 
     * @param since Datum seit wann
     * @return Liste der kürzlich erstellten Buchungen
     */
    List<Booking> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    /**
     * Zählt Buchungen nach Status
     * 
     * @param status Status
     * @return Anzahl der Buchungen
     */
    long countByStatus(Booking.BookingStatus status);

    /**
     * Zählt Buchungen eines Benutzers
     * 
     * @param user Benutzer
     * @return Anzahl der Buchungen
     */
    long countByUser(User user);

    /**
     * Zählt Buchungen für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Anzahl der Buchungen
     */
    long countByTool(Tool tool);

    /**
     * Statistik: Buchungen pro Monat
     * 
     * @return Liste mit Buchungsstatistiken
     */
    @Query(value = """
        SELECT 
            YEAR(created_at) as year,
            MONTH(created_at) as month,
            COUNT(*) as count,
            SUM(total_amount) as total_revenue
        FROM bookings 
        GROUP BY YEAR(created_at), MONTH(created_at)
        ORDER BY year DESC, month DESC
        """, nativeQuery = true)
    List<Object[]> getBookingStatisticsByMonth();

    /**
     * Statistik: Beliebteste Werkzeuge nach Buchungsanzahl
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der beliebtesten Werkzeuge
     */
    @Query(value = """
        SELECT 
            t.id,
            t.name,
            COUNT(b.id) as booking_count,
            SUM(b.total_amount) as total_revenue
        FROM tools t
        LEFT JOIN bookings b ON t.id = b.tool_id
        GROUP BY t.id, t.name
        ORDER BY booking_count DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> getMostBookedTools(@Param("limit") int limit);

    /**
     * Statistik: Aktivste Benutzer nach Buchungsanzahl
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der aktivsten Benutzer
     */
    @Query(value = """
        SELECT 
            u.id,
            u.name,
            u.email,
            COUNT(b.id) as booking_count,
            SUM(b.total_amount) as total_spent
        FROM users u
        LEFT JOIN bookings b ON u.id = b.user_id
        GROUP BY u.id, u.name, u.email
        ORDER BY booking_count DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> getMostActiveUsers(@Param("limit") int limit);

    /**
     * Findet Buchungen mit Zahlungsproblemen
     * 
     * @return Liste der Buchungen ohne Zahlung oder mit fehlgeschlagener Zahlung
     */
    @Query("""
        SELECT b FROM Booking b 
        LEFT JOIN b.payment p
        WHERE b.status = 'CONFIRMED'
        AND (p IS NULL OR p.status IN ('FAILED', 'CANCELLED'))
        """)
    List<Booking> findBookingsWithPaymentIssues();

    // Custom Default Methods für häufige Operationen

    /**
     * Findet kürzlich erstellte Buchungen (Standard: 7 Tage)
     * 
     * @return Liste der kürzlich erstellten Buchungen
     */
    default List<Booking> findRecentBookings() {
        return findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime.now().minusDays(7));
    }

    /**
     * Findet ausstehende Buchungen (chronologisch sortiert)
     * 
     * @return Liste der ausstehenden Buchungen
     */
    default List<Booking> findPendingBookings() {
        return findByStatusOrderByCreatedAtAsc(Booking.BookingStatus.PENDING);
    }

    /**
     * Findet bestätigte Buchungen
     * 
     * @return Liste der bestätigten Buchungen
     */
    default List<Booking> findConfirmedBookings() {
        return findByStatus(Booking.BookingStatus.CONFIRMED);
    }

    /**
     * Findet die Top 10 meist gebuchten Werkzeuge
     * 
     * @return Liste der meist gebuchten Werkzeuge
     */
    default List<Object[]> getTop10MostBookedTools() {
        return getMostBookedTools(10);
    }

    /**
     * Findet die Top 10 aktivsten Benutzer
     * 
     * @return Liste der aktivsten Benutzer
     */
    default List<Object[]> getTop10MostActiveUsers() {
        return getMostActiveUsers(10);
    }

    /**
     * Prüft ob ein Benutzer bereits eine Buchung für ein Werkzeug hat
     * 
     * @param user Benutzer
     * @param tool Werkzeug
     * @return true wenn bereits eine Buchung existiert
     */
    default boolean hasUserBookedTool(User user, Tool tool) {
        return !findByUserAndTool(user, tool).isEmpty();
    }

    /**
     * Findet Buchungen eines Benutzers für ein bestimmtes Werkzeug
     * 
     * @param user Benutzer
     * @param tool Werkzeug
     * @return Liste der Buchungen
     */
    List<Booking> findByUserAndTool(User user, Tool tool);
}

