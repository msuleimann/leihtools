package com.leihtools.repository;

import com.leihtools.entity.Review;
import com.leihtools.entity.Tool;
import com.leihtools.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * ReviewRepository - Bewertungs-Datenzugriff
 * 
 * Repository für Datenbankoperationen mit Review-Entitäten.
 * Erweitert JpaRepository für Standard-CRUD-Operationen.
 * 
 * Design Patterns:
 * 1. Repository Pattern - Abstrahiert Datenzugriff
 * 2. DAO Pattern - Data Access Object für Review-Entitäten
 * 3. Specification Pattern - Für komplexe Bewertungsabfragen
 * 4. Strategy Pattern - Verschiedene Sortier- und Filterstrategien
 * 
 * @author LeihTools Team
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Findet alle Bewertungen für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Liste der Bewertungen für das Werkzeug
     */
    List<Review> findByTool(Tool tool);

    /**
     * Findet alle Bewertungen für ein Werkzeug sortiert nach Erstellungsdatum
     * 
     * @param tool Werkzeug
     * @return Liste der Bewertungen (neueste zuerst)
     */
    List<Review> findByToolOrderByCreatedAtDesc(Tool tool);

    /**
     * Findet alle Bewertungen eines Benutzers
     * 
     * @param user Benutzer
     * @return Liste der Bewertungen des Benutzers
     */
    List<Review> findByUser(User user);

    /**
     * Findet alle Bewertungen eines Benutzers sortiert nach Erstellungsdatum
     * 
     * @param user Benutzer
     * @return Liste der Bewertungen (neueste zuerst)
     */
    List<Review> findByUserOrderByCreatedAtDesc(User user);

    /**
     * Findet eine Bewertung eines Benutzers für ein bestimmtes Werkzeug
     * 
     * @param user Benutzer
     * @param tool Werkzeug
     * @return Optional mit der Bewertung oder leer
     */
    Optional<Review> findByUserAndTool(User user, Tool tool);

    /**
     * Prüft ob ein Benutzer bereits eine Bewertung für ein Werkzeug abgegeben hat
     * 
     * @param user Benutzer
     * @param tool Werkzeug
     * @return true wenn Bewertung existiert
     */
    boolean existsByUserAndTool(User user, Tool tool);

    /**
     * Findet Bewertungen nach Sterne-Anzahl
     * 
     * @param rating Sterne-Anzahl (1-5)
     * @return Liste der Bewertungen mit der Sterne-Anzahl
     */
    List<Review> findByRating(Integer rating);

    /**
     * Findet Bewertungen für ein Werkzeug nach Sterne-Anzahl
     * 
     * @param tool Werkzeug
     * @param rating Sterne-Anzahl
     * @return Liste der Bewertungen
     */
    List<Review> findByToolAndRating(Tool tool, Integer rating);

    /**
     * Findet Bewertungen mit mindestens X Sternen
     * 
     * @param minRating Mindest-Sterne-Anzahl
     * @return Liste der positiven Bewertungen
     */
    List<Review> findByRatingGreaterThanEqual(Integer minRating);

    /**
     * Findet Bewertungen mit höchstens X Sternen
     * 
     * @param maxRating Höchst-Sterne-Anzahl
     * @return Liste der negativen Bewertungen
     */
    List<Review> findByRatingLessThanEqual(Integer maxRating);

    /**
     * Findet positive Bewertungen (4-5 Sterne)
     * 
     * @return Liste der positiven Bewertungen
     */
    @Query("SELECT r FROM Review r WHERE r.rating >= 4 ORDER BY r.createdAt DESC")
    List<Review> findPositiveReviews();

    /**
     * Findet negative Bewertungen (1-2 Sterne)
     * 
     * @return Liste der negativen Bewertungen
     */
    @Query("SELECT r FROM Review r WHERE r.rating <= 2 ORDER BY r.createdAt DESC")
    List<Review> findNegativeReviews();

    /**
     * Findet neutrale Bewertungen (3 Sterne)
     * 
     * @return Liste der neutralen Bewertungen
     */
    List<Review> findByRatingOrderByCreatedAtDesc(Integer rating);

    /**
     * Findet Bewertungen mit Kommentaren
     * 
     * @return Liste der Bewertungen mit Kommentaren
     */
    @Query("SELECT r FROM Review r WHERE r.comment IS NOT NULL AND r.comment != ''")
    List<Review> findReviewsWithComments();

    /**
     * Findet Bewertungen ohne Kommentare
     * 
     * @return Liste der Bewertungen ohne Kommentare
     */
    @Query("SELECT r FROM Review r WHERE r.comment IS NULL OR r.comment = ''")
    List<Review> findReviewsWithoutComments();

    /**
     * Findet verifizierte Bewertungen (von tatsächlichen Käufern)
     * 
     * @return Liste der verifizierten Bewertungen
     */
    List<Review> findByVerifiedPurchaseTrue();

    /**
     * Findet nicht verifizierte Bewertungen
     * 
     * @return Liste der nicht verifizierten Bewertungen
     */
    List<Review> findByVerifiedPurchaseFalse();

    /**
     * Findet verifizierte Bewertungen für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Liste der verifizierten Bewertungen
     */
    List<Review> findByToolAndVerifiedPurchaseTrue(Tool tool);

    /**
     * Findet kürzlich erstellte Bewertungen
     * 
     * @param since Datum seit wann
     * @return Liste der kürzlich erstellten Bewertungen
     */
    List<Review> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    /**
     * Findet hilfreiche Bewertungen (mit vielen "Hilfreich"-Bewertungen)
     * 
     * @param minHelpfulCount Mindestanzahl "Hilfreich"-Bewertungen
     * @return Liste der hilfreichen Bewertungen
     */
    List<Review> findByHelpfulCountGreaterThanEqualOrderByHelpfulCountDesc(Integer minHelpfulCount);

    /**
     * Berechnet die durchschnittliche Bewertung für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Durchschnittliche Bewertung
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.tool = :tool")
    Double calculateAverageRatingForTool(@Param("tool") Tool tool);

    /**
     * Zählt Bewertungen für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Anzahl der Bewertungen
     */
    long countByTool(Tool tool);

    /**
     * Zählt Bewertungen eines Benutzers
     * 
     * @param user Benutzer
     * @return Anzahl der Bewertungen
     */
    long countByUser(User user);

    /**
     * Zählt Bewertungen nach Sterne-Anzahl für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @param rating Sterne-Anzahl
     * @return Anzahl der Bewertungen
     */
    long countByToolAndRating(Tool tool, Integer rating);

    /**
     * Findet Bewertungsverteilung für ein Werkzeug
     * 
     * @param tool Werkzeug
     * @return Liste mit Bewertungsverteilung [Rating, Count]
     */
    @Query(value = """
        SELECT 
            rating,
            COUNT(*) as count
        FROM reviews 
        WHERE tool_id = :toolId
        GROUP BY rating
        ORDER BY rating DESC
        """, nativeQuery = true)
    List<Object[]> getRatingDistributionForTool(@Param("toolId") Long toolId);

    /**
     * Findet die bestbewerteten Werkzeuge
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der bestbewerteten Werkzeuge
     */
    @Query(value = """
        SELECT 
            t.id,
            t.name,
            AVG(r.rating) as avg_rating,
            COUNT(r.id) as review_count
        FROM tools t
        INNER JOIN reviews r ON t.id = r.tool_id
        GROUP BY t.id, t.name
        HAVING COUNT(r.id) >= 3
        ORDER BY avg_rating DESC, review_count DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> getTopRatedTools(@Param("limit") int limit);

    /**
     * Findet die aktivsten Reviewer
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der aktivsten Reviewer
     */
    @Query(value = """
        SELECT 
            u.id,
            u.name,
            u.email,
            COUNT(r.id) as review_count,
            AVG(r.rating) as avg_rating_given
        FROM users u
        INNER JOIN reviews r ON u.id = r.user_id
        GROUP BY u.id, u.name, u.email
        ORDER BY review_count DESC, avg_rating_given DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<Object[]> getMostActiveReviewers(@Param("limit") int limit);

    /**
     * Sucht Bewertungen nach Kommentar-Inhalt
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Bewertungen
     */
    @Query("""
        SELECT r FROM Review r 
        WHERE LOWER(r.comment) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        ORDER BY r.createdAt DESC
        """)
    List<Review> searchReviewsByComment(@Param("searchTerm") String searchTerm);

    /**
     * Findet Bewertungen für Werkzeuge einer bestimmten Kategorie
     * 
     * @param category Kategorie
     * @return Liste der Bewertungen
     */
    @Query("""
        SELECT r FROM Review r 
        JOIN r.tool t 
        WHERE t.category = :category
        ORDER BY r.createdAt DESC
        """)
    List<Review> findReviewsByToolCategory(@Param("category") String category);

    /**
     * Statistik: Bewertungen pro Monat
     * 
     * @return Liste mit Bewertungsstatistiken
     */
    @Query(value = """
        SELECT 
            YEAR(created_at) as year,
            MONTH(created_at) as month,
            COUNT(*) as review_count,
            AVG(rating) as avg_rating
        FROM reviews 
        GROUP BY YEAR(created_at), MONTH(created_at)
        ORDER BY year DESC, month DESC
        """, nativeQuery = true)
    List<Object[]> getReviewStatisticsByMonth();

    /**
     * Findet Bewertungen, die bearbeitet wurden
     * 
     * @return Liste der bearbeiteten Bewertungen
     */
    @Query("""
        SELECT r FROM Review r 
        WHERE r.updatedAt IS NOT NULL 
        AND r.updatedAt != r.createdAt
        ORDER BY r.updatedAt DESC
        """)
    List<Review> findEditedReviews();

    // Custom Default Methods für häufige Operationen

    /**
     * Findet kürzlich erstellte Bewertungen (Standard: 7 Tage)
     * 
     * @return Liste der kürzlich erstellten Bewertungen
     */
    default List<Review> findRecentReviews() {
        return findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime.now().minusDays(7));
    }

    /**
     * Findet neutrale Bewertungen (3 Sterne)
     * 
     * @return Liste der neutralen Bewertungen
     */
    default List<Review> findNeutralReviews() {
        return findByRatingOrderByCreatedAtDesc(3);
    }

    /**
     * Findet hilfreiche Bewertungen (mindestens 5 "Hilfreich"-Bewertungen)
     * 
     * @return Liste der hilfreichen Bewertungen
     */
    default List<Review> findHelpfulReviews() {
        return findByHelpfulCountGreaterThanEqualOrderByHelpfulCountDesc(5);
    }

    /**
     * Findet die Top 10 bestbewerteten Werkzeuge
     * 
     * @return Liste der bestbewerteten Werkzeuge
     */
    default List<Object[]> getTop10RatedTools() {
        return getTopRatedTools(10);
    }

    /**
     * Findet die Top 10 aktivsten Reviewer
     * 
     * @return Liste der aktivsten Reviewer
     */
    default List<Object[]> getTop10MostActiveReviewers() {
        return getMostActiveReviewers(10);
    }

    /**
     * Berechnet die durchschnittliche Bewertung für ein Werkzeug (mit Fallback)
     * 
     * @param tool Werkzeug
     * @return Durchschnittliche Bewertung oder 0.0 wenn keine Bewertungen
     */
    default double getAverageRatingForTool(Tool tool) {
        Double avg = calculateAverageRatingForTool(tool);
        return avg != null ? avg : 0.0;
    }

    /**
     * Prüft ob ein Werkzeug gut bewertet ist (Durchschnitt >= 4.0)
     * 
     * @param tool Werkzeug
     * @return true wenn gut bewertet
     */
    default boolean isToolWellRated(Tool tool) {
        return getAverageRatingForTool(tool) >= 4.0 && countByTool(tool) >= 3;
    }
}

