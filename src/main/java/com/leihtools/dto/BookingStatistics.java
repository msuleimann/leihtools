package com.leihtools.dto;

/**
 * BookingStatistics - Buchungsstatistiken DTO
 * 
 * Diese Klasse kapselt Statistiken über Buchungen der Plattform.
 * 
 * @author LeihTools Team
 */
public class BookingStatistics {
    
    private long totalBookings;
    private long pendingBookings;
    private long confirmedBookings;
    private long activeBookings;
    private long completedBookings;
    private long cancelledBookings;
    private double completionRate;
    private double cancellationRate;

    // Konstruktoren
    public BookingStatistics() {}

    public BookingStatistics(long totalBookings, long pendingBookings, long confirmedBookings,
                           long activeBookings, long completedBookings, long cancelledBookings) {
        this.totalBookings = totalBookings;
        this.pendingBookings = pendingBookings;
        this.confirmedBookings = confirmedBookings;
        this.activeBookings = activeBookings;
        this.completedBookings = completedBookings;
        this.cancelledBookings = cancelledBookings;
        
        // Berechnungen
        if (totalBookings > 0) {
            this.completionRate = (double) completedBookings / totalBookings * 100;
            this.cancellationRate = (double) cancelledBookings / totalBookings * 100;
        } else {
            this.completionRate = 0;
            this.cancellationRate = 0;
        }
    }

    // Getter und Setter
    public long getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(long totalBookings) {
        this.totalBookings = totalBookings;
    }

    public long getPendingBookings() {
        return pendingBookings;
    }

    public void setPendingBookings(long pendingBookings) {
        this.pendingBookings = pendingBookings;
    }

    public long getConfirmedBookings() {
        return confirmedBookings;
    }

    public void setConfirmedBookings(long confirmedBookings) {
        this.confirmedBookings = confirmedBookings;
    }

    public long getActiveBookings() {
        return activeBookings;
    }

    public void setActiveBookings(long activeBookings) {
        this.activeBookings = activeBookings;
    }

    public long getCompletedBookings() {
        return completedBookings;
    }

    public void setCompletedBookings(long completedBookings) {
        this.completedBookings = completedBookings;
    }

    public long getCancelledBookings() {
        return cancelledBookings;
    }

    public void setCancelledBookings(long cancelledBookings) {
        this.cancelledBookings = cancelledBookings;
    }

    public double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }

    public double getCancellationRate() {
        return cancellationRate;
    }

    public void setCancellationRate(double cancellationRate) {
        this.cancellationRate = cancellationRate;
    }
}

