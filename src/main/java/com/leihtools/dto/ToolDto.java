package com.leihtools.dto;

import com.leihtools.entity.Tool;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * ToolDto - Werkzeug Data Transfer Object
 * 
 * DTO für die Übertragung von Werkzeugdaten zwischen den Schichten.
 * 
 * Design Pattern: Data Transfer Object (DTO)
 * - Kapselt Werkzeugdaten für die Übertragung
 * - Verschiedene Views für verschiedene Anwendungsfälle
 * - Entkoppelt interne Datenstrukturen von externen Schnittstellen
 * 
 * @author LeihTools Team
 */
public class ToolDto {

    private Long id;

    @NotBlank(message = "Werkzeugname ist erforderlich")
    @Size(min = 2, max = 100, message = "Werkzeugname muss zwischen 2 und 100 Zeichen lang sein")
    private String name;

    @Size(max = 500, message = "Beschreibung darf maximal 500 Zeichen lang sein")
    private String description;

    @NotBlank(message = "Kategorie ist erforderlich")
    @Size(max = 50, message = "Kategorie darf maximal 50 Zeichen lang sein")
    private String category;

    @NotBlank(message = "Standort ist erforderlich")
    @Size(max = 100, message = "Standort darf maximal 100 Zeichen lang sein")
    private String location;

    private Boolean available;

    @DecimalMin(value = "0.01", message = "Tagespreis muss größer als 0 sein")
    private BigDecimal dailyRate;

    private String imageUrl;
    private String conditionStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Erweiterte Felder für verschiedene Views
    private Double averageRating;
    private Integer reviewCount;
    private Long bookingCount;
    private Boolean isPopular;
    private Boolean isRecommended;

    // Konstruktoren
    public ToolDto() {}

    public ToolDto(String name, String category, String location) {
        this.name = name;
        this.category = category;
        this.location = location;
    }

    public ToolDto(String name, String description, String category, String location, BigDecimal dailyRate) {
        this(name, category, location);
        this.description = description;
        this.dailyRate = dailyRate;
    }

    // Factory Methods für verschiedene Views
    public static ToolDto fromEntity(Tool tool) {
        ToolDto dto = new ToolDto();
        dto.setId(tool.getId());
        dto.setName(tool.getName());
        dto.setDescription(tool.getDescription());
        dto.setCategory(tool.getCategory());
        dto.setLocation(tool.getLocation());
        dto.setAvailable(tool.getAvailable());
        dto.setDailyRate(tool.getDailyRate());
        dto.setImageUrl(tool.getImageUrl());
        dto.setConditionStatus(tool.getConditionStatus().name());
        dto.setCreatedAt(tool.getCreatedAt());
        dto.setUpdatedAt(tool.getUpdatedAt());
        return dto;
    }

    public static ToolDto fromEntityWithStats(Tool tool) {
        ToolDto dto = fromEntity(tool);
        dto.setAverageRating(tool.getAverageRating());
        dto.setReviewCount(tool.getReviewCount());
        dto.setBookingCount((long) tool.getBookings().size());
        return dto;
    }

    public static ToolDto listView(Tool tool) {
        ToolDto dto = new ToolDto();
        dto.setId(tool.getId());
        dto.setName(tool.getName());
        dto.setCategory(tool.getCategory());
        dto.setLocation(tool.getLocation());
        dto.setAvailable(tool.getAvailable());
        dto.setDailyRate(tool.getDailyRate());
        dto.setImageUrl(tool.getImageUrl());
        dto.setAverageRating(tool.getAverageRating());
        dto.setReviewCount(tool.getReviewCount());
        return dto;
    }

    public static ToolDto searchResult(Tool tool) {
        ToolDto dto = listView(tool);
        dto.setDescription(tool.getDescription());
        dto.setConditionStatus(tool.getConditionStatus().name());
        return dto;
    }

