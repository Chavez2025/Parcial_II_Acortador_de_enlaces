package com.example.demo.infrastructure.adapters.output.persistence.mysql;

import com.example.demo.domain.entity.Link;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repositorio JPA para la entidad Link en MySQL.
 * Adaptador de salida (implementación del puerto LinkRepositoryPort).
 */
@Repository
public interface LinkJpaRepository extends JpaRepository<Link, Long> {
    Optional<Link> findByEnlaceAcortado(String enlaceAcortado);
    Optional<Link> findByEnlaceOriginal(String enlaceOriginal);
    boolean existsByEnlaceAcortado(String enlaceAcortado);
}
