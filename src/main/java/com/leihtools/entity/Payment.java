package com.leihtools.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Payment Entity - Zahlungs-Entität
 * 
 * Repräsentiert eine Zahlung für eine Buchung.
 *
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Betrag ist erforderlich")
    @DecimalMin(value = "0.01", message = "Betrag muss größer als 0 sein")
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "transaction_id", length = 100)
    private String transactionId;

    @Column(name = "payment_reference", length = 100)
    private String paymentReference;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "failed_at")
    private LocalDateTime failedAt;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_reason", length = 255)
    private String refundReason;

    // Beziehung zur Buchung (One-to-One)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /**
     * Zahlungsmethoden Enumeration
     */
    public enum PaymentMethod {
        CREDIT_CARD("Kreditkarte"),
        DEBIT_CARD("EC-Karte"),
        PAYPAL("PayPal"),
        BANK_TRANSFER("Banküberweisung"),
        CASH("Bargeld"),
        SEPA("SEPA-Lastschrift");

        private final String displayName;

        PaymentMethod(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Zahlungsstatus Enumeration
     * 
     * Implementiert State Pattern für Statusübergänge
     */
    public enum PaymentStatus {
        PENDING("Ausstehend"),
        PROCESSING("In Bearbeitung"),
        COMPLETED("Abgeschlossen"),
        FAILED("Fehlgeschlagen"),
        CANCELLED("Storniert"),
        REFUNDED("Erstattet"),
        PARTIALLY_REFUNDED("Teilweise erstattet");

        private final String displayName;

        PaymentStatus(String displayName) {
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
        public boolean canTransitionTo(PaymentStatus newStatus) {
            return switch (this) {
                case PENDING -> newStatus == PROCESSING || newStatus == CANCELLED || newStatus == FAILED;
                case PROCESSING -> newStatus == COMPLETED || newStatus == FAILED || newStatus == CANCELLED;
                case COMPLETED -> newStatus == REFUNDED || newStatus == PARTIALLY_REFUNDED;
                case FAILED, CANCELLED -> newStatus == PENDING; // Retry möglich
                case REFUNDED, PARTIALLY_REFUNDED -> false; // Endstatus
            };
        }
    }

    // Konstruktoren
    public Payment() {
        this.createdAt = LocalDateTime.now();
    }

    public Payment(Booking booking, BigDecimal amount, PaymentMethod paymentMethod) {
        this();
        this.booking = booking;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    // JPA Lifecycle Callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getter und Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        if (this.status != null && !this.status.canTransitionTo(status)) {
            throw new IllegalStateException(
                String.format("Statusübergang von %s zu %s ist nicht erlaubt", 
                             this.status, status));
        }
        this.status = status;
        
        // Automatische Zeitstempel setzen
        switch (status) {
            case COMPLETED -> this.paidAt = LocalDateTime.now();
            case FAILED -> this.failedAt = LocalDateTime.now();
            case REFUNDED -> this.refundedAt = LocalDateTime.now();
        }
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getFailedAt() {
        return failedAt;
    }

    public void setFailedAt(LocalDateTime failedAt) {
        this.failedAt = failedAt;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public LocalDateTime getRefundedAt() {
        return refundedAt;
    }

    public void setRefundedAt(LocalDateTime refundedAt) {
        this.refundedAt = refundedAt;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public String getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(String refundReason) {
        this.refundReason = refundReason;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    // Utility Methods

    /**
     * Prüft ob die Zahlung erfolgreich war
     * 
     * @return true wenn bezahlt
     */
    public boolean isPaid() {
        return status == PaymentStatus.COMPLETED;
    }

    /**
     * Prüft ob die Zahlung fehlgeschlagen ist
     * 
     * @return true wenn fehlgeschlagen
     */
    public boolean isFailed() {
        return status == PaymentStatus.FAILED;
    }

    /**
     * Prüft ob die Zahlung ausstehend ist
     * 
     * @return true wenn ausstehend
     */
    public boolean isPending() {
        return status == PaymentStatus.PENDING || status == PaymentStatus.PROCESSING;
    }

    /**
     * Prüft ob die Zahlung erstattet wurde
     * 
     * @return true wenn erstattet
     */
    public boolean isRefunded() {
        return status == PaymentStatus.REFUNDED || status == PaymentStatus.PARTIALLY_REFUNDED;
    }

    /**
     * Markiert die Zahlung als erfolgreich
     * 
     * @param transactionId Transaktions-ID
     */
    public void markAsPaid(String transactionId) {
        this.transactionId = transactionId;
        setStatus(PaymentStatus.COMPLETED);
    }

    /**
     * Markiert die Zahlung als fehlgeschlagen
     * 
     * @param reason Grund für das Fehlschlagen
     */
    public void markAsFailed(String reason) {
        this.failureReason = reason;
        setStatus(PaymentStatus.FAILED);
    }

    /**
     * Erstattet die Zahlung vollständig
     * 
     * @param reason Grund für die Erstattung
     */
    public void refund(String reason) {
        if (!isPaid()) {
            throw new IllegalStateException("Nur bezahlte Zahlungen können erstattet werden");
        }
        this.refundAmount = this.amount;
        this.refundReason = reason;
        setStatus(PaymentStatus.REFUNDED);
    }

    /**
     * Erstattet die Zahlung teilweise
     * 
     * @param amount Erstattungsbetrag
     * @param reason Grund für die Erstattung
     */
    public void partialRefund(BigDecimal amount, String reason) {
        if (!isPaid()) {
            throw new IllegalStateException("Nur bezahlte Zahlungen können erstattet werden");
        }
        if (amount.compareTo(this.amount) > 0) {
            throw new IllegalArgumentException("Erstattungsbetrag kann nicht größer als der ursprüngliche Betrag sein");
        }
        this.refundAmount = amount;
        this.refundReason = reason;
        setStatus(PaymentStatus.PARTIALLY_REFUNDED);
    }

    /**
     * Berechnet den verbleibenden Betrag nach Erstattung
     * 
     * @return Verbleibender Betrag
     */
    public BigDecimal getRemainingAmount() {
        if (refundAmount == null) {
            return amount;
        }
        return amount.subtract(refundAmount);
    }

    // equals, hashCode und toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return Objects.equals(id, payment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", amount=" + amount +
                ", paymentMethod=" + paymentMethod +
                ", status=" + status +
                ", transactionId='" + transactionId + '\'' +
                ", booking=" + (booking != null ? booking.getId() : "null") +
                ", createdAt=" + createdAt +
                '}';
    }
}

