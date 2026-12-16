package com.leihtools.repository;

import com.leihtools.entity.Tool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
/**
 * ToolRepository - Werkzeug-Datenzugriff
 * 
 * Repository für Datenbankoperationen mit Tool-Entitäten.
 * Erweitert JpaRepository für Standard-CRUD-Operationen.
 * 
 * Design Patterns:
 * 1. Repository Pattern - Abstrahiert Datenzugriff
 * 2. DAO Pattern - Data Access Object für Tool-Entitäten
 * 3. Specification Pattern - Für komplexe Such- und Filterabfragen
 * 4. Strategy Pattern - Verschiedene Suchstrategien
 * 
 * @author LeihTools Team
 */
@Repository
public interface ToolRepository extends JpaRepository<Tool, Long> {

    /**
     * Findet alle verfügbaren Werkzeuge
     * 
     * @return Liste verfügbarer Werkzeuge
     */
    List<Tool> findByAvailableTrue();

    /**
     * Findet alle nicht verfügbaren Werkzeuge
     * 
     * @return Liste nicht verfügbarer Werkzeuge
     */
    List<Tool> findByAvailableFalse();

    /**
     * Findet Werkzeuge nach Kategorie
     * 
     * @param category Kategorie
     * @return Liste der Werkzeuge in der Kategorie
     */
    List<Tool> findByCategory(String category);

    /**
     * Findet verfügbare Werkzeuge nach Kategorie
     * 
     * @param category Kategorie
     * @return Liste verfügbarer Werkzeuge in der Kategorie
     */
    List<Tool> findByCategoryAndAvailableTrue(String category);

    /**
     * Findet Werkzeuge nach Standort
     * 
     * @param location Standort
     * @return Liste der Werkzeuge am Standort
     */
    List<Tool> findByLocation(String location);

    /**
     * Findet verfügbare Werkzeuge nach Standort
     * 
     * @param location Standort
     * @return Liste verfügbarer Werkzeuge am Standort
     */
    List<Tool> findByLocationAndAvailableTrue(String location);

    /**
     * Findet Werkzeuge nach Zustand
     * 
     * @param conditionStatus Zustand
     * @return Liste der Werkzeuge mit dem Zustand
     */
    List<Tool> findByConditionStatus(Tool.ConditionStatus conditionStatus);

    /**
     * Findet Werkzeuge in gutem Zustand
     * 
     * @return Liste der Werkzeuge in gutem oder ausgezeichnetem Zustand
     */
    @Query("SELECT t FROM Tool t WHERE t.conditionStatus IN ('EXCELLENT', 'GOOD')")
    List<Tool> findInGoodCondition();

    /**
     * Findet Werkzeuge nach Namensmustern (case-insensitive)
     * 
     * @param namePattern Namensmuster
     * @return Liste der gefundenen Werkzeuge
     */
    @Query("SELECT t FROM Tool t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :namePattern, '%'))")
    List<Tool> findByNameContainingIgnoreCase(@Param("namePattern") String namePattern);

    /**
     * Findet Werkzeuge nach Beschreibungsmustern (case-insensitive)
     * 
     * @param descriptionPattern Beschreibungsmuster
     * @return Liste der gefundenen Werkzeuge
     */
    @Query("SELECT t FROM Tool t WHERE LOWER(t.description) LIKE LOWER(CONCAT('%', :descriptionPattern, '%'))")
    List<Tool> findByDescriptionContainingIgnoreCase(@Param("descriptionPattern") String descriptionPattern);

