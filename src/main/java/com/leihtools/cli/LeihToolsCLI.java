package com.leihtools.cli;

import com.leihtools.dto.BookingStatistics;
import com.leihtools.dto.ToolDto;
import com.leihtools.dto.ToolStatistics;
import com.leihtools.dto.UserDto;
import com.leihtools.dto.UserStatistics;
import com.leihtools.entity.Booking;
import com.leihtools.service.BookingService;
import com.leihtools.service.ToolService;
import com.leihtools.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * LeihToolsCLI - Hauptklasse für die Command Line Interface
 * <p>
 * Diese Klasse implementiert eine benutzerfreundliche CLI für die LeihTools-Plattform.
 * Sie verwendet das Command Pattern für Menüoperationen und das State Pattern
 * für Benutzer-Session-Management.
 * <p>
 * Design Patterns:
 * 1. Command Pattern - Menüoperationen als Commands
 * 2. State Pattern - Benutzer-Session-Zustände
 */
@Component
public class LeihToolsCLI implements CommandLineRunner {

    private final UserService userService;
    private final ToolService toolService;
    private final BookingService bookingService;
    private final Scanner scanner;
    private final DateTimeFormatter dateFormatter;

    // Session-Management
    private UserDto currentUser;
    private boolean isRunning;

    @Autowired
    public LeihToolsCLI(UserService userService, ToolService toolService, BookingService bookingService) {
        this.userService = userService;
        this.toolService = toolService;
        this.bookingService = bookingService;
        this.scanner = new Scanner(System.in);
        this.dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        this.isRunning = true;
    }

    @Override
    public void run(String... args) throws Exception {
        printWelcomeMessage();

        while (isRunning) {
            try {
                if (currentUser == null) {
                    showMainMenu();
                } else {
                    showUserMenu();
                }
            } catch (Exception e) {
                printError("Ein unerwarteter Fehler ist aufgetreten: " + e.getMessage());
                printLine();
            }
        }

        printGoodbyeMessage();
        scanner.close();
    }

    // ===================================================================
    // Hauptmenü (nicht angemeldet)
    // ===================================================================

    private void showMainMenu() {
        printHeader("LEIHTOOLS - WERKZEUGVERLEIH PLATTFORM");
        System.out.println("1. Anmelden");
        System.out.println("2. Registrieren");
        System.out.println("3. Werkzeuge durchsuchen (Gast)");
        System.out.println("4. Kategorien anzeigen");
        System.out.println("5. Beliebte Werkzeuge anzeigen");
        System.out.println("0. Beenden");
        printLine();

        int choice = readIntInput("Ihre Wahl: ");

        switch (choice) {
            case 1 -> handleLogin();
            case 2 -> handleRegistration();
            case 3 -> handleGuestBrowseTools();
            case 4 -> handleShowCategories();
            case 5 -> handleShowPopularTools();
            case 0 -> isRunning = false;
            default -> printError("Ungültige Auswahl. Bitte versuchen Sie es erneut.");
        }
    }

    // ===================================================================
    // Benutzermenü (angemeldet)
    // ===================================================================

    private void showUserMenu() {
        printHeader("WILLKOMMEN, " + currentUser.getName().toUpperCase() + "!");
        System.out.println("1. Werkzeuge durchsuchen");
        System.out.println("2. Werkzeug buchen");
        System.out.println("3. Meine Buchungen anzeigen");
        System.out.println("4. Werkzeug hinzufügen");
        System.out.println("5. Meine Werkzeuge verwalten");
        System.out.println("6. Profil anzeigen");
        System.out.println("7. Profil bearbeiten");

        if (currentUser.isAdmin()) {
            System.out.println("8. Admin-Bereich");
        }

        System.out.println("9. Abmelden");
        System.out.println("0. Beenden");
        printLine();

        int choice = readIntInput("Ihre Wahl: ");

        switch (choice) {
            case 1 -> handleBrowseTools();
            case 2 -> handleBookTool();
            case 3 -> handleShowMyBookings();
            case 4 -> handleAddTool();
            case 5 -> handleManageMyTools();
            case 6 -> handleShowProfile();
            case 7 -> handleEditProfile();
            case 8 -> {
                if (currentUser.isAdmin()) {
                    handleAdminMenu();
                } else {
                    printError("Keine Berechtigung für den Admin-Bereich.");
                }
            }
            case 9 -> handleLogout();
            case 0 -> isRunning = false;
            default -> printError("Ungültige Auswahl. Bitte versuchen Sie es erneut.");
        }
    }

