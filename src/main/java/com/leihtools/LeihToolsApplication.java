package com.leihtools;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * LeihToolsApplication - Hauptklasse der Spring Boot Anwendung
 * 
 * Diese Klasse startet die LeihTools-Anwendung als CLI-basierte Anwendung.
 * Die Web-Server-Funktionalität ist deaktiviert, da wir eine reine CLI-Anwendung erstellen.
 *
 */
@SpringBootApplication
public class LeihToolsApplication {

    public static void main(String[] args) {
        // Konfiguration für CLI-only Anwendung
        System.setProperty("spring.main.web-application-type", "none");
        
        SpringApplication app = new SpringApplication(LeihToolsApplication.class);
        
        // Web-Server deaktivieren für CLI-only Betrieb
        app.setWebApplicationType(org.springframework.boot.WebApplicationType.NONE);
        
        // Anwendung starten
        app.run(args);
    }
}

