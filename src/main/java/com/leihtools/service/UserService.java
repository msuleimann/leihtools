package com.leihtools.service;

import com.leihtools.dto.UserDto;
import com.leihtools.entity.User;
import com.leihtools.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UserService - Benutzer-Service mit Strategy Pattern
 * 
 * Service-Klasse für Benutzer-Management mit verschiedenen Strategien
 * für Authentifizierung, Validierung und Benutzeroperationen.
 * 
 */
@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final UserValidationStrategy validationStrategy;
    private final UserAuthenticationStrategy authenticationStrategy;

    @Autowired
    public UserService(UserRepository userRepository, 
                      PasswordEncoder passwordEncoder,
                      ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
        this.validationStrategy = new DefaultUserValidationStrategy(userRepository);
        this.authenticationStrategy = new DefaultAuthenticationStrategy(passwordEncoder);
    }

    // ===================================================================
    // UserDetailsService Implementation (für Spring Security)
    // ===================================================================

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Benutzer nicht gefunden: " + email));
    }

    // ===================================================================
    // Benutzer-CRUD-Operationen
    // ===================================================================

    /**
     * Registriert einen neuen Benutzer
     * 
     * @param name Name
     * @param email E-Mail
     * @param password Passwort
     * @param isAdmin Admin-Flag
     * @return Erstellter Benutzer als DTO
     */
    public UserDto registerUser(String name, String email, String password, boolean isAdmin) {
        // Strategy Pattern: Validierung
        validationStrategy.validateRegistration(name, email, password);
        
        // Strategy Pattern: Passwort-Verschlüsselung
        String encodedPassword = authenticationStrategy.encodePassword(password);
        
        User user = new User(name, email, encodedPassword);
        user.setRole(isAdmin ? User.UserRole.ADMIN : User.UserRole.USER);
        
        User savedUser = userRepository.save(user);
        return UserDto.fromEntity(savedUser);
    }

    /**
     * Authentifiziert einen Benutzer
     * 
     * @param email E-Mail
     * @param password Passwort
     * @return Authentifizierter Benutzer als DTO
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> authenticateUser(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> authenticationStrategy.validatePassword(password, user.getPassword()))
                .filter(User::getActive)
                .map(UserDto::fromEntity);
    }

    /**
     * Findet einen Benutzer anhand der ID
     * 
     * @param id Benutzer-ID
     * @return Benutzer als DTO
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> findById(Long id) {
        return userRepository.findById(id)
                .map(UserDto::fromEntity);
    }

    /**
     * Findet einen Benutzer anhand der E-Mail
     * 
     * @param email E-Mail
     * @return Benutzer als DTO
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserDto::fromEntity);
    }

    /**
     * Findet alle aktiven Benutzer
     * 
     * @return Liste aktiver Benutzer
     */
    @Transactional(readOnly = true)
    public List<UserDto> findAllActiveUsers() {
        return userRepository.findByActiveTrue()
                .stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Sucht Benutzer nach verschiedenen Kriterien
     * 
     * @param searchTerm Suchbegriff
     * @return Liste der gefundenen Benutzer
     */
    @Transactional(readOnly = true)
    public List<UserDto> searchUsers(String searchTerm) {
        return userRepository.searchUsers(searchTerm)
                .stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Aktualisiert Benutzerprofil
     * 
     * @param userId Benutzer-ID
     * @param name Neuer Name
     * @param email Neue E-Mail
     * @return Aktualisierter Benutzer
     */
    public UserDto updateProfile(Long userId, String name, String email) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        
        // Validierung der neuen Daten
        if (!user.getEmail().equals(email)) {
            validationStrategy.validateEmailUnique(email);
        }
        
        user.setName(name);
        user.setEmail(email);
        
        User savedUser = userRepository.save(user);
        return UserDto.fromEntity(savedUser);
    }

    /**
     * Ändert das Passwort eines Benutzers
     * 
     * @param userId Benutzer-ID
     * @param currentPassword Aktuelles Passwort
     * @param newPassword Neues Passwort
     */
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        
        // Aktuelles Passwort validieren
        if (!authenticationStrategy.validatePassword(currentPassword, user.getPassword())) {
            throw new RuntimeException("Aktuelles Passwort ist falsch");
        }
        
        // Neues Passwort validieren und verschlüsseln
        validationStrategy.validatePassword(newPassword);
        String encodedPassword = authenticationStrategy.encodePassword(newPassword);
        
        user.setPassword(encodedPassword);
        userRepository.save(user);
    }

    /**
     * Deaktiviert einen Benutzer
     * 
     * @param userId Benutzer-ID
     */
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        
        user.setActive(false);
        userRepository.save(user);
    }

    /**
     * Aktiviert einen Benutzer
     * 
     * @param userId Benutzer-ID
     */
    public void activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        
        user.setActive(true);
        userRepository.save(user);
    }

    // ===================================================================
    // Admin-Operationen
    // ===================================================================

    /**
     * Findet alle Benutzer (Admin-Funktion)
     * 
     * @return Liste aller Benutzer
     */
    @Transactional(readOnly = true)
    public List<UserDto> findAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserDto::fromEntityWithStats)
                .collect(Collectors.toList());
    }

    /**
     * Befördert einen Benutzer zum Admin
     * 
     * @param userId Benutzer-ID
     */
    public void promoteToAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        
        user.setRole(User.UserRole.ADMIN);
        userRepository.save(user);
    }

    /**
     * Degradiert einen Admin zu einem normalen Benutzer
     * 
     * @param userId Benutzer-ID
     */
    public void demoteFromAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
        
        // Prüfen ob mindestens ein Admin übrig bleibt
        if (userRepository.countByRole(User.UserRole.ADMIN) <= 1) {
            throw new RuntimeException("Mindestens ein Admin muss vorhanden bleiben");
        }
        
        user.setRole(User.UserRole.USER);
        userRepository.save(user);
    }

    // ===================================================================
    // Statistiken und Analytics
    // ===================================================================

    /**
     * Findet die aktivsten Benutzer
     * 
     * @param limit Anzahl der Ergebnisse
     * @return Liste der aktivsten Benutzer
     */
    @Transactional(readOnly = true)
    public List<UserDto> findMostActiveUsers(int limit) {
        return userRepository.findMostActiveUsers(limit)
                .stream()
                .map(UserDto::fromEntityWithStats)
                .collect(Collectors.toList());
    }

    /**
     * Findet kürzlich registrierte Benutzer
     * 
     * @return Liste der kürzlich registrierten Benutzer
     */
    @Transactional(readOnly = true)
    public List<UserDto> findRecentlyRegistered() {
        return userRepository.findRecentlyRegistered()
                .stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Berechnet Benutzerstatistiken
     * 
     * @return Benutzerstatistiken
     */
    @Transactional(readOnly = true)
    public UserStatistics getUserStatistics() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActiveTrue();
        long adminUsers = userRepository.countByRole(User.UserRole.ADMIN);
        
        return new UserStatistics(totalUsers, activeUsers, adminUsers);
    }

    // ===================================================================
    // Utility Methods
    // ===================================================================

    /**
     * Prüft ob ein Benutzer existiert
     * 
     * @param email E-Mail
     * @return true wenn Benutzer existiert
     */
    @Transactional(readOnly = true)
    public boolean userExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Prüft ob ein Benutzer Admin ist
     * 
     * @param userId Benutzer-ID
     * @return true wenn Admin
     */
    @Transactional(readOnly = true)
    public boolean isAdmin(Long userId) {
        return userRepository.findById(userId)
                .map(User::isAdmin)
                .orElse(false);
    }
}

