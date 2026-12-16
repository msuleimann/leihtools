package com.leihtools.dto;

import java.math.BigDecimal;

/**
 * ToolSearchFilters - Suchfilter für Werkzeuge
 * 
 * Diese Klasse kapselt Filterkriterien für die Werkzeugsuche.
 * 
 *
 */
public class ToolSearchFilters {
    
    private String category;
    private String location;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private boolean availableOnly = true;
    private String sortBy;
    private String sortDirection = "ASC";

    // Konstruktoren
    public ToolSearchFilters() {}

    public ToolSearchFilters(String category, String location, BigDecimal minPrice, BigDecimal maxPrice) {
        this.category = category;
        this.location = location;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    // Getter und Setter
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

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public boolean isAvailableOnly() {
        return availableOnly;
    }

    public void setAvailableOnly(boolean availableOnly) {
        this.availableOnly = availableOnly;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    @Override
    public String toString() {
        return "ToolSearchFilters{" +
                "category='" + category + '\'' +
                ", location='" + location + '\'' +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", availableOnly=" + availableOnly +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                '}';
    }
}

