package com.leihtools.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Booking Entity - Buchungs-Entität
 * 
 * Repräsentiert eine Buchung/Reservierung eines Werkzeugs durch einen Benutzer.
 *
 */
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Startdatum ist erforderlich")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Enddatum ist erforderlich")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", length = 255)
    private String cancellationReason;

    // Beziehungen zu anderen Entitäten
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tool_id", nullable = false)
    private Tool tool;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Payment payment;

    /**
     * Buchungsstatus Enumeration
     * 
     * Implementiert State Pattern für Statusübergänge
     */
    public enum BookingStatus {
        PENDING("Ausstehend"),
        CONFIRMED("Bestätigt"),
        ACTIVE("Aktiv"),
        COMPLETED("Abgeschlossen"),
        CANCELLED("Storniert"),
        EXPIRED("Abgelaufen");

        private final String displayName;

        BookingStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        /**
         * Prüft ob ein Statusübergang erlaubt ist
         * 
         * @param newStatus Neuer Status
         * @return true wenn Übergang erlaubt ist
         */
        public boolean canTransitionTo(BookingStatus newStatus) {
            return switch (this) {
                case PENDING -> newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == EXPIRED;
                case CONFIRMED -> newStatus == ACTIVE || newStatus == CANCELLED;
                case ACTIVE -> newStatus == COMPLETED || newStatus == CANCELLED;
                case COMPLETED, CANCELLED, EXPIRED -> false; // Endstatus
            };
        }
    }

    // Konstruktoren
    public Booking() {
        this.createdAt = LocalDateTime.now();
    }

    public Booking(User user, Tool tool, LocalDate startDate, LocalDate endDate) {
        this();
        this.user = user;
        this.tool = tool;
        this.startDate = startDate;
        this.endDate = endDate;
        calculateTotalAmount();
    }

    // JPA Lifecycle Callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        calculateTotalAmount();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getter und Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
        calculateTotalAmount();
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
        calculateTotalAmount();
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        if (this.status != null && !this.status.canTransitionTo(status)) {
            throw new IllegalStateException(
                String.format("Statusübergang von %s zu %s ist nicht erlaubt", 
                             this.status, status));
        }
        this.status = status;
        
        // Automatische Zeitstempel setzen
        switch (status) {
            case CONFIRMED -> this.confirmedAt = LocalDateTime.now();
            case CANCELLED -> this.cancelledAt = LocalDateTime.now();
        }
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Tool getTool() {
        return tool;
    }

    public void setTool(Tool tool) {
        this.tool = tool;
        calculateTotalAmount();
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    // Utility Methods

    /**
     * Berechnet die Anzahl der Buchungstage
     * 
     * @return Anzahl der Tage
     */
    public long getDurationInDays() {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(startDate, endDate) + 1; // +1 für inklusiven Zeitraum
    }

    /**
     * Berechnet den Gesamtbetrag basierend auf Werkzeugpreis und Dauer
     */
    public void calculateTotalAmount() {
        if (tool != null && tool.getDailyRate() != null && startDate != null && endDate != null) {
            long days = getDurationInDays();
            this.totalAmount = tool.getDailyRate().multiply(BigDecimal.valueOf(days));
        }
    }

    /**
     * Prüft ob die Buchung aktiv ist (bestätigt und im Zeitraum)
     * 
     * @return true wenn aktiv
     */
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return status == BookingStatus.CONFIRMED || status == BookingStatus.ACTIVE &&
               !startDate.isAfter(today) && !endDate.isBefore(today);
    }

    /**
     * Prüft ob die Buchung stornierbar ist
     * 
     * @return true wenn stornierbar
     */
    public boolean isCancellable() {
        return status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED;
    }

    /**
     * Prüft ob die Buchung in der Vergangenheit liegt
     * 
     * @return true wenn vergangen
     */
    public boolean isPast() {
        return endDate != null && endDate.isBefore(LocalDate.now());
    }

    /**
     * Prüft ob die Buchung in der Zukunft liegt
     * 
     * @return true wenn zukünftig
     */
    public boolean isFuture() {
        return startDate != null && startDate.isAfter(LocalDate.now());
    }

    /**
     * Storniert die Buchung mit Grund
     * 
     * @param reason Stornierungsgrund
     */
    public void cancel(String reason) {
        if (!isCancellable()) {
            throw new IllegalStateException("Buchung kann nicht storniert werden");
        }
        this.status = BookingStatus.CANCELLED;
        this.cancelledAt = LocalDateTime.now();
        this.cancellationReason = reason;
    }

    /**
     * Gibt den Gesamtpreis der Buchung zurück
     * 
     * @return Gesamtpreis
     */
    public BigDecimal getTotalPrice() {
        return totalAmount;
    }

    // equals, hashCode und toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Booking booking = (Booking) o;
        return Objects.equals(id, booking.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", user=" + (user != null ? user.getName() : "null") +
                ", tool=" + (tool != null ? tool.getName() : "null") +
                ", createdAt=" + createdAt +
                '}';
    }
}