// ===================================================================
// Strategy Pattern Interfaces und Implementierungen
// ===================================================================

/**
 * Strategy Interface für Benutzer-Validierung
 */
interface UserValidationStrategy {
    void validateRegistration(String name, String email, String password);
    void validateEmailUnique(String email);
    void validatePassword(String password);
}

/**
 * Strategy Interface für Authentifizierung
 */
interface UserAuthenticationStrategy {
    String encodePassword(String password);
    boolean validatePassword(String rawPassword, String encodedPassword);
}

/**
 * Standard-Implementierung der Validierungsstrategie
 */
class DefaultUserValidationStrategy implements UserValidationStrategy {
    
    private final UserRepository userRepository;
    
    public DefaultUserValidationStrategy(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    public void validateRegistration(String name, String email, String password) {
        if (name == null || name.trim().length() < 2) {
            throw new RuntimeException("Name muss mindestens 2 Zeichen lang sein");
        }
        
        if (email == null || !email.contains("@")) {
            throw new RuntimeException("Ungültige E-Mail-Adresse");
        }
        
        validateEmailUnique(email);
        validatePassword(password);
    }
    
    @Override
    public void validateEmailUnique(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("E-Mail-Adresse bereits registriert");
        }
    }
    
    @Override
    public void validatePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new RuntimeException("Passwort muss mindestens 6 Zeichen lang sein");
        }
    }
}

/**
 * Standard-Implementierung der Authentifizierungsstrategie
 */
class DefaultAuthenticationStrategy implements UserAuthenticationStrategy {
    
    private final PasswordEncoder passwordEncoder;
    
    public DefaultAuthenticationStrategy(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
    
    @Override
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}

/**
 * Benutzerstatistiken DTO
 */
class UserStatistics {
    private final long totalUsers;
    private final long activeUsers;
    private final long adminUsers;
    
    public UserStatistics(long totalUsers, long activeUsers, long adminUsers) {
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
        this.adminUsers = adminUsers;
    }
    
    // Getter
    public long getTotalUsers() { return totalUsers; }
    public long getActiveUsers() { return activeUsers; }
    public long getAdminUsers() { return adminUsers; }
    public long getInactiveUsers() { return totalUsers - activeUsers; }
    public double getActiveUserPercentage() { 
        return totalUsers > 0 ? (double) activeUsers / totalUsers * 100 : 0; 
    }
}

