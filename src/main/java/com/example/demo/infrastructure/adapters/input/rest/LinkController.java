package com.example.demo.infrastructure.adapters.input.rest;

import com.example.demo.application.service.LinkApplicationService;
import com.example.demo.domain.dto.CreateLinkRequest;
import com.example.demo.domain.dto.LinkResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
/**
 * Controlador REST para gestionar enlaces acortados.
 * PATRÓN HEXAGONAL: Adaptador de entrada que expone la API REST.
 */
@RestController
@RequestMapping("/api/links")
@CrossOrigin(origins = "*")
public class LinkController {

    private final LinkApplicationService linkApplicationService;

    public LinkController(LinkApplicationService linkApplicationService) {
        this.linkApplicationService = linkApplicationService;
    }

    /*sirve para crear un nuevo enlace acortado */
    @PostMapping
    public CompletableFuture<ResponseEntity<LinkResponse>> createLink(
            @RequestBody CreateLinkRequest request) {

        return linkApplicationService.createShortLink(request)
            .thenApply(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
            .exceptionally(ex -> {
                if (ex.getCause() instanceof IllegalArgumentException) {
                    return ResponseEntity.badRequest()
                        .body(null); 
                }
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            });
    }

    /*
     Obtiene todos los enlaces con sus metadatos.
    
     */
    @GetMapping
    public CompletableFuture<ResponseEntity<List<LinkResponse>>> getAllLinks() {
        return linkApplicationService.getAllLinks()
            .thenApply(ResponseEntity::ok)
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    /*
    Obtiene un enlace específico por su código acortado.
     */
    @GetMapping("/{shortCode}")
    public CompletableFuture<ResponseEntity<LinkResponse>> getLinkByShortCode(
            @PathVariable String shortCode) {

        return linkApplicationService.getLinkByShortCode(shortCode)
            .thenApply(link -> link
                .<ResponseEntity<LinkResponse>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.<LinkResponse>notFound().build()))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    /**
     * Redirige al enlace original usando el código acortado.
     */
    @GetMapping("/go/{shortCode}")
    public CompletableFuture<ResponseEntity<Void>> redirectToOriginal(
            @PathVariable String shortCode) {

        return linkApplicationService.getLinkByShortCode(shortCode)
            .thenApply(link -> link
                .map(linkResponse -> ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(linkResponse.getEnlaceOriginal()))
                    .<Void>build())
                .orElseGet(() -> ResponseEntity.notFound().build()))
            .exceptionally(ex -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    /**
     * Endpoint de health check para verificar que la API está funcionando.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("API de Acortador de Enlaces funcionando correctamente");
    }
}
