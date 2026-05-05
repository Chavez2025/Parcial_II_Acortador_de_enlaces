package com.example.demo.infrastructure.adapters.output.persistence.mongodb;

import com.example.demo.domain.entity.LinkMetadata;
import com.example.demo.domain.ports.LinkMetadataRepositoryPort;
import org.springframework.stereotype.Component;
import java.util.Optional;
import java.util.List;

/**
 * Adaptador que implementa el puerto LinkMetadataRepositoryPort usando MongoDB.
 * PATRÓN HEXAGONAL: Implementación concreta del puerto del dominio.
 */
@Component
public class LinkMetadataRepositoryAdapter implements LinkMetadataRepositoryPort {

    private final LinkMetadataMongoRepository mongoRepository;

    public LinkMetadataRepositoryAdapter(LinkMetadataMongoRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    @Override
    public LinkMetadata save(LinkMetadata metadata) {
        return mongoRepository.save(metadata);
    }

    @Override
    public Optional<LinkMetadata> findByEnlaceAcortado(String enlaceAcortado) {
        return mongoRepository.findByEnlaceAcortado(enlaceAcortado);
    }

    @Override
    public List<LinkMetadata> findAll() {
        return mongoRepository.findAll();
    }

    @Override
    public void deleteByEnlaceAcortado(String enlaceAcortado) {
        mongoRepository.deleteByEnlaceAcortado(enlaceAcortado);
    }
}
