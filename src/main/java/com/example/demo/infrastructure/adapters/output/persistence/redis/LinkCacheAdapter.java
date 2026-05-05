package com.example.demo.infrastructure.adapters.output.persistence.redis;

import com.example.demo.domain.ports.LinkCachePort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Adaptador que implementa el puerto LinkCachePort usando Redis.
 * 
 * REGLA DE CACHÉ:
 * Solo cachea enlaces originales cuya longitud sea >= 50 caracteres.
 * Esto reduce el uso de memoria en Redis enfocándose en URLs largas.
 * 
 * TTL: 7 días (604800 segundos)
 */
@Component
public class LinkCacheAdapter implements LinkCachePort {

    private final StringRedisTemplate redisTemplate;
    private static final String CACHE_PREFIX = "link:";
    private static final long CACHE_TTL_SECONDS = 604800L; // 7 días

    public LinkCacheAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Cachea un enlace solo si enlaceOriginal.length() >= 50.
     */
    @Override
    public void cacheLink(String enlaceOriginal, String enlaceAcortado) {
        // Aplicar la regla: solo cachear si longitud >= 50
        if (enlaceOriginal.length() >= 50) {
            String key = CACHE_PREFIX + enlaceOriginal;
            redisTemplate.opsForValue().set(key, enlaceAcortado, CACHE_TTL_SECONDS, TimeUnit.SECONDS);
        }
    }

    @Override
    public Optional<String> getFromCache(String enlaceOriginal) {
        String key = CACHE_PREFIX + enlaceOriginal;
        String value = redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(value);
    }

    @Override
    public void removeFromCache(String enlaceOriginal) {
        String key = CACHE_PREFIX + enlaceOriginal;
        redisTemplate.delete(key);
    }

    @Override
    public boolean isCached(String enlaceOriginal) {
        String key = CACHE_PREFIX + enlaceOriginal;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public void clearCache() {
        // Eliminar todas las claves con el prefijo
        redisTemplate.delete(redisTemplate.keys(CACHE_PREFIX + "*"));
    }
}
