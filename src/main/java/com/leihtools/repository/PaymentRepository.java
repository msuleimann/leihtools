package com.leihtools.repository;

import com.leihtools.entity.Booking;
import com.leihtools.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PaymentRepository - Zahlungs-Datenzugriff
 * 
 * Repository für Datenbankoperationen mit Payment-Entitäten.
 * Erweitert JpaRepository für Standard-CRUD-Operationen.
 * 
 *
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Findet eine Zahlung für eine bestimmte Buchung
     * 
     * @param booking Buchung
     * @return Optional mit der Zahlung oder leer
     */
    Optional<Payment> findByBooking(Booking booking);

    /**
     * Findet Zahlungen nach Status
     * 
     * @param status Zahlungsstatus
     * @return Liste der Zahlungen mit dem Status
     */
    List<Payment> findByStatus(Payment.PaymentStatus status);

    /**
     * Findet Zahlungen nach Zahlungsmethode
     * 
     * @param paymentMethod Zahlungsmethode
     * @return Liste der Zahlungen mit der Methode
     */
    List<Payment> findByPaymentMethod(Payment.PaymentMethod paymentMethod);

    /**
     * Findet Zahlungen nach Status sortiert nach Erstellungsdatum
     * 
     * @param status Zahlungsstatus
     * @return Liste der Zahlungen (neueste zuerst)
     */
    List<Payment> findByStatusOrderByCreatedAtDesc(Payment.PaymentStatus status);

    /**
     * Findet ausstehende Zahlungen
     * 
     * @return Liste der ausstehenden Zahlungen
     */
    default List<Payment> findPendingPayments() {
        return findByStatus(Payment.PaymentStatus.PENDING);
    }

    /**
     * Findet abgeschlossene Zahlungen
     * 
     * @return Liste der abgeschlossenen Zahlungen
     */
    default List<Payment> findCompletedPayments() {
        return findByStatus(Payment.PaymentStatus.COMPLETED);
    }

    /**
     * Findet fehlgeschlagene Zahlungen
     * 
     * @return Liste der fehlgeschlagenen Zahlungen
     */
    default List<Payment> findFailedPayments() {
        return findByStatus(Payment.PaymentStatus.FAILED);
    }

    /**
     * Findet eine Zahlung anhand der Transaktions-ID
     * 
     * @param transactionId Transaktions-ID
     * @return Optional mit der Zahlung oder leer
     */
    Optional<Payment> findByTransactionId(String transactionId);

    /**
     * Findet eine Zahlung anhand der Zahlungsreferenz
     * 
     * @param paymentReference Zahlungsreferenz
     * @return Optional mit der Zahlung oder leer
     */
    Optional<Payment> findByPaymentReference(String paymentReference);

    /**
     * Findet Zahlungen in einem Betragbereich
     * 
     * @param minAmount Mindestbetrag
     * @param maxAmount Höchstbetrag
     * @return Liste der Zahlungen im Betragsbereich
     */
    List<Payment> findByAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);

    /**
     * Findet Zahlungen über einem bestimmten Betrag
     * 
     * @param amount Mindestbetrag
     * @return Liste der Zahlungen über dem Betrag
     */
    List<Payment> findByAmountGreaterThan(BigDecimal amount);

    /**
     * Findet Zahlungen unter einem bestimmten Betrag
     * 
     * @param amount Höchstbetrag
     * @return Liste der Zahlungen unter dem Betrag
     */
    List<Payment> findByAmountLessThan(BigDecimal amount);

    /**
     * Findet Zahlungen nach Erstellungsdatum
     * 
     * @param date Datum
     * @return Liste der Zahlungen nach dem Datum
     */
    List<Payment> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Findet Zahlungen vor einem bestimmten Datum
     * 
     * @param date Datum
     * @return Liste der Zahlungen vor dem Datum
     */
    List<Payment> findByCreatedAtBefore(LocalDateTime date);

    /**
     * Findet Zahlungen in einem Zeitraum
     * 
     * @param startDate Startdatum
     * @param endDate Enddatum
     * @return Liste der Zahlungen im Zeitraum
     */
    List<Payment> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Findet kürzlich erstellte Zahlungen
     * 
     * @param since Datum seit wann
     * @return Liste der kürzlich erstellten Zahlungen
     */
    List<Payment> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    /**
     * Findet Zahlungen, die heute bezahlt wurden
     * 
     * @return Liste der heute bezahlten Zahlungen
     */
    @Query("""
        SELECT p FROM Payment p 
        WHERE p.paidAt >= :startOfDay
        AND p.paidAt < :endOfDay
        AND p.status = 'COMPLETED'
        """)
    List<Payment> findPaymentsPaidToday(@Param("startOfDay") LocalDateTime startOfDay, 
                                       @Param("endOfDay") LocalDateTime endOfDay);

    /**
     * Findet überfällige Zahlungen (ausstehend und älter als X Tage)
     * 
     * @param cutoffDate Stichtag
     * @return Liste der überfälligen Zahlungen
     */
    @Query("""
        SELECT p FROM Payment p 
        WHERE p.status IN ('PENDING', 'PROCESSING')
        AND p.createdAt < :cutoffDate
        """)
    List<Payment> findOverduePayments(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Findet erstattete Zahlungen
     * 
     * @return Liste der erstatteten Zahlungen
     */
    @Query("""
        SELECT p FROM Payment p 
        WHERE p.status IN ('REFUNDED', 'PARTIALLY_REFUNDED')
        ORDER BY p.refundedAt DESC
        """)
    List<Payment> findRefundedPayments();

    /**
     * Findet Zahlungen mit Erstattungen
     * 
     * @return Liste der Zahlungen mit Erstattungen
     */
    @Query("""
        SELECT p FROM Payment p 
        WHERE p.refundAmount IS NOT NULL 
        AND p.refundAmount > 0
        """)
    List<Payment> findPaymentsWithRefunds();

    /**
     * Zählt Zahlungen nach Status
     * 
     * @param status Zahlungsstatus
     * @return Anzahl der Zahlungen
     */
    long countByStatus(Payment.PaymentStatus status);

    /**
     * Zählt Zahlungen nach Zahlungsmethode
     * 
     * @param paymentMethod Zahlungsmethode
     * @return Anzahl der Zahlungen
     */
    long countByPaymentMethod(Payment.PaymentMethod paymentMethod);

    /**
     * Berechnet die Gesamtsumme aller abgeschlossenen Zahlungen
     * 
     * @return Gesamtsumme der abgeschlossenen Zahlungen
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED'")
    BigDecimal calculateTotalCompletedPayments();

    /**
     * Berechnet die Gesamtsumme der Erstattungen
     * 
     * @return Gesamtsumme der Erstattungen
     */
    @Query("SELECT SUM(p.refundAmount) FROM Payment p WHERE p.refundAmount IS NOT NULL")
    BigDecimal calculateTotalRefunds();

    /**
     * Berechnet den Netto-Umsatz (Zahlungen minus Erstattungen)
     * 
     * @return Netto-Umsatz
     */
    @Query("""
        SELECT 
            COALESCE(SUM(CASE WHEN p.status = 'COMPLETED' THEN p.amount ELSE 0 END), 0) -
            COALESCE(SUM(CASE WHEN p.refundAmount IS NOT NULL THEN p.refundAmount ELSE 0 END), 0)
        FROM Payment p
        """)
    BigDecimal calculateNetRevenue();

    /**
     * Statistik: Zahlungen pro Monat
     * 
     * @return Liste mit Zahlungsstatistiken
     */
    @Query(value = """
        SELECT 
            YEAR(created_at) as year,
            MONTH(created_at) as month,
            COUNT(*) as payment_count,
            SUM(CASE WHEN status = 'COMPLETED' THEN amount ELSE 0 END) as total_amount,
            COUNT(CASE WHEN status = 'COMPLETED' THEN 1 END) as successful_count,
            COUNT(CASE WHEN status = 'FAILED' THEN 1 END) as failed_count
        FROM payments 
        GROUP BY YEAR(created_at), MONTH(created_at)
        ORDER BY year DESC, month DESC
        """, nativeQuery = true)
    List<Object[]> getPaymentStatisticsByMonth();

    /**
     * Statistik: Zahlungen nach Zahlungsmethode
     * 
     * @return Liste mit Zahlungsmethoden-Statistiken
     */
    @Query(value = """
        SELECT 
            payment_method,
            COUNT(*) as payment_count,
            SUM(CASE WHEN status = 'COMPLETED' THEN amount ELSE 0 END) as total_amount,
            AVG(CASE WHEN status = 'COMPLETED' THEN amount ELSE NULL END) as avg_amount
        FROM payments 
        GROUP BY payment_method
        ORDER BY payment_count DESC
        """, nativeQuery = true)
    List<Object[]> getPaymentStatisticsByMethod();

    /**
     * Findet die größten Zahlungen
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der größten Zahlungen
     */
    @Query("""
        SELECT p FROM Payment p 
        WHERE p.status = 'COMPLETED'
        ORDER BY p.amount DESC
        """)
    List<Payment> findLargestPayments(@Param("limit") int limit);

    /**
     * Findet Zahlungen für einen bestimmten Benutzer (über Buchung)
     * 
     * @param userId Benutzer-ID
     * @return Liste der Zahlungen des Benutzers
     */
    @Query("""
        SELECT p FROM Payment p 
        JOIN p.booking b 
        WHERE b.user.id = :userId
        ORDER BY p.createdAt DESC
        """)
    List<Payment> findPaymentsByUserId(@Param("userId") Long userId);

    /**
     * Findet Zahlungen für ein bestimmtes Werkzeug (über Buchung)
     * 
     * @param toolId Werkzeug-ID
     * @return Liste der Zahlungen für das Werkzeug
     */
    @Query("""
        SELECT p FROM Payment p 
        JOIN p.booking b 
        WHERE b.tool.id = :toolId
        ORDER BY p.createdAt DESC
        """)
    List<Payment> findPaymentsByToolId(@Param("toolId") Long toolId);

    /**
     * Berechnet die durchschnittliche Zahlungsdauer (von Erstellung bis Bezahlung)
     * 
     * @return Durchschnittliche Zahlungsdauer in Stunden
     */
    @Query(value = """
        SELECT AVG(TIMESTAMPDIFF(HOUR, created_at, paid_at))
        FROM payments 
        WHERE status = 'COMPLETED' 
        AND paid_at IS NOT NULL
        """, nativeQuery = true)
    Double calculateAveragePaymentDurationInHours();

    /**
     * Findet Zahlungen mit Problemen (fehlgeschlagen oder überfällig)
     * 
     * @return Liste der problematischen Zahlungen
     */
    @Query("""
        SELECT p FROM Payment p 
        WHERE p.status = 'FAILED'
        OR (p.status IN ('PENDING', 'PROCESSING') AND p.createdAt < :cutoffDate)
        ORDER BY p.createdAt ASC
        """)
    List<Payment> findProblematicPayments(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Custom Default Methods für häufige Operationen

    /**
     * Findet kürzlich erstellte Zahlungen (Standard: 7 Tage)
     * 
     * @return Liste der kürzlich erstellten Zahlungen
     */
    default List<Payment> findRecentPayments() {
        return findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime.now().minusDays(7));
    }

    /**
     * Findet Zahlungen, die heute bezahlt wurden (Convenience-Methode)
     * 
     * @return Liste der heute bezahlten Zahlungen
     */
    default List<Payment> findPaymentsPaidToday() {
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return findPaymentsPaidToday(startOfDay, endOfDay);
    }

    /**
     * Findet überfällige Zahlungen (Standard: 3 Tage)
     * 
     * @return Liste der überfälligen Zahlungen
     */
    default List<Payment> findOverduePayments() {
        return findOverduePayments(LocalDateTime.now().minusDays(3));
    }

    /**
     * Findet die Top 10 größten Zahlungen
     * 
     * @return Liste der größten Zahlungen
     */
    default List<Payment> findTop10LargestPayments() {
        return findLargestPayments(10);
    }

    /**
     * Findet problematische Zahlungen (Standard: 1 Tag überfällig)
     * 
     * @return Liste der problematischen Zahlungen
     */
    default List<Payment> findProblematicPayments() {
        return findProblematicPayments(LocalDateTime.now().minusDays(1));
    }

    /**
     * Berechnet die Erfolgsquote der Zahlungen
     * 
     * @return Erfolgsquote als Prozentsatz (0.0 - 1.0)
     */
    default double calculatePaymentSuccessRate() {
        long totalPayments = count();
        if (totalPayments == 0) return 0.0;
        
        long successfulPayments = countByStatus(Payment.PaymentStatus.COMPLETED);
        return (double) successfulPayments / totalPayments;
    }

    /**
     * Prüft ob eine Zahlung für eine Buchung existiert
     * 
     * @param booking Buchung
     * @return true wenn Zahlung existiert
     */
    default boolean existsByBooking(Booking booking) {
        return findByBooking(booking).isPresent();
    }
}

