CREATE DATABASE IF NOT EXISTS acortador_enlaces;
USE acortador_enlaces;

CREATE TABLE IF NOT EXISTS enlaces (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    enlace_original TEXT NOT NULL COMMENT 'URL original completa',
    enlace_acortado VARCHAR(8) NOT NULL UNIQUE COMMENT 'Código acortado de 6-8 caracteres en Base62',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha y hora de creación',
    version BIGINT DEFAULT 0 COMMENT 'Versión para control de concurrencia optimista',
    INDEX idx_enlace_acortado (enlace_acortado),
    INDEX idx_fecha_creacion (fecha_creacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Tabla de enlaces acortados con concurrencia optimista';

-- ============================================================================
-- Inserción de datos de ejemplo
-- ============================================================================

-- Ejemplo 1: URL larga típica (longitud >= 50, se cacheará en Redis)
INSERT INTO enlaces (enlace_original, enlace_acortado, fecha_creacion) VALUES
(
    'https://www.ejemplo-super-largo.com/ruta/profunda/con/muchos/parametros/para/hacer/la/url/muy/extensa',
    'ABC123',
    NOW()
);

-- Ejemplo 2: URL mediana (longitud < 50, NO se cacheará)
INSERT INTO enlaces (enlace_original, enlace_acortado, fecha_creacion) VALUES
(
    'https://www.corta.com/ejemplo',
    'XYZ789',
    NOW()
);

-- Ejemplo 3: Otra URL larga para demostrar caché
INSERT INTO enlaces (enlace_original, enlace_acortado, fecha_creacion) VALUES
(
    'https://documentacion.ejemplo.com/tutoriales/javascript/como-usar-apis-rest-en-aplicaciones-modernas-2024',
    'DEF456',
    NOW()
);
