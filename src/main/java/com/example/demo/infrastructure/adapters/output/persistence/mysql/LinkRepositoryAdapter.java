package com.example.demo.infrastructure.adapters.output.persistence.mysql;

import com.example.demo.domain.entity.Link;
import com.example.demo.domain.ports.LinkRepositoryPort;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.List;

/**
 * Adaptador que implementa el puerto LinkRepositoryPort usando JPA.
 * Este adaptador es la implementación concreta del puerto del dominio.
 * 
 * PATRÓN HEXAGONAL:
 * - Esta clase implementa el puerto LinkRepositoryPort del dominio
 * - Delega a LinkJpaRepository para las operaciones
 * - Puede ser reemplazada por otra implementación sin afectar el dominio
 */
@Component
public class LinkRepositoryAdapter implements LinkRepositoryPort {

    private final LinkJpaRepository linkJpaRepository;

    public LinkRepositoryAdapter(LinkJpaRepository linkJpaRepository) {
        this.linkJpaRepository = linkJpaRepository;
    }

    @Override
    public Link save(Link link) {
        return linkJpaRepository.save(link);
    }

    @Override
    public Optional<Link> findByEnlaceAcortado(String enlaceAcortado) {
        return linkJpaRepository.findByEnlaceAcortado(enlaceAcortado);
    }

    @Override
    public Optional<Link> findByEnlaceOriginal(String enlaceOriginal) {
        return linkJpaRepository.findByEnlaceOriginal(enlaceOriginal);
    }

    @Override
    public List<Link> findAll() {
        return linkJpaRepository.findAll();
    }

    @Override
    public Optional<Link> findById(Long id) {
        return linkJpaRepository.findById(id);
    }

    @Override
    public boolean existsByEnlaceAcortado(String enlaceAcortado) {
        return linkJpaRepository.existsByEnlaceAcortado(enlaceAcortado);
    }
}
