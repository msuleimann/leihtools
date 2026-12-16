package com.leihtools.repository;

import com.leihtools.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * UserRepository - Benutzer-Datenzugriff
 * 
 * Repository für Datenbankoperationen mit User-Entitäten.
 * Erweitert JpaRepository für Standard-CRUD-Operationen.
 * 
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Findet einen Benutzer anhand der E-Mail-Adresse
     * 
     * Design Pattern: Query Object Pattern
     * - Kapselt Abfragelogik in benannte Methoden
     * 
     * @param email E-Mail-Adresse
     * @return Optional mit User oder leer
     */
    Optional<User> findByEmail(String email);

    /**
     * Prüft ob ein Benutzer mit der E-Mail-Adresse existiert
     * 
     * @param email E-Mail-Adresse
     * @return true wenn Benutzer existiert
     */
    boolean existsByEmail(String email);

    /**
     * Findet alle aktiven Benutzer
     * 
     * @return Liste aktiver Benutzer
     */
    List<User> findByActiveTrue();

    /**
     * Findet alle inaktiven Benutzer
     * 
     * @return Liste inaktiver Benutzer
     */
    List<User> findByActiveFalse();

    /**
     * Findet Benutzer nach Rolle
     * 
     * @param role Benutzerrolle
     * @return Liste der Benutzer mit der Rolle
     */
    List<User> findByRole(User.UserRole role);

    /**
     * Findet alle Administratoren
     * 
     * @return Liste der Admin-Benutzer
     */
    default List<User> findAllAdmins() {
        return findByRole(User.UserRole.ADMIN);
    }

    /**
     * Findet alle normalen Benutzer (keine Admins)
     * 
     * @return Liste der normalen Benutzer
     */
    default List<User> findAllRegularUsers() {
        return findByRole(User.UserRole.USER);
    }

    /**
     * Findet Benutzer nach Namensmustern (case-insensitive)
     * 
     * @param namePattern Namensmuster (mit % für Wildcards)
     * @return Liste der gefundenen Benutzer
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(:namePattern)")
    List<User> findByNameContainingIgnoreCase(@Param("namePattern") String namePattern);

    /**
     * Findet Benutzer, die nach einem bestimmten Datum erstellt wurden
     * 
     * @param date Datum
     * @return Liste der Benutzer
     */
    List<User> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Findet kürzlich registrierte Benutzer (letzte 30 Tage)
     * 
     * @return Liste der kürzlich registrierten Benutzer
     */
    @Query("SELECT u FROM User u WHERE u.createdAt >= :thirtyDaysAgo ORDER BY u.createdAt DESC")
    List<User> findRecentlyRegistered(@Param("thirtyDaysAgo") LocalDateTime thirtyDaysAgo);

    /**
     * Findet Benutzer mit Buchungen
     * 
     * @return Liste der Benutzer mit mindestens einer Buchung
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.bookings b")
    List<User> findUsersWithBookings();

    /**
     * Findet Benutzer mit Bewertungen
     * 
     * @return Liste der Benutzer mit mindestens einer Bewertung
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.reviews r")
    List<User> findUsersWithReviews();

    /**
     * Zählt die Anzahl der aktiven Benutzer
     * 
     * @return Anzahl aktiver Benutzer
     */
    long countByActiveTrue();

    /**
     * Zählt die Anzahl der Administratoren
     * 
     * @return Anzahl der Admins
     */
    long countByRole(User.UserRole role);

    /**
     * Findet Benutzer mit den meisten Buchungen
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der aktivsten Benutzer
     */
    @Query(value = """
        SELECT u.* FROM users u 
        LEFT JOIN bookings b ON u.id = b.user_id 
        GROUP BY u.id 
        ORDER BY COUNT(b.id) DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<User> findMostActiveUsers(@Param("limit") int limit);

    /**
     * Findet Benutzer nach E-Mail-Domain
     * 
     * @param domain E-Mail-Domain (z.B. "gmail.com")
     * @return Liste der Benutzer mit der Domain
     */
    @Query("SELECT u FROM User u WHERE u.email LIKE %:domain")
    List<User> findByEmailDomain(@Param("domain") String domain);

    /**
     * Sucht Benutzer nach verschiedenen Kriterien
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Benutzer
     */
    @Query("""
        SELECT u FROM User u 
        WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) 
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        """)
    List<User> searchUsers(@Param("searchTerm") String searchTerm);

    /**
     * Findet inaktive Benutzer, die länger als X Tage nicht aktiv waren
     * 
     * @param cutoffDate Stichtag
     * @return Liste inaktiver Benutzer
     */
    @Query("""
        SELECT u FROM User u 
        WHERE u.active = false 
        OR u.updatedAt < :cutoffDate
        """)
    List<User> findInactiveUsersSince(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Statistik-Methode: Benutzer-Registrierungen pro Monat
     * 
     * @return Liste mit Registrierungsstatistiken
     */
    @Query(value = """
        SELECT 
            YEAR(created_at) as year,
            MONTH(created_at) as month,
            COUNT(*) as count
        FROM users 
        GROUP BY YEAR(created_at), MONTH(created_at)
        ORDER BY year DESC, month DESC
        """, nativeQuery = true)
    List<Object[]> getUserRegistrationStatistics();

    // Custom Default Methods für häufige Operationen

    /**
     * Findet kürzlich registrierte Benutzer (Standard: 30 Tage)
     * 
     * @return Liste der kürzlich registrierten Benutzer
     */
    default List<User> findRecentlyRegistered() {
        return findRecentlyRegistered(LocalDateTime.now().minusDays(30));
    }

    /**
     * Findet die Top 10 aktivsten Benutzer
     * 
     * @return Liste der aktivsten Benutzer
     */
    default List<User> findTop10MostActiveUsers() {
        return findMostActiveUsers(10);
    }

    /**
     * Prüft ob ein Admin-Benutzer existiert
     * 
     * @return true wenn mindestens ein Admin existiert
     */
    default boolean hasAdminUsers() {
        return countByRole(User.UserRole.ADMIN) > 0;
    }

    /**
     * Findet inaktive Benutzer (Standard: 90 Tage)
     * 
     * @return Liste inaktiver Benutzer
     */
    default List<User> findInactiveUsers() {
        return findInactiveUsersSince(LocalDateTime.now().minusDays(90));
    }
}

