package com.leihtools.dto;

import java.time.LocalDateTime;

/**
 * ApiResponse - Einheitliche API-Antwortstruktur
 * 
 * Diese Klasse stellt eine konsistente Struktur für alle API-Antworten bereit.
 * 
 * Design Pattern: Data Transfer Object (DTO)
 * - Kapselt Antwortdaten für API-Kommunikation
 * - Einheitliche Struktur für Erfolg und Fehler
 * 
 * @param <T> Typ der Antwortdaten
 *
 */
public class ApiResponse<T> {
    
    private String message;
    private T data;
    private LocalDateTime timestamp;
    private boolean success;

    // Konstruktoren
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public ApiResponse(String message, T data) {
        this();
        this.message = message;
        this.data = data;
        this.success = true;
    }

    public ApiResponse(String message, T data, boolean success) {
        this();
        this.message = message;
        this.data = data;
        this.success = success;
    }

    // Statische Factory-Methoden
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(message, data, true);
    }

    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(message, null, true);
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(message, null, false);
    }

    public static <T> ApiResponse<T> error(String message, T data) {
        return new ApiResponse<>(message, data, false);
    }

    // Getter und Setter
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    public String toString() {
        return "ApiResponse{" +
                "message='" + message + '\'' +
                ", data=" + data +
                ", timestamp=" + timestamp +
                ", success=" + success +
                '}';
    }
}

