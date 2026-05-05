package com.example.demo.domain.ports;

import com.example.demo.domain.entity.LinkMetadata;
import java.util.Optional;
import java.util.List;

/**
 * Puerto de salida (interfaz) para la persistencia en MongoDB.
 * Almacena metadatos como imagen y descripción del enlace.
 */
public interface LinkMetadataRepositoryPort {

    /**
     * Guarda metadatos de un enlace en MongoDB.
     */
    LinkMetadata save(LinkMetadata metadata);

    /**
     * Busca metadatos por enlace acortado.
     */
    Optional<LinkMetadata> findByEnlaceAcortado(String enlaceAcortado);

    /**
     * Obtiene todos los metadatos.
     */
    List<LinkMetadata> findAll();

    /**
     * Elimina metadatos por enlace acortado.
     */
    void deleteByEnlaceAcortado(String enlaceAcortado);
}
