package com.leihtools.dto;

/**
 * UserStatistics - Benutzerstatistiken DTO
 * 
 * Diese Klasse kapselt Statistiken über Benutzer der Plattform.
 * 
 * @author LeihTools Team
 */
public class UserStatistics {
    
    private long totalUsers;
    private long activeUsers;
    private long inactiveUsers;
    private long adminUsers;
    private double activeUserPercentage;

    // Konstruktoren
    public UserStatistics() {}

    public UserStatistics(long totalUsers, long activeUsers, long inactiveUsers, long adminUsers) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.inactiveUsers = inactiveUsers;
        this.adminUsers = adminUsers;
        this.activeUserPercentage = totalUsers > 0 ? (double) activeUsers / totalUsers * 100 : 0;
    }

    // Getter und Setter
    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }

    public long getInactiveUsers() {
        return inactiveUsers;
    }

    public void setInactiveUsers(long inactiveUsers) {
        this.inactiveUsers = inactiveUsers;
    }

    public long getAdminUsers() {
        return adminUsers;
    }

    public void setAdminUsers(long adminUsers) {
        this.adminUsers = adminUsers;
    }

    public double getActiveUserPercentage() {
        return activeUserPercentage;
    }

    public void setActiveUserPercentage(double activeUserPercentage) {
        this.activeUserPercentage = activeUserPercentage;
    }
}