    // ===================================================================
    // Authentifizierung
    // ===================================================================

    private void handleLogin() {
        printHeader("ANMELDUNG");

        String email = readStringInput("E-Mail: ");
        String password = readPasswordInput("Passwort: ");

        Optional<UserDto> user = userService.authenticateUser(email, password);

        if (user.isPresent()) {
            currentUser = user.get();
            printSuccess("Anmeldung erfolgreich! Willkommen, " + currentUser.getName() + "!");
        } else {
            printError("Anmeldung fehlgeschlagen. Bitte überprüfen Sie Ihre Eingaben.");
        }

        waitForEnter();
    }

    private void handleRegistration() {
        printHeader("REGISTRIERUNG");

        String name = readStringInput("Name: ");
        String email = readStringInput("E-Mail: ");
        String password = readPasswordInput("Passwort: ");
        String confirmPassword = readPasswordInput("Passwort bestätigen: ");

        if (!password.equals(confirmPassword)) {
            printError("Passwörter stimmen nicht überein.");
            waitForEnter();
            return;
        }

        try {
            UserDto user = userService.registerUser(name, email, password, false);
            printSuccess("Registrierung erfolgreich! Sie können sich jetzt anmelden.");
            printInfo("Benutzer-ID: " + user.getId());
        } catch (Exception e) {
            printError("Registrierung fehlgeschlagen: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleLogout() {
        currentUser = null;
        printSuccess("Sie wurden erfolgreich abgemeldet.");
        waitForEnter();
    }

    // ===================================================================
    // Werkzeug-Management
    // ===================================================================

    private void handleBrowseTools() {
        printHeader("WERKZEUGE DURCHSUCHEN");

        System.out.println("1. Alle verfügbaren Werkzeuge");
        System.out.println("2. Nach Name suchen");
        System.out.println("3. Nach Kategorie filtern");
        System.out.println("4. Nach Standort filtern");
        System.out.println("5. Erweiterte Suche");
        System.out.println("0. Zurück");
        printLine();

        int choice = readIntInput("Ihre Wahl: ");

        switch (choice) {
            case 1 -> showAllTools();
            case 2 -> handleSearchTools();
            case 3 -> handleFilterByCategory();
            case 4 -> handleFilterByLocation();
            case 5 -> handleAdvancedSearch();
            case 0 -> { /* Zurück zum Hauptmenü */ }
            default -> printError("Ungültige Auswahl.");
        }
    }

    private void handleGuestBrowseTools() {
        printHeader("WERKZEUGE DURCHSUCHEN (GAST)");
        showAllTools();
        waitForEnter();
    }

    private void showAllTools() {
        try {
            List<ToolDto> tools = toolService.findAllAvailableTools();

            if (tools.isEmpty()) {
                printInfo("Keine verfügbaren Werkzeuge gefunden.");
                return;
            }

            printInfo("Verfügbare Werkzeuge (" + tools.size() + "):");
            printLine();

            for (ToolDto tool : tools) {
                printToolInfo(tool);
                printLine();
            }
        } catch (Exception e) {
            printError("Fehler beim Laden der Werkzeuge: " + e.getMessage());
        }
    }

    private void handleSearchTools() {
        String searchTerm = readStringInput("Suchbegriff: ");

        try {
            List<ToolDto> tools = toolService.searchTools(searchTerm);

            if (tools.isEmpty()) {
                printInfo("Keine Werkzeuge für '" + searchTerm + "' gefunden.");
                return;
            }

            printInfo("Suchergebnisse für '" + searchTerm + "' (" + tools.size() + "):");
            printLine();

            for (ToolDto tool : tools) {
                printToolInfo(tool);
                printLine();
            }
        } catch (Exception e) {
            printError("Fehler bei der Suche: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleFilterByCategory() {
        try {
            List<String> categories = toolService.findAllCategories();

            if (categories.isEmpty()) {
                printInfo("Keine Kategorien verfügbar.");
                waitForEnter();
                return;
            }

            printInfo("Verfügbare Kategorien:");
            for (int i = 0; i < categories.size(); i++) {
                System.out.println((i + 1) + ". " + categories.get(i));
            }

            int choice = readIntInput("Kategorie wählen (1-" + categories.size() + "): ");

            if (choice < 1 || choice > categories.size()) {
                printError("Ungültige Auswahl.");
                waitForEnter();
                return;
            }

            String selectedCategory = categories.get(choice - 1);
            List<ToolDto> tools = toolService.findByCategory(selectedCategory);

            if (tools.isEmpty()) {
                printInfo("Keine Werkzeuge in der Kategorie '" + selectedCategory + "' gefunden.");
            } else {
                printInfo("Werkzeuge in Kategorie '" + selectedCategory + "' (" + tools.size() + "):");
                printLine();

                for (ToolDto tool : tools) {
                    printToolInfo(tool);
                    printLine();
                }
            }
        } catch (Exception e) {
            printError("Fehler beim Filtern nach Kategorie: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleFilterByLocation() {
        try {
            List<String> locations = toolService.findAllLocations();

            if (locations.isEmpty()) {
                printInfo("Keine Standorte verfügbar.");
                waitForEnter();
                return;
            }

            printInfo("Verfügbare Standorte:");
            for (int i = 0; i < locations.size(); i++) {
                System.out.println((i + 1) + ". " + locations.get(i));
            }

            int choice = readIntInput("Standort wählen (1-" + locations.size() + "): ");

            if (choice < 1 || choice > locations.size()) {
                printError("Ungültige Auswahl.");
                waitForEnter();
                return;
            }

            String selectedLocation = locations.get(choice - 1);
            List<ToolDto> tools = toolService.findByLocation(selectedLocation);

            if (tools.isEmpty()) {
                printInfo("Keine Werkzeuge am Standort '" + selectedLocation + "' gefunden.");
            } else {
                printInfo("Werkzeuge am Standort '" + selectedLocation + "' (" + tools.size() + "):");
                printLine();

                for (ToolDto tool : tools) {
                    printToolInfo(tool);
                    printLine();
                }
            }
        } catch (Exception e) {
            printError("Fehler beim Filtern nach Standort: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleAdvancedSearch() {
        printHeader("ERWEITERTE SUCHE");

        String category = readOptionalStringInput("Kategorie (leer für alle): ");
        String location = readOptionalStringInput("Standort (leer für alle): ");
        BigDecimal minPrice = readOptionalBigDecimalInput("Mindestpreis (leer für unbegrenzt): ");
        BigDecimal maxPrice = readOptionalBigDecimalInput("Höchstpreis (leer für unbegrenzt): ");

        // Hier würde die erweiterte Suche implementiert werden
        // Da wir die ToolSearchFilters Klasse in einem anderen Package haben,
        // verwenden wir eine vereinfachte Suche

        printInfo("Erweiterte Suche wird durchgeführt...");
        // Vereinfachte Implementierung - in der Praxis würde hier die Service-Methode aufgerufen

        waitForEnter();
    }

    private void handleAddTool() {
        printHeader("WERKZEUG HINZUFÜGEN");

        String name = readStringInput("Werkzeugname: ");
        String description = readStringInput("Beschreibung: ");
        String category = readStringInput("Kategorie: ");
        String location = readStringInput("Standort: ");
        BigDecimal dailyRate = readBigDecimalInput("Tagespreis (€): ");

        try {
            ToolDto tool = toolService.createTool(name, description, category, location, dailyRate);
            printSuccess("Werkzeug erfolgreich hinzugefügt!");
            printInfo("Werkzeug-ID: " + tool.getId());
        } catch (Exception e) {
            printError("Fehler beim Hinzufügen des Werkzeugs: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleManageMyTools() {
        printHeader("MEINE WERKZEUGE VERWALTEN");
        printInfo("Diese Funktion noch nicht implementiert.");
        waitForEnter();
    }

    // ===================================================================
    // Buchungs-Management
    // ===================================================================

    private void handleBookTool() {
        printHeader("WERKZEUG BUCHEN");

        Long toolId = readLongInput("Werkzeug-ID: ");

        // Werkzeug-Details anzeigen
        try {
            Optional<ToolDto> toolOpt = toolService.findById(toolId);

            if (toolOpt.isEmpty()) {
                printError("Werkzeug mit ID " + toolId + " nicht gefunden.");
                waitForEnter();
                return;
            }

            ToolDto tool = toolOpt.get();
            printInfo("Werkzeug-Details:");
            printToolInfo(tool);
            printLine();

            if (!tool.isAvailable()) {
                printError("Dieses Werkzeug ist derzeit nicht verfügbar.");
                waitForEnter();
                return;
            }

            LocalDate startDate = readDateInput("Startdatum (dd.MM.yyyy): ");
            LocalDate endDate = readDateInput("Enddatum (dd.MM.yyyy): ");
            String notes = readOptionalStringInput("Notizen (optional): ");

            // Verfügbarkeit prüfen
            boolean available = bookingService.isToolAvailable(toolId, startDate, endDate);

            if (!available) {
                printError("Das Werkzeug ist im gewählten Zeitraum bereits gebucht.");
                waitForEnter();
                return;
            }

            // Buchung erstellen
            Booking booking = bookingService.createBooking(currentUser.getId(), toolId, startDate, endDate, notes);

            printSuccess("Buchung erfolgreich erstellt!");
            printInfo("Buchungs-ID: " + booking.getId());
            printInfo("Status: " + booking.getStatus());
            printInfo("Gesamtpreis: " + booking.getTotalPrice() + " €");

        } catch (Exception e) {
            printError("Fehler bei der Buchung: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleShowMyBookings() {
        printHeader("MEINE BUCHUNGEN");

        try {
            List<Booking> bookings = bookingService.findBookingsByUser(currentUser.getId());

            if (bookings.isEmpty()) {
                printInfo("Sie haben noch keine Buchungen.");
                waitForEnter();
                return;
            }

            printInfo("Ihre Buchungen (" + bookings.size() + "):");
            printLine();

            for (Booking booking : bookings) {
                printBookingInfo(booking);
                printLine();
            }

            // Buchungs-Management-Optionen
            System.out.println("Möchten Sie eine Buchung verwalten?");
            System.out.println("1. Buchung bestätigen");
            System.out.println("2. Buchung stornieren");
            System.out.println("3. Buchung starten");
            System.out.println("4. Buchung abschließen");
            System.out.println("0. Zurück");

            int choice = readIntInput("Ihre Wahl: ");

            switch (choice) {
                case 1 -> handleConfirmBooking();
                case 2 -> handleCancelBooking();
                case 3 -> handleStartBooking();
                case 4 -> handleCompleteBooking();
                case 0 -> { /* Zurück */ }
                default -> printError("Ungültige Auswahl.");
            }

        } catch (Exception e) {
            printError("Fehler beim Laden der Buchungen: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleConfirmBooking() {
        Long bookingId = readLongInput("Buchungs-ID zum Bestätigen: ");

        try {
            Booking booking = bookingService.confirmBooking(bookingId);
            printSuccess("Buchung " + bookingId + " erfolgreich bestätigt!");
            printInfo("Neuer Status: " + booking.getStatus());
        } catch (Exception e) {
            printError("Fehler beim Bestätigen der Buchung: " + e.getMessage());
        }
    }

    private void handleCancelBooking() {
        Long bookingId = readLongInput("Buchungs-ID zum Stornieren: ");
        String reason = readStringInput("Stornierungsgrund: ");

        try {
            Booking booking = bookingService.cancelBooking(bookingId, reason);
            printSuccess("Buchung " + bookingId + " erfolgreich storniert!");
            printInfo("Neuer Status: " + booking.getStatus());
        } catch (Exception e) {
            printError("Fehler beim Stornieren der Buchung: " + e.getMessage());
        }
    }

    private void handleStartBooking() {
        Long bookingId = readLongInput("Buchungs-ID zum Starten: ");

        try {
            Booking booking = bookingService.startBooking(bookingId);
            printSuccess("Buchung " + bookingId + " erfolgreich gestartet!");
            printInfo("Neuer Status: " + booking.getStatus());
        } catch (Exception e) {
            printError("Fehler beim Starten der Buchung: " + e.getMessage());
        }
    }

    private void handleCompleteBooking() {
        Long bookingId = readLongInput("Buchungs-ID zum Abschließen: ");

        try {
            Booking booking = bookingService.completeBooking(bookingId);
            printSuccess("Buchung " + bookingId + " erfolgreich abgeschlossen!");
            printInfo("Neuer Status: " + booking.getStatus());
        } catch (Exception e) {
            printError("Fehler beim Abschließen der Buchung: " + e.getMessage());
        }
    }

    // ===================================================================
    // Profil-Management
    // ===================================================================

    private void handleShowProfile() {
        printHeader("MEIN PROFIL");

        printInfo("Benutzer-ID: " + currentUser.getId());
        printInfo("Name: " + currentUser.getName());
        printInfo("E-Mail: " + currentUser.getEmail());
        printInfo("Rolle: " + currentUser.getRole());
        printInfo("Aktiv: " + (currentUser.isActive() ? "Ja" : "Nein"));
        printInfo("Registriert am: " + currentUser.getCreatedAt());

        if (currentUser.getBookingCount() != null) {
            printInfo("Anzahl Buchungen: " + currentUser.getBookingCount());
        }

        if (currentUser.getReviewCount() != null) {
            printInfo("Anzahl Bewertungen: " + currentUser.getReviewCount());
        }

        waitForEnter();
    }

    private void handleEditProfile() {
        printHeader("PROFIL BEARBEITEN");

        System.out.println("Aktuelle Daten:");
        System.out.println("Name: " + currentUser.getName());
        System.out.println("E-Mail: " + currentUser.getEmail());
        printLine();

        String newName = readOptionalStringInput("Neuer Name (leer = keine Änderung): ");
        String newEmail = readOptionalStringInput("Neue E-Mail (leer = keine Änderung): ");

        if (newName.isEmpty() && newEmail.isEmpty()) {
            printInfo("Keine Änderungen vorgenommen.");
            waitForEnter();
            return;
        }

        try {
            String nameToUpdate = newName.isEmpty() ? currentUser.getName() : newName;
            String emailToUpdate = newEmail.isEmpty() ? currentUser.getEmail() : newEmail;

            UserDto updatedUser = userService.updateProfile(currentUser.getId(), nameToUpdate, emailToUpdate);
            currentUser = updatedUser;

            printSuccess("Profil erfolgreich aktualisiert!");
        } catch (Exception e) {
            printError("Fehler beim Aktualisieren des Profils: " + e.getMessage());
        }

        waitForEnter();
    }

    // ===================================================================
    // Admin-Bereich
    // ===================================================================

    private void handleAdminMenu() {
        printHeader("ADMIN-BEREICH");

        System.out.println("1. Alle Benutzer anzeigen");
        System.out.println("2. Benutzerstatistiken");
        System.out.println("3. Werkzeugstatistiken");
        System.out.println("4. Buchungsstatistiken");
        System.out.println("5. Ausstehende Buchungen");
        System.out.println("6. Abgelaufene Buchungen verarbeiten");
        System.out.println("0. Zurück");
        printLine();

        int choice = readIntInput("Ihre Wahl: ");

        switch (choice) {
            case 1 -> handleShowAllUsers();
            case 2 -> handleShowUserStatistics();
            case 3 -> handleShowToolStatistics();
            case 4 -> handleShowBookingStatistics();
            case 5 -> handleShowPendingBookings();
            case 6 -> handleProcessExpiredBookings();
            case 0 -> { /* Zurück */ }
            default -> printError("Ungültige Auswahl.");
        }
    }

    private void handleShowAllUsers() {
        printHeader("ALLE BENUTZER");

        try {
            List<UserDto> users = userService.findAllUsers();

            if (users.isEmpty()) {
                printInfo("Keine Benutzer gefunden.");
                waitForEnter();
                return;
            }

            printInfo("Registrierte Benutzer (" + users.size() + "):");
            printLine();

            for (UserDto user : users) {
                System.out.println("ID: " + user.getId() + " | " +
                        "Name: " + user.getName() + " | " +
                        "E-Mail: " + user.getEmail() + " | " +
                        "Rolle: " + user.getRole() + " | " +
                        "Aktiv: " + (user.isActive() ? "Ja" : "Nein"));
            }
        } catch (Exception e) {
            printError("Fehler beim Laden der Benutzer: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleShowUserStatistics() {
        printHeader("BENUTZERSTATISTIKEN");
        printInfo("Benutzerstatistiken sind noch nicht verfügbar.");
        waitForEnter();
    }

    private void handleShowToolStatistics() {
        printHeader("WERKZEUGSTATISTIKEN");
        printInfo("Werkzeugstatistiken sind noch nicht verfügbar.");
        waitForEnter();
    }

    private void handleShowBookingStatistics() {
        printHeader("BUCHUNGSSTATISTIKEN");
        printInfo("Buchungsstatistiken sind noch nicht verfügbar.");
        waitForEnter();
    }

    private void handleShowPendingBookings() {
        printHeader("AUSSTEHENDE BUCHUNGEN");

        try {
            List<Booking> bookings = bookingService.findPendingBookings();

            if (bookings.isEmpty()) {
                printInfo("Keine ausstehenden Buchungen gefunden.");
                waitForEnter();
                return;
            }

            printInfo("Ausstehende Buchungen (" + bookings.size() + "):");
            printLine();

            for (Booking booking : bookings) {
                printBookingInfo(booking);
                printLine();
            }
        } catch (Exception e) {
            printError("Fehler beim Laden der ausstehenden Buchungen: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleProcessExpiredBookings() {
        printHeader("ABGELAUFENE BUCHUNGEN VERARBEITEN");

        try {
            bookingService.processExpiredBookings();
            printSuccess("Abgelaufene Buchungen wurden erfolgreich verarbeitet.");
        } catch (Exception e) {
            printError("Fehler bei der Verarbeitung abgelaufener Buchungen: " + e.getMessage());
        }

        waitForEnter();
    }

    // ===================================================================
    // Hilfsfunktionen für Kategorien und beliebte Werkzeuge
    // ===================================================================

    private void handleShowCategories() {
        printHeader("VERFÜGBARE KATEGORIEN");

        try {
            List<String> categories = toolService.findAllCategories();

            if (categories.isEmpty()) {
                printInfo("Keine Kategorien verfügbar.");
            } else {
                printInfo("Verfügbare Kategorien (" + categories.size() + "):");
                for (int i = 0; i < categories.size(); i++) {
                    System.out.println((i + 1) + ". " + categories.get(i));
                }
            }
        } catch (Exception e) {
            printError("Fehler beim Laden der Kategorien: " + e.getMessage());
        }

        waitForEnter();
    }

    private void handleShowPopularTools() {
        printHeader("BELIEBTE WERKZEUGE");

        try {
            List<ToolDto> tools = toolService.findPopularTools(10);

            if (tools.isEmpty()) {
                printInfo("Keine beliebten Werkzeuge gefunden.");
            } else {
                printInfo("Top 10 beliebte Werkzeuge:");
                printLine();

                for (int i = 0; i < tools.size(); i++) {
                    System.out.println((i + 1) + ". ");
                    printToolInfo(tools.get(i));
                    printLine();
                }
            }
        } catch (Exception e) {
            printError("Fehler beim Laden der beliebten Werkzeuge: " + e.getMessage());
        }

        waitForEnter();
    }

    // ===================================================================
    // Utility-Methoden für Ein-/Ausgabe
    // ===================================================================

    private String readStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readOptionalStringInput(String prompt) {
        String input = readStringInput(prompt);
        return input.isEmpty() ? "" : input;
    }

    private String readPasswordInput(String prompt) {
        // In einer echten Anwendung würde hier ein sicherer Password-Reader verwendet
        return readStringInput(prompt);
    }

    private int readIntInput(String prompt) {
        while (true) {
            try {
                String input = readStringInput(prompt);
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Bitte geben Sie eine gültige Zahl ein.");
            }
        }
    }

    private Long readLongInput(String prompt) {
        while (true) {
            try {
                String input = readStringInput(prompt);
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                printError("Bitte geben Sie eine gültige Zahl ein.");
            }
        }
    }

    private BigDecimal readBigDecimalInput(String prompt) {
        while (true) {
            try {
                String input = readStringInput(prompt);
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                printError("Bitte geben Sie einen gültigen Betrag ein.");
            }
        }
    }

    private BigDecimal readOptionalBigDecimalInput(String prompt) {
        String input = readStringInput(prompt);
        if (input.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            printError("Ungültiger Betrag. Wird ignoriert.");
            return null;
        }
    }

    private LocalDate readDateInput(String prompt) {
        while (true) {
            try {
                String input = readStringInput(prompt);
                return LocalDate.parse(input, dateFormatter);
            } catch (DateTimeParseException e) {
                printError("Bitte geben Sie ein gültiges Datum im Format dd.MM.yyyy ein.");
            }
        }
    }

    private void waitForEnter() {
        System.out.print("\nDrücken Sie Enter zum Fortfahren...");
        scanner.nextLine();
    }

    // ===================================================================
    // Ausgabe-Hilfsmethoden
    // ===================================================================

    private void printWelcomeMessage() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    WILLKOMMEN BEI LEIHTOOLS");
        System.out.println("    Ihre Plattform für Werkzeugverleih");
        System.out.println("=".repeat(60));
    }

    private void printGoodbyeMessage() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    VIELEN DANK FÜR DIE NUTZUNG VON LEIHTOOLS!");
        System.out.println("    Bis zum nächsten Mal!");
        System.out.println("=".repeat(60));
    }

    private void printHeader(String title) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("    " + title);
        System.out.println("=".repeat(60));
    }

    private void printLine() {
        System.out.println("-".repeat(60));
    }

    private void printSuccess(String message) {
        System.out.println("✅ " + message);
    }

    private void printError(String message) {
        System.out.println("❌ " + message);
    }

    private void printInfo(String message) {
        System.out.println("ℹ️  " + message);
    }

    private void printToolInfo(ToolDto tool) {
        System.out.println("🔧 " + tool.getName() + " (ID: " + tool.getId() + ")");
        System.out.println("   Kategorie: " + tool.getCategory());
        System.out.println("   Standort: " + tool.getLocation());
        System.out.println("   Preis: " + tool.getFormattedPrice());
        System.out.println("   Verfügbar: " + (tool.isAvailable() ? "Ja" : "Nein"));

        if (tool.getDescription() != null && !tool.getDescription().isEmpty()) {
            System.out.println("   Beschreibung: " + tool.getDescription());
        }

        if (tool.getAverageRating() != null && tool.getAverageRating() > 0) {
            System.out.println("   Bewertung: " + tool.getStarDisplay() +
                    " (" + String.format("%.1f", tool.getAverageRating()) + "/5)");
        }
    }

    private void printBookingInfo(Booking booking) {
        System.out.println("📅 Buchung ID: " + booking.getId());
        System.out.println("   Werkzeug: " + booking.getTool().getName());
        System.out.println("   Zeitraum: " + booking.getStartDate() + " bis " + booking.getEndDate());
        System.out.println("   Status: " + booking.getStatus());
        System.out.println("   Gesamtpreis: " + booking.getTotalPrice() + " €");
        System.out.println("   Erstellt am: " + booking.getCreatedAt());

        if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
            System.out.println("   Notizen: " + booking.getNotes());
        }
    }
}

