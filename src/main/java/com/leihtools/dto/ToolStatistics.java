package com.leihtools.dto;

/**
 * ToolStatistics - Werkzeugstatistiken DTO
 * 
 * Diese Klasse kapselt Statistiken über Werkzeuge der Plattform.
 * 
 * @author LeihTools Team
 */
public class ToolStatistics {
    
    private long totalTools;
    private long availableTools;
    private long unavailableTools;
    private long categoryCount;
    private long locationCount;
    private double availabilityPercentage;

    // Konstruktoren
    public ToolStatistics() {}

    public ToolStatistics(long totalTools, long availableTools, long unavailableTools, 
                         long categoryCount, long locationCount) {
        this.totalTools = totalTools;
        this.availableTools = availableTools;
        this.unavailableTools = unavailableTools;
        this.categoryCount = categoryCount;
        this.locationCount = locationCount;
        this.availabilityPercentage = totalTools > 0 ? (double) availableTools / totalTools * 100 : 0;
    }

    // Getter und Setter
    public long getTotalTools() {
        return totalTools;
    }

    public void setTotalTools(long totalTools) {
        this.totalTools = totalTools;
    }

    public long getAvailableTools() {
        return availableTools;
    }

    public void setAvailableTools(long availableTools) {
        this.availableTools = availableTools;
    }

    public long getUnavailableTools() {
        return unavailableTools;
    }

    public void setUnavailableTools(long unavailableTools) {
        this.unavailableTools = unavailableTools;
    }

    public long getCategoryCount() {
        return categoryCount;
    }

    public void setCategoryCount(long categoryCount) {
        this.categoryCount = categoryCount;
    }

    public long getLocationCount() {
        return locationCount;
    }

    public void setLocationCount(long locationCount) {
        this.locationCount = locationCount;
    }

    public double getAvailabilityPercentage() {
        return availabilityPercentage;
    }

    public void setAvailabilityPercentage(double availabilityPercentage) {
        this.availabilityPercentage = availabilityPercentage;
    }
}

