package com.leihtools.service;

import com.leihtools.dto.ToolDto;
import com.leihtools.entity.Tool;
import com.leihtools.repository.ToolRepository;
import com.leihtools.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ToolService - Werkzeug-Service mit Factory Pattern
 * 
 * Service-Klasse für Werkzeug-Management mit Factory Pattern
 * für die Erstellung verschiedener Werkzeugtypen und -konfigurationen.
 * 
 * Design Patterns:
 * 1. Factory Pattern - Verschiedene Werkzeug-Erstellungsstrategien
 * 2. Service Layer Pattern - Kapselt Geschäftslogik
 * 3. Strategy Pattern - Verschiedene Such- und Filterstrategien
 * 4. Builder Pattern - Für komplexe Werkzeug-Konfigurationen
 * 
 * @author LeihTools Team
 */
@Service
@Transactional
public class ToolService {

    private final ToolRepository toolRepository;
    private final ReviewRepository reviewRepository;
    private final ToolFactory toolFactory;
    private final ToolSearchStrategy searchStrategy;
    private final ToolRecommendationStrategy recommendationStrategy;

    @Autowired
    public ToolService(ToolRepository toolRepository, ReviewRepository reviewRepository) {
        this.toolRepository = toolRepository;
        this.reviewRepository = reviewRepository;
        this.toolFactory = new DefaultToolFactory();
        this.searchStrategy = new DefaultToolSearchStrategy(toolRepository);
        this.recommendationStrategy = new DefaultRecommendationStrategy(toolRepository, reviewRepository);
    }

    // ===================================================================
    // Werkzeug-CRUD-Operationen
    // ===================================================================

    /**
     * Erstellt ein neues Werkzeug
     * 
     * @param name Name
     * @param description Beschreibung
     * @param category Kategorie
     * @param location Standort
     * @param dailyRate Tagespreis
     * @return Erstelltes Werkzeug als DTO
     */
    public ToolDto createTool(String name, String description, String category, 
                             String location, BigDecimal dailyRate) {
        // Factory Pattern: Werkzeug-Erstellung basierend auf Kategorie
        Tool tool = toolFactory.createTool(category, name, description, location, dailyRate);
        
        Tool savedTool = toolRepository.save(tool);
        return ToolDto.fromEntity(savedTool);
    }

    /**
     * Erstellt ein Werkzeug mit erweiterten Optionen
     * 
     * @param toolBuilder Werkzeug-Builder
     * @return Erstelltes Werkzeug als DTO
     */
    public ToolDto createToolWithBuilder(ToolBuilder toolBuilder) {
        Tool tool = toolBuilder.build();
        Tool savedTool = toolRepository.save(tool);
        return ToolDto.fromEntity(savedTool);
    }

    /**
     * Findet ein Werkzeug anhand der ID
     * 
     * @param id Werkzeug-ID
     * @return Werkzeug als DTO
     */
    @Transactional(readOnly = true)
    public Optional<ToolDto> findById(Long id) {
        return toolRepository.findById(id)
                .map(ToolDto::fromEntityWithStats);
    }

    /**
     * Findet alle verfügbaren Werkzeuge
     * 
     * @return Liste verfügbarer Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findAllAvailableTools() {
        return toolRepository.findByAvailableTrue()
                .stream()
                .map(ToolDto::listView)
                .collect(Collectors.toList());
    }

    /**
     * Findet Werkzeuge nach Kategorie
     * 
     * @param category Kategorie
     * @return Liste der Werkzeuge in der Kategorie
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findByCategory(String category) {
        return toolRepository.findByCategoryAndAvailableTrue(category)
                .stream()
                .map(ToolDto::listView)
                .collect(Collectors.toList());
    }

    /**
     * Findet Werkzeuge nach Standort
     * 
     * @param location Standort
     * @return Liste der Werkzeuge am Standort
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findByLocation(String location) {
        return toolRepository.findByLocationAndAvailableTrue(location)
                .stream()
                .map(ToolDto::listView)
                .collect(Collectors.toList());
    }

    /**
     * Sucht Werkzeuge nach verschiedenen Kriterien
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> searchTools(String searchTerm) {
        return searchStrategy.search(searchTerm)
                .stream()
                .map(ToolDto::searchResult)
                .collect(Collectors.toList());
    }

    /**
     * Erweiterte Suche mit Filtern
     * 
     * @param filters Suchfilter
     * @return Liste der gefilterten Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> searchWithFilters(ToolSearchFilters filters) {
        return toolRepository.findByAdvancedFilters(
                filters.getCategory(),
                filters.getLocation(),
                filters.getMinPrice(),
                filters.getMaxPrice(),
                filters.isAvailableOnly()
        ).stream()
         .map(ToolDto::searchResult)
         .collect(Collectors.toList());
    }

    /**
     * Aktualisiert ein Werkzeug
     * 
     * @param toolId Werkzeug-ID
     * @param name Neuer Name
     * @param description Neue Beschreibung
     * @param dailyRate Neuer Tagespreis
     * @return Aktualisiertes Werkzeug
     */
    public ToolDto updateTool(Long toolId, String name, String description, BigDecimal dailyRate) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Werkzeug nicht gefunden"));
        
