package com.example.demo.application.service;

import com.example.demo.domain.dto.CreateLinkRequest;
import com.example.demo.domain.dto.LinkResponse;
import com.example.demo.domain.entity.Link;
import com.example.demo.domain.entity.LinkMetadata;
import com.example.demo.domain.ports.LinkRepositoryPort;
import com.example.demo.domain.ports.LinkMetadataRepositoryPort;
import com.example.demo.domain.ports.LinkCachePort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Servicio de aplicación para gestionar enlaces acortados.
 * Implementa lógica de concurrencia con CompletableFuture y @Async.
 * 
 * PATRÓN HEXAGONAL:
 * - Este servicio inyecta los puertos (interfaces) del dominio
 * - Orquesta el guardado concurrente en MySQL, MongoDB y Redis
 * - No depende de implementaciones específicas, solo de puertos
 */
@Service
public class LinkApplicationService {

    private final LinkRepositoryPort linkRepository;
    private final LinkMetadataRepositoryPort metadataRepository;
    private final LinkCachePort linkCache;

    public LinkApplicationService(
            LinkRepositoryPort linkRepository,
            LinkMetadataRepositoryPort metadataRepository,
            LinkCachePort linkCache) {
        this.linkRepository = linkRepository;
        this.metadataRepository = metadataRepository;
        this.linkCache = linkCache;
    }

    /**
     * Crea un nuevo enlace acortado de forma ASÍNCRONA y CONCURRENTE.
     * 
     * CONCURRENCIA:
     * 1. Valida entrada (síncrono)
     * 2. Genera hash (síncrono)
     * 3. Ejecuta 3 operaciones en paralelo:
     *    - Guarda en MySQL
     *    - Guarda en MongoDB
     *    - Cachea en Redis (si aplica la regla de longitud >= 50)
     * 
     * Esto evita bloqueos y permite manejar múltiples peticiones simultáneamente.
     */
    public CompletableFuture<LinkResponse> createShortLink(CreateLinkRequest request) {
        // VALIDACIONES síncronas
        if (!ValidationService.isValidUrl(request.getEnlaceOriginal())) {
            throw new IllegalArgumentException("URL original inválida");
        }

        if (!ValidationService.isValidUrl(request.getEnlaceImagen())) {
            throw new IllegalArgumentException("URL de imagen inválida");
        }

        if (!ValidationService.isValidDescription(request.getDescripcion())) {
            throw new IllegalArgumentException(
                "Descripción debe tener entre 5 y 500 caracteres (mínimo 5 palabras). " +
                "Palabras actuales: " + ValidationService.getWordCount(request.getDescripcion())
            );
        }

        // Generar hash único
        String hash = Base62EncoderService.generateHash();
        while (linkRepository.existsByEnlaceAcortado(hash)) {
            hash = Base62EncoderService.generateHash();
        }

        // Crear entidades
        Link link = new Link(request.getEnlaceOriginal(), hash);
        LinkMetadata metadata = new LinkMetadata(
            hash,
            request.getEnlaceImagen(),
            request.getDescripcion()
        );
        metadata.setId(hash);

        // EJECUCIÓN CONCURRENTE: Guardar en 3 bases de datos en paralelo
        CompletableFuture<Link> saveMySQLFuture = saveToMySQL(link);
        CompletableFuture<LinkMetadata> saveMongoFuture = saveToMongoDB(metadata);
        CompletableFuture<Void> cacheRedisFuture = cacheInRedis(
            request.getEnlaceOriginal(),
            hash
        );

        // Esperar a que todas las operaciones se completen
        return CompletableFuture.allOf(
            saveMySQLFuture,
            saveMongoFuture,
            cacheRedisFuture
        ).thenCompose(v -> CompletableFuture.supplyAsync(() -> {
            // Construir respuesta después de que todas las operaciones terminen
            Link savedLink = saveMySQLFuture.join();
            LinkMetadata savedMetadata = saveMongoFuture.join();

            return new LinkResponse(
                savedLink.getId(),
                savedLink.getEnlaceOriginal(),
                savedLink.getEnlaceAcortado(),
                savedMetadata.getEnlaceImagen(),
                savedMetadata.getDescripcion()
            );
        }));
    }

    /**
     * Guarda el enlace en MySQL de forma asíncrona.
     * @Async ejecuta esto en un thread pool separado para no bloquear.
     */
    @Async
    private CompletableFuture<Link> saveToMySQL(Link link) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return linkRepository.save(link);
            } catch (Exception e) {
                throw new RuntimeException("Error guardando en MySQL: " + e.getMessage(), e);
            }
        });
    }

    /**
     * Guarda los metadatos en MongoDB de forma asíncrona.
     */
    @Async
    private CompletableFuture<LinkMetadata> saveToMongoDB(LinkMetadata metadata) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return metadataRepository.save(metadata);
            } catch (Exception e) {
                throw new RuntimeException("Error guardando en MongoDB: " + e.getMessage(), e);
            }
        });
    }

    /**
     * Cachea en Redis con regla: solo si enlaceOriginal.length() >= 50.
     */
    @Async
    private CompletableFuture<Void> cacheInRedis(String enlaceOriginal, String enlaceAcortado) {
        return CompletableFuture.runAsync(() -> {
            try {
                if (enlaceOriginal.length() >= 50) {
                    linkCache.cacheLink(enlaceOriginal, enlaceAcortado);
                }
            } catch (Exception e) {
                // Log pero no fallar todo el proceso si Redis falla
                System.err.println("Advertencia: Error en Redis: " + e.getMessage());
            }
        });
    }

    /**
     * Obtiene todos los enlaces con sus metadatos.
     */
    public CompletableFuture<List<LinkResponse>> getAllLinks() {
        return CompletableFuture.supplyAsync(() -> {
            List<Link> links = linkRepository.findAll();
            return links.stream().map(link -> {
                Optional<LinkMetadata> metadata = metadataRepository.findByEnlaceAcortado(
                    link.getEnlaceAcortado()
                );

                LinkMetadata meta = metadata.orElseGet(() -> 
                    new LinkMetadata(link.getEnlaceAcortado(), "", "")
                );

                return new LinkResponse(
                    link.getId(),
                    link.getEnlaceOriginal(),
                    link.getEnlaceAcortado(),
                    meta.getEnlaceImagen(),
                    meta.getDescripcion()
                );
            }).collect(Collectors.toList());
        });
    }

    /**
     * Obtiene un enlace por su código acortado.
     */
    public CompletableFuture<Optional<LinkResponse>> getLinkByShortCode(String shortCode) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<Link> link = linkRepository.findByEnlaceAcortado(shortCode);
            
            if (link.isPresent()) {
                Link l = link.get();
                Optional<LinkMetadata> metadata = metadataRepository.findByEnlaceAcortado(shortCode);
                LinkMetadata meta = metadata.orElseGet(() -> 
                    new LinkMetadata(shortCode, "", "")
                );

                return Optional.of(new LinkResponse(
                    l.getId(),
                    l.getEnlaceOriginal(),
                    l.getEnlaceAcortado(),
                    meta.getEnlaceImagen(),
                    meta.getDescripcion()
                ));
            }

            return Optional.empty();
        });
    }
}
