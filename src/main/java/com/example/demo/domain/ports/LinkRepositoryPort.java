package com.example.demo.domain.ports;

import com.example.demo.domain.entity.Link;
import java.util.Optional;
import java.util.List;

/**
 * Puerto de salida (interfaz) para la persistencia de enlaces en MySQL.
 * Esta interfaz está en la capa de dominio e independiente de implementaciones específicas.
 */
public interface LinkRepositoryPort {

    /**
     * Guarda un nuevo enlace en la base de datos.
     */
    Link save(Link link);

    /**
     * Busca un enlace por su enlace acortado.
     */
    Optional<Link> findByEnlaceAcortado(String enlaceAcortado);

    /**
     * Busca un enlace por su enlace original.
     */
    Optional<Link> findByEnlaceOriginal(String enlaceOriginal);

    /**
     * Obtiene todos los enlaces.
     */
    List<Link> findAll();

    /**
     * Busca un enlace por su ID.
     */
    Optional<Link> findById(Long id);

    /**
     * Verifica si existe un enlace con un código acortado específico.
     */
    boolean existsByEnlaceAcortado(String enlaceAcortado);
}
