package com.example.demo.application.service;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Servicio de validación para URLs y descripciones.
 * Implementa las reglas de negocio de validación.
 */
public class ValidationService {

    /**
     * Valida que una cadena sea una URL válida.
     */
    public static boolean isValidUrl(String urlString) {
        try {
            URI uri = new URI(urlString);
            String scheme = uri.getScheme();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                && uri.getHost() != null;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /**
     * Valida la descripción:
     * - Mínimo 5 palabras
     * - Máximo 500 caracteres
     */
    public static boolean isValidDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return false;
        }

        // Validar longitud máxima
        if (description.length() > 500) {
            return false;
        }

        // Validar mínimo de palabras (5)
        String[] words = description.trim().split("\\s+");
        return words.length >= 5;
    }

    /**
     * Obtiene el número de palabras en una descripción.
     */
    public static int getWordCount(String description) {
        if (description == null || description.trim().isEmpty()) {
            return 0;
        }
        return description.trim().split("\\s+").length;
    }
}
