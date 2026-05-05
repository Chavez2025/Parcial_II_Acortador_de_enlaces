package com.example.demo.application.service;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Servicio para generar códigos hash únicos de 6-8 caracteres en Base62.
 * Base62 incluye: 0-9, a-z, A-Z (62 caracteres totales).
 */
public class Base62EncoderService {

    private static final String BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    /**
     * Genera un código hash único de 6-8 caracteres en Base62.
     * La longitud es aleatoria entre 6 y 8 para más variabilidad.
     */
    public static String generateHash() {
        int length = ThreadLocalRandom.current().nextInt(3) + 6; // 6, 7, u 8
        StringBuilder hash = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = ThreadLocalRandom.current().nextInt(BASE62_CHARS.length());
            hash.append(BASE62_CHARS.charAt(index));
        }

        return hash.toString();
    }

    /**
     * Genera múltiples hashes en caso de colisión.
     */
    public static String generateUniqueHash(java.util.Set<String> existingHashes) {
        String hash;
        int attempts = 0;
        do {
            hash = generateHash();
            attempts++;
        } while (existingHashes.contains(hash) && attempts < 100);

        if (attempts >= 100) {
            throw new IllegalStateException("No se pudo generar un hash único después de 100 intentos");
        }

        return hash;
    }

    /**
     * Convierte un número a Base62.
     */
    public static String encode(long number) {
        if (number == 0) return "0";

        StringBuilder result = new StringBuilder();
        while (number > 0) {
            result.insert(0, BASE62_CHARS.charAt((int) (number % 62)));
            number /= 62;
        }
        return result.toString();
    }

    /**
     * Convierte desde Base62 a número.
     */
    public static long decode(String encoded) {
        long result = 0;
        long power = 1;

        for (int i = encoded.length() - 1; i >= 0; i--) {
            int digit = BASE62_CHARS.indexOf(encoded.charAt(i));
            if (digit == -1) {
                throw new IllegalArgumentException("Carácter inválido en Base62: " + encoded.charAt(i));
            }
            result += digit * power;
            power *= 62;
        }

        return result;
    }
}
