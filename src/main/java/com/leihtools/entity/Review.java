package com.leihtools.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Review Entity - Bewertungs-Entität
 * 
 * Repräsentiert eine Bewertung eines Werkzeugs durch einen Benutzer.
 * 
 * Design Patterns:
 * 1. Entity Pattern - JPA Entity für Datenpersistierung
 * 2. Value Object Pattern - Rating als unveränderlicher Wert
 * 3. Observer Pattern - Kann für Benachrichtigungen bei neuen Bewertungen verwendet werden
 * 
 * @author LeihTools Team
 */
@Entity
@Table(name = "reviews",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"user_id", "tool_id"})
       })
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Bewertung ist erforderlich")
    @Min(value = 1, message = "Bewertung muss mindestens 1 Stern sein")
    @Max(value = 5, message = "Bewertung darf maximal 5 Sterne sein")
    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Size(max = 1000, message = "Kommentar darf maximal 1000 Zeichen lang sein")
    @Column(name = "comment", length = 1000)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "helpful_count", nullable = false)
    private Integer helpfulCount = 0;

    @Column(name = "verified_purchase", nullable = false)
    private Boolean verifiedPurchase = false;

    // Beziehungen zu anderen Entitäten
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tool_id", nullable = false)
    private Tool tool;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    // Konstruktoren
    public Review() {
        this.createdAt = LocalDateTime.now();
    }

    public Review(User user, Tool tool, Integer rating) {
        this();
        this.user = user;
        this.tool = tool;
        this.rating = rating;
    }

    public Review(User user, Tool tool, Integer rating, String comment) {
        this(user, tool, rating);
        this.comment = comment;
    }

    public Review(User user, Tool tool, Integer rating, String comment, Booking booking) {
        this(user, tool, rating, comment);
        this.booking = booking;
        this.verifiedPurchase = true;
    }

    // JPA Lifecycle Callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        
        // Prüfen ob es sich um eine verifizierte Buchung handelt
        if (booking != null) {
            this.verifiedPurchase = true;
        }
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

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Bewertung muss zwischen 1 und 5 Sternen liegen");
        }
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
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

    public Integer getHelpfulCount() {
        return helpfulCount;
    }

    public void setHelpfulCount(Integer helpfulCount) {
        this.helpfulCount = helpfulCount;
    }

    public Boolean getVerifiedPurchase() {
        return verifiedPurchase;
    }

    public void setVerifiedPurchase(Boolean verifiedPurchase) {
        this.verifiedPurchase = verifiedPurchase;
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
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
        if (booking != null) {
            this.verifiedPurchase = true;
        }
    }

    // Utility Methods

    /**
     * Prüft ob die Bewertung positiv ist (4-5 Sterne)
     * 
     * @return true wenn positiv
     */
    public boolean isPositive() {
        return rating != null && rating >= 4;
    }

    /**
     * Prüft ob die Bewertung negativ ist (1-2 Sterne)
     * 
     * @return true wenn negativ
     */
    public boolean isNegative() {
        return rating != null && rating <= 2;
    }

    /**
     * Prüft ob die Bewertung neutral ist (3 Sterne)
     * 
     * @return true wenn neutral
     */
    public boolean isNeutral() {
        return rating != null && rating == 3;
    }

    /**
     * Gibt die Bewertung als Sterne-String zurück
     * 
     * @return Sterne-Darstellung (z.B. "★★★★☆")
     */
    public String getStarDisplay() {
        if (rating == null) {
            return "☆☆☆☆☆";
        }
        
        StringBuilder stars = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            if (i <= rating) {
                stars.append("★");
            } else {
                stars.append("☆");
            }
        }
        return stars.toString();
    }

    /**
     * Erhöht die Anzahl der "Hilfreich"-Bewertungen
     */
    public void incrementHelpfulCount() {
        this.helpfulCount++;
    }

    /**
     * Verringert die Anzahl der "Hilfreich"-Bewertungen
     */
    public void decrementHelpfulCount() {
        if (this.helpfulCount > 0) {
            this.helpfulCount--;
        }
    }

    /**
     * Prüft ob die Bewertung einen Kommentar hat
     * 
     * @return true wenn Kommentar vorhanden
     */
    public boolean hasComment() {
        return comment != null && !comment.trim().isEmpty();
    }

    /**
     * Prüft ob die Bewertung kürzlich erstellt wurde (innerhalb der letzten 7 Tage)
     * 
     * @return true wenn kürzlich erstellt
     */
    public boolean isRecent() {
        return createdAt != null && 
               createdAt.isAfter(LocalDateTime.now().minusDays(7));
    }

    /**
     * Prüft ob die Bewertung bearbeitet wurde
     * 
     * @return true wenn bearbeitet
     */
    public boolean isEdited() {
        return updatedAt != null && 
               createdAt != null && 
               !updatedAt.equals(createdAt);
    }

    // equals, hashCode und toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Review review = (Review) o;
        return Objects.equals(id, review.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", comment='" + (comment != null ? comment.substring(0, Math.min(50, comment.length())) + "..." : "null") + '\'' +
                ", user=" + (user != null ? user.getName() : "null") +
                ", tool=" + (tool != null ? tool.getName() : "null") +
                ", verifiedPurchase=" + verifiedPurchase +
                ", createdAt=" + createdAt +
                '}';
    }
}

