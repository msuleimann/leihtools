package com.leihtools.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Tool Entity - Werkzeug-Entität
 * 
 * Repräsentiert ein Werkzeug in der LeihTools-Plattform.
 *
 */
@Entity
@Table(name = "tools")
public class Tool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Werkzeugname ist erforderlich")
    @Size(min = 2, max = 100, message = "Werkzeugname muss zwischen 2 und 100 Zeichen lang sein")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Size(max = 500, message = "Beschreibung darf maximal 500 Zeichen lang sein")
    @Column(name = "description", length = 500)
    private String description;

    @NotBlank(message = "Kategorie ist erforderlich")
    @Size(max = 50, message = "Kategorie darf maximal 50 Zeichen lang sein")
    @Column(name = "category", nullable = false, length = 50)
    private String category;

    @NotBlank(message = "Standort ist erforderlich")
    @Size(max = 100, message = "Standort darf maximal 100 Zeichen lang sein")
    @Column(name = "location", nullable = false, length = 100)
    private String location;

    @Column(name = "available", nullable = false)
    private Boolean available = true;

    @Column(name = "daily_rate", precision = 10, scale = 2)
    private BigDecimal dailyRate;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_status", nullable = false)
    private ConditionStatus conditionStatus = ConditionStatus.GOOD;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Beziehungen zu anderen Entitäten
    @OneToMany(mappedBy = "tool", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "tool", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    /**
     * Zustandsklassifizierung für Werkzeuge
     */
    public enum ConditionStatus {
        EXCELLENT("Ausgezeichnet"),
        GOOD("Gut"),
        FAIR("Befriedigend"),
        POOR("Schlecht"),
        OUT_OF_ORDER("Defekt");

        private final String displayName;

        ConditionStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Konstruktoren
    public Tool() {
        this.createdAt = LocalDateTime.now();
    }

    public Tool(String name, String category, String location) {
        this();
        this.name = name;
        this.category = category;
        this.location = location;
    }

    public Tool(String name, String description, String category, String location, BigDecimal dailyRate) {
        this(name, category, location);
        this.description = description;
        this.dailyRate = dailyRate;
    }

    // JPA Lifecycle Callbacks
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = dailyRate;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public ConditionStatus getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(ConditionStatus conditionStatus) {
        this.conditionStatus = conditionStatus;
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

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    // Utility Methods
    public boolean isAvailable() {
        return available != null && available;
    }

    public boolean isInGoodCondition() {
        return conditionStatus == ConditionStatus.EXCELLENT || 
               conditionStatus == ConditionStatus.GOOD;
    }

    public void addBooking(Booking booking) {
        bookings.add(booking);
        booking.setTool(this);
    }

    public void removeBooking(Booking booking) {
        bookings.remove(booking);
        booking.setTool(null);
    }

    public void addReview(Review review) {
        reviews.add(review);
        review.setTool(this);
    }

    public void removeReview(Review review) {
        reviews.remove(review);
        review.setTool(null);
    }

    /**
     * Berechnet die durchschnittliche Bewertung des Werkzeugs
     * 
     * @return Durchschnittliche Bewertung oder 0.0 wenn keine Bewertungen vorhanden
     */
    public double getAverageRating() {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        
        return reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
    }

    /**
     * Gibt die Anzahl der Bewertungen zurück
     * 
     * @return Anzahl der Bewertungen
     */
    public int getReviewCount() {
        return reviews.size();
    }

    // equals, hashCode und toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tool tool = (Tool) o;
        return Objects.equals(id, tool.id) && Objects.equals(name, tool.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Tool{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", location='" + location + '\'' +
                ", available=" + available +
                ", dailyRate=" + dailyRate +
                ", conditionStatus=" + conditionStatus +
                ", createdAt=" + createdAt +
                '}';
    }
}