        tool.setName(name);
        tool.setDescription(description);
        tool.setDailyRate(dailyRate);
        
        Tool savedTool = toolRepository.save(tool);
        return ToolDto.fromEntity(savedTool);
    }

    /**
     * Setzt die Verfügbarkeit eines Werkzeugs
     * 
     * @param toolId Werkzeug-ID
     * @param available Verfügbarkeit
     */
    public void setAvailability(Long toolId, boolean available) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Werkzeug nicht gefunden"));
        
        tool.setAvailable(available);
        toolRepository.save(tool);
    }

    /**
     * Löscht ein Werkzeug
     * 
     * @param toolId Werkzeug-ID
     */
    public void deleteTool(Long toolId) {
        if (!toolRepository.existsById(toolId)) {
            throw new RuntimeException("Werkzeug nicht gefunden");
        }
        
        toolRepository.deleteById(toolId);
    }

    // ===================================================================
    // Empfehlungen und Analytics
    // ===================================================================

    /**
     * Findet empfohlene Werkzeuge für einen Benutzer
     * 
     * @param userId Benutzer-ID
     * @return Liste empfohlener Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> getRecommendedTools(Long userId) {
        return recommendationStrategy.getRecommendations(userId)
                .stream()
                .map(tool -> {
                    ToolDto dto = ToolDto.fromEntityWithStats(tool);
                    dto.setIsRecommended(true);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Findet ähnliche Werkzeuge
     * 
     * @param toolId Referenz-Werkzeug-ID
     * @return Liste ähnlicher Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findSimilarTools(Long toolId) {
        return toolRepository.findSimilarTools(toolId)
                .stream()
                .map(ToolDto::listView)
                .collect(Collectors.toList());
    }

    /**
     * Findet die beliebtesten Werkzeuge
     * 
     * @param limit Anzahl der Ergebnisse
     * @return Liste der beliebtesten Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findPopularTools(int limit) {
        return toolRepository.findMostPopularTools(limit)
                .stream()
                .map(tool -> {
                    ToolDto dto = ToolDto.fromEntityWithStats(tool);
                    dto.setIsPopular(true);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Findet die bestbewerteten Werkzeuge
     * 
     * @param limit Anzahl der Ergebnisse
     * @return Liste der bestbewerteten Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findTopRatedTools(int limit) {
        return toolRepository.findTopRatedTools(limit)
                .stream()
                .map(ToolDto::fromEntityWithStats)
                .collect(Collectors.toList());
    }

    /**
     * Findet kürzlich hinzugefügte Werkzeuge
     * 
     * @return Liste der kürzlich hinzugefügten Werkzeuge
     */
    @Transactional(readOnly = true)
    public List<ToolDto> findRecentlyAdded() {
        return toolRepository.findRecentlyAdded()
                .stream()
                .map(ToolDto::listView)
                .collect(Collectors.toList());
    }

    // ===================================================================
    // Kategorien und Standorte
    // ===================================================================

    /**
     * Findet alle verfügbaren Kategorien
     * 
     * @return Liste der Kategorien
     */
    @Transactional(readOnly = true)
    public List<String> findAllCategories() {
        return toolRepository.findAllCategories();
    }

    /**
     * Findet alle verfügbaren Standorte
     * 
     * @return Liste der Standorte
     */
    @Transactional(readOnly = true)
    public List<String> findAllLocations() {
        return toolRepository.findAllLocations();
    }

    // ===================================================================
    // Statistiken
    // ===================================================================

    /**
     * Berechnet Werkzeugstatistiken
     * 
     * @return Werkzeugstatistiken
     */
    @Transactional(readOnly = true)
    public ToolStatistics getToolStatistics() {
        long totalTools = toolRepository.count();
        long availableTools = toolRepository.findByAvailableTrue().size();
        List<String> categories = toolRepository.findAllCategories();
        List<String> locations = toolRepository.findAllLocations();
        
        return new ToolStatistics(totalTools, availableTools, categories.size(), locations.size());
    }
}

// ===================================================================
// Factory Pattern Implementation
// ===================================================================

/**
 * Factory Interface für Werkzeug-Erstellung
 */
interface ToolFactory {
    Tool createTool(String category, String name, String description, String location, BigDecimal dailyRate);
}

/**
 * Standard-Implementierung der Werkzeug-Factory
 */
class DefaultToolFactory implements ToolFactory {
    
