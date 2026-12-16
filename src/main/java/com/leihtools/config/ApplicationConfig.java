package com.leihtools.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Anwendungskonfiguration für LeihTools
 * 
 * Diese Klasse konfiguriert verschiedene Beans und Einstellungen für die Anwendung.
 * 
 * Design Pattern: Factory Pattern
 * - @Bean Methoden fungieren als Factory Methods
 * - Spring Container verwaltet die Erstellung und Lebensdauer der Objekte
 * 
 *
 *
 */
@Configuration
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * ModelMapper Bean für DTO-Entity Mapping
     *
     * 
     * @return ModelMapper Instanz
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        
        // Konfiguration für strikte Mapping-Strategien
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);
        
        return mapper;
    }

    /**
     * CORS-Konfiguration für Frontend-Integration
     * 
     * Ermöglicht Cross-Origin-Requests von verschiedenen Domains.
     * Wichtig für die Trennung von Frontend und Backend.
     * 
     * @param registry CORS Registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false);
    }
}