    public static ToolDto adminView(Tool tool) {
        ToolDto dto = fromEntityWithStats(tool);
        // Admin-spezifische Felder können hier hinzugefügt werden
        return dto;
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

    public String getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(String conditionStatus) {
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

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    public Long getBookingCount() {
        return bookingCount;
    }

    public void setBookingCount(Long bookingCount) {
        this.bookingCount = bookingCount;
    }

    public Boolean getIsPopular() {
        return isPopular;
    }

    public void setIsPopular(Boolean isPopular) {
        this.isPopular = isPopular;
    }

    public Boolean getIsRecommended() {
        return isRecommended;
    }

    public void setIsRecommended(Boolean isRecommended) {
        this.isRecommended = isRecommended;
    }

    // Utility Methods
    public boolean isAvailable() {
        return available != null && available;
    }

    public boolean hasGoodRating() {
        return averageRating != null && averageRating >= 4.0;
    }

    public boolean isAffordable(BigDecimal maxBudget) {
        return dailyRate != null && maxBudget != null && 
               dailyRate.compareTo(maxBudget) <= 0;
    }

    public String getFormattedPrice() {
        return dailyRate != null ? dailyRate + " €/Tag" : "Preis auf Anfrage";
    }

    public String getStarDisplay() {
        if (averageRating == null) return "☆☆☆☆☆";
        
        int stars = (int) Math.round(averageRating);
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            sb.append(i <= stars ? "★" : "☆");
        }
        return sb.toString();
    }

    // equals, hashCode und toString
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ToolDto toolDto = (ToolDto) o;
        return Objects.equals(id, toolDto.id) && Objects.equals(name, toolDto.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "ToolDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", location='" + location + '\'' +
                ", available=" + available +
                ", dailyRate=" + dailyRate +
                ", averageRating=" + averageRating +
                '}';
    }
}

/**
 * ToolCreateDto - DTO für Werkzeug-Erstellung
 */
class ToolCreateDto {
    
    @NotBlank(message = "Werkzeugname ist erforderlich")
    @Size(min = 2, max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotBlank(message = "Kategorie ist erforderlich")
    @Size(max = 50)
    private String category;

    @NotBlank(message = "Standort ist erforderlich")
    @Size(max = 100)
    private String location;

    @DecimalMin(value = "0.01", message = "Tagespreis muss größer als 0 sein")
    private BigDecimal dailyRate;

    private String imageUrl;
    private String conditionStatus = "GOOD";

    // Konstruktoren
    public ToolCreateDto() {}

    public ToolCreateDto(String name, String category, String location, BigDecimal dailyRate) {
        this.name = name;
        this.category = category;
        this.location = location;
        this.dailyRate = dailyRate;
    }

    // Getter und Setter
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

    public String getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(String conditionStatus) {
        this.conditionStatus = conditionStatus;
    }

    // Utility-Methoden für CLI-Anzeige
    
    /**
     * Gibt den formatierten Preis zurück
     * 
     * @return Formatierter Preis
     */
    public String getFormattedPrice() {
        return dailyRate != null ? dailyRate + " €/Tag" : "Preis nicht verfügbar";
    }

    /**
     * Gibt die durchschnittliche Bewertung zurück
     * 
     * @return Durchschnittliche Bewertung
     */
    public Double getAverageRating() {
        // Placeholder - würde normalerweise aus Reviews berechnet
        return 4.2; // Beispielwert
    }

    /**
     * Gibt die Sterne-Darstellung zurück
     * 
     * @return Sterne als String
     */
    public String getStarDisplay() {
        Double rating = getAverageRating();
        if (rating == null) return "Keine Bewertung";
        
        int fullStars = rating.intValue();
        boolean hasHalfStar = (rating - fullStars) >= 0.5;
        
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < fullStars; i++) {
            stars.append("★");
        }
        if (hasHalfStar) {
            stars.append("☆");
        }
        while (stars.length() < 5) {
            stars.append("☆");
        }
        
        return stars.toString();
    }
}