    /**
     * Findet Werkzeuge in einem Preisbereich
     * 
     * @param minPrice Mindestpreis
     * @param maxPrice Höchstpreis
     * @return Liste der Werkzeuge im Preisbereich
     */
    List<Tool> findByDailyRateBetween(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Findet verfügbare Werkzeuge in einem Preisbereich
     * 
     * @param minPrice Mindestpreis
     * @param maxPrice Höchstpreis
     * @return Liste verfügbarer Werkzeuge im Preisbereich
     */
    List<Tool> findByDailyRateBetweenAndAvailableTrue(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Findet Werkzeuge günstiger als ein bestimmter Preis
     * 
     * @param maxPrice Höchstpreis
     * @return Liste der günstigen Werkzeuge
     */
    List<Tool> findByDailyRateLessThanEqual(BigDecimal maxPrice);

    /**
     * Findet alle verfügbaren Kategorien
     * 
     * @return Liste der verfügbaren Kategorien
     */
    @Query("SELECT DISTINCT t.category FROM Tool t ORDER BY t.category")
    List<String> findAllCategories();

    /**
     * Findet alle verfügbaren Standorte
     * 
     * @return Liste der verfügbaren Standorte
     */
    @Query("SELECT DISTINCT t.location FROM Tool t ORDER BY t.location")
    List<String> findAllLocations();

    /**
     * Sucht Werkzeuge nach verschiedenen Kriterien
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Werkzeuge
     */
    @Query("""
        SELECT t FROM Tool t 
        WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) 
        OR LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(t.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(t.location) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        """)
    List<Tool> searchTools(@Param("searchTerm") String searchTerm);

    /**
     * Sucht verfügbare Werkzeuge nach verschiedenen Kriterien
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen verfügbaren Werkzeuge
     */
    @Query("""
        SELECT t FROM Tool t 
        WHERE t.available = true AND (
            LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) 
            OR LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(t.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(t.location) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        )
        """)
    List<Tool> searchAvailableTools(@Param("searchTerm") String searchTerm);

    /**
     * Findet Werkzeuge mit den besten Bewertungen
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der bestbewerteten Werkzeuge
     */
    @Query(value = """
        SELECT t.* FROM tools t 
        LEFT JOIN reviews r ON t.id = r.tool_id 
        GROUP BY t.id 
        HAVING COUNT(r.id) > 0
        ORDER BY AVG(r.rating) DESC, COUNT(r.id) DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<Tool> findTopRatedTools(@Param("limit") int limit);

    /**
     * Findet die beliebtesten Werkzeuge (nach Buchungsanzahl)
     * 
     * @param limit Maximale Anzahl der Ergebnisse
     * @return Liste der beliebtesten Werkzeuge
     */
    @Query(value = """
        SELECT t.* FROM tools t 
        LEFT JOIN bookings b ON t.id = b.tool_id 
        GROUP BY t.id 
        ORDER BY COUNT(b.id) DESC 
        LIMIT :limit
        """, nativeQuery = true)
    List<Tool> findMostPopularTools(@Param("limit") int limit);

    /**
     * Findet kürzlich hinzugefügte Werkzeuge
     * 
     * @param since Datum seit wann
     * @return Liste der kürzlich hinzugefügten Werkzeuge
     */
    List<Tool> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime since);

    /**
     * Findet Werkzeuge nach erweiterten Filterkriterien
     * 
     * @param category Kategorie (optional)
     * @param location Standort (optional)
     * @param minPrice Mindestpreis (optional)
     * @param maxPrice Höchstpreis (optional)
     * @param availableOnly Nur verfügbare Werkzeuge
     * @return Liste der gefilterten Werkzeuge
     */
    @Query("""
        SELECT t FROM Tool t 
        WHERE (:category IS NULL OR t.category = :category)
        AND (:location IS NULL OR t.location = :location)
        AND (:minPrice IS NULL OR t.dailyRate >= :minPrice)
        AND (:maxPrice IS NULL OR t.dailyRate <= :maxPrice)
        AND (:availableOnly = false OR t.available = true)
        ORDER BY t.name
        """)
    List<Tool> findByAdvancedFilters(
        @Param("category") String category,
        @Param("location") String location,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("availableOnly") boolean availableOnly
    );

    /**
     * Zählt verfügbare Werkzeuge nach Kategorie
     * 
     * @param category Kategorie
     * @return Anzahl verfügbarer Werkzeuge
     */
    long countByCategoryAndAvailableTrue(String category);

    /**
     * Zählt verfügbare Werkzeuge nach Standort
     * 
     * @param location Standort
     * @return Anzahl verfügbarer Werkzeuge
     */
    long countByLocationAndAvailableTrue(String location);

    /**
     * Statistik: Werkzeuge pro Kategorie
     * 
     * @return Liste mit Kategoriestatistiken
     */
    @Query(value = """
        SELECT 
            category,
            COUNT(*) as total_count,
            SUM(CASE WHEN available = true THEN 1 ELSE 0 END) as available_count
        FROM tools 
        GROUP BY category
        ORDER BY total_count DESC
        """, nativeQuery = true)
    List<Object[]> getToolStatisticsByCategory();

    /**
     * Statistik: Werkzeuge pro Standort
     * 
     * @return Liste mit Standortstatistiken
     */
    @Query(value = """
        SELECT 
            location,
            COUNT(*) as total_count,
            SUM(CASE WHEN available = true THEN 1 ELSE 0 END) as available_count
        FROM tools 
        GROUP BY location
        ORDER BY total_count DESC
        """, nativeQuery = true)
    List<Object[]> getToolStatisticsByLocation();

    /**
     * Findet ähnliche Werkzeuge basierend auf Kategorie und Standort
     * 
     * @param toolId ID des Referenz-Werkzeugs
     * @return Liste ähnlicher Werkzeuge
     */
    @Query("SELECT t2 FROM Tool t1, Tool t2 " +
           "WHERE t1.id = :toolId " +
           "AND t2.id != :toolId " +
           "AND (t2.category = t1.category OR t2.location = t1.location) " +
           "AND t2.available = true " +
           "ORDER BY " +
           "    CASE WHEN t2.category = t1.category AND t2.location = t1.location THEN 1 " +
           "         WHEN t2.category = t1.category THEN 2 " +
           "         WHEN t2.location = t1.location THEN 3 " +
           "         ELSE 4 END")
    List<Tool> findSimilarToolsUnlimited(@Param("toolId") Long toolId);
    
    default List<Tool> findSimilarTools(Long toolId, int limit) {
        return findSimilarToolsUnlimited(toolId).stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ===================================================================
    // Default Methods für häufige Operationen

    /**
     * Findet kürzlich hinzugefügte Werkzeuge (Standard: 30 Tage)
     * 
     * @return Liste der kürzlich hinzugefügten Werkzeuge
     */
    default List<Tool> findRecentlyAdded() {
        return findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime.now().minusDays(30));
    }

    /**
     * Findet die Top 10 bestbewerteten Werkzeuge
     * 
     * @return Liste der bestbewerteten Werkzeuge
     */
    default List<Tool> findTop10RatedTools() {
        return findTopRatedTools(10);
    }

    /**
     * Findet die Top 10 beliebtesten Werkzeuge
     * 
     * @return Liste der beliebtesten Werkzeuge
     */
    default List<Tool> findTop10PopularTools() {
        return findMostPopularTools(10);
    }

    /**
     * Findet ähnliche Werkzeuge (Standard: 5 Ergebnisse)
     * 
     * @param toolId ID des Referenz-Werkzeugs
     * @return Liste ähnlicher Werkzeuge
     */
    default List<Tool> findSimilarTools(Long toolId) {
        return findSimilarTools(toolId, 5);
    }

    /**
     * Einfache Suche nur in verfügbaren Werkzeugen
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen verfügbaren Werkzeuge
     */
    default List<Tool> simpleSearch(String searchTerm) {
        return searchAvailableTools(searchTerm);
    }
}