    @Override
    public Tool createTool(String category, String name, String description, String location, BigDecimal dailyRate) {
        Tool tool = new Tool(name, description, category, location, dailyRate);
        
        // Kategorie-spezifische Konfiguration
        switch (category.toLowerCase()) {
            case "elektro":
                tool.setConditionStatus(Tool.ConditionStatus.GOOD);
                break;
            case "garten":
                tool.setConditionStatus(Tool.ConditionStatus.FAIR);
                break;
            case "handwerk":
                tool.setConditionStatus(Tool.ConditionStatus.EXCELLENT);
                break;
            default:
                tool.setConditionStatus(Tool.ConditionStatus.GOOD);
        }
        
        return tool;
    }
}

// ===================================================================
// Builder Pattern für komplexe Werkzeug-Erstellung
// ===================================================================

/**
 * Builder für Werkzeug-Erstellung
 */
class ToolBuilder {
    private String name;
    private String description;
    private String category;
    private String location;
    private BigDecimal dailyRate;
    private String imageUrl;
    private Tool.ConditionStatus conditionStatus = Tool.ConditionStatus.GOOD;
    private Boolean available = true;
    
    public ToolBuilder setName(String name) {
        this.name = name;
        return this;
    }
    
    public ToolBuilder setDescription(String description) {
        this.description = description;
        return this;
    }
    
    public ToolBuilder setCategory(String category) {
        this.category = category;
        return this;
    }
    
    public ToolBuilder setLocation(String location) {
        this.location = location;
        return this;
    }
    
    public ToolBuilder setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = dailyRate;
        return this;
    }
    
    public ToolBuilder setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }
    
    public ToolBuilder setConditionStatus(Tool.ConditionStatus conditionStatus) {
        this.conditionStatus = conditionStatus;
        return this;
    }
    
    public ToolBuilder setAvailable(Boolean available) {
        this.available = available;
        return this;
    }
    
    public Tool build() {
        Tool tool = new Tool(name, description, category, location, dailyRate);
        tool.setImageUrl(imageUrl);
        tool.setConditionStatus(conditionStatus);
        tool.setAvailable(available);
        return tool;
    }
}

// ===================================================================
// Strategy Pattern für Suche und Empfehlungen
// ===================================================================

/**
 * Strategy Interface für Werkzeug-Suche
 */
interface ToolSearchStrategy {
    List<Tool> search(String searchTerm);
}

/**
 * Strategy Interface für Empfehlungen
 */
interface ToolRecommendationStrategy {
    List<Tool> getRecommendations(Long userId);
}

/**
 * Standard-Implementierung der Such-Strategie
 */
class DefaultToolSearchStrategy implements ToolSearchStrategy {
    
    private final ToolRepository toolRepository;
    
    public DefaultToolSearchStrategy(ToolRepository toolRepository) {
        this.toolRepository = toolRepository;
    }
    
    @Override
    public List<Tool> search(String searchTerm) {
        return toolRepository.searchAvailableTools(searchTerm);
    }
}

/**
 * Standard-Implementierung der Empfehlungs-Strategie
 */
class DefaultRecommendationStrategy implements ToolRecommendationStrategy {
    
    private final ToolRepository toolRepository;
    private final ReviewRepository reviewRepository;
    
    public DefaultRecommendationStrategy(ToolRepository toolRepository, ReviewRepository reviewRepository) {
        this.toolRepository = toolRepository;
        this.reviewRepository = reviewRepository;
    }
    
    @Override
    public List<Tool> getRecommendations(Long userId) {
        // Einfache Empfehlungslogik: Top-bewertete verfügbare Werkzeuge
        return toolRepository.findTopRatedTools(5);
    }
}

// ===================================================================
// DTOs und Utility Classes
// ===================================================================

/**
 * Suchfilter für erweiterte Werkzeugsuche
 */
class ToolSearchFilters {
    private String category;
    private String location;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private boolean availableOnly = true;
    
    // Konstruktoren
    public ToolSearchFilters() {}
    
    // Getter und Setter
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    
    public boolean isAvailableOnly() { return availableOnly; }
    public void setAvailableOnly(boolean availableOnly) { this.availableOnly = availableOnly; }
}

/**
 * Werkzeugstatistiken DTO
 */
class ToolStatistics {
    private final long totalTools;
    private final long availableTools;
    private final int categoryCount;
    private final int locationCount;
    
    public ToolStatistics(long totalTools, long availableTools, int categoryCount, int locationCount) {
        this.totalTools = totalTools;
        this.availableTools = availableTools;
        this.categoryCount = categoryCount;
        this.locationCount = locationCount;
    }
    
    // Getter
    public long getTotalTools() { return totalTools; }
    public long getAvailableTools() { return availableTools; }
    public long getUnavailableTools() { return totalTools - availableTools; }
    public int getCategoryCount() { return categoryCount; }
    public int getLocationCount() { return locationCount; }
    public double getAvailabilityPercentage() { 
        return totalTools > 0 ? (double) availableTools / totalTools * 100 : 0; 
    }
}

