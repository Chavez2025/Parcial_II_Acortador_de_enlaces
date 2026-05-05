package com.example.demo.domain.ports;

import java.util.Optional;

/**
 * Puerto de salida (interfaz) para la persistencia en Redis.
 * Implementa lógica de caché con regla: solo cachea enlaces originales con longitud >= 50 caracteres.
 */
public interface LinkCachePort {

    /**
     * Almacena un enlace acortado en caché si cumple la regla (longitud original >= 50).
     */
    void cacheLink(String enlaceOriginal, String enlaceAcortado);

    /**
     * Recupera un enlace acortado del caché.
     */
    Optional<String> getFromCache(String enlaceOriginal);

    /**
     * Elimina un enlace del caché.
     */
    void removeFromCache(String enlaceOriginal);

    /**
     * Verifica si un enlace está en caché.
     */
    boolean isCached(String enlaceOriginal);

    /**
     * Limpia todo el caché.
     */
    void clearCache();
}
