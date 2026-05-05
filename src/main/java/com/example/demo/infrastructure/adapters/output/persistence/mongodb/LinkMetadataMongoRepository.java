package com.example.demo.infrastructure.adapters.output.persistence.mongodb;

import com.example.demo.domain.entity.LinkMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repositorio MongoDB para la entidad LinkMetadata.
 */
@Repository
public interface LinkMetadataMongoRepository extends MongoRepository<LinkMetadata, String> {
    Optional<LinkMetadata> findByEnlaceAcortado(String enlaceAcortado);
    void deleteByEnlaceAcortado(String enlaceAcortado);
}
