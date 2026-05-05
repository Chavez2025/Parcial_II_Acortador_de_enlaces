package com.example.demo.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad de dominio para representar un enlace acortado.
 * Esta entidad respeta la independencia del dominio sin dependencias de frameworks específicos.
 */
@Entity
@Table(name = "enlaces")
public class Link {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enlace_original", columnDefinition = "TEXT", nullable = false)
    private String enlaceOriginal;

    @Column(name = "enlace_acortado", length = 8, nullable = false, unique = true)
    private String enlaceAcortado;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Version
    @Column(name = "version")
    private Long version;

    // Constructores
    public Link() {
    }

    public Link(String enlaceOriginal, String enlaceAcortado) {
        this.enlaceOriginal = enlaceOriginal;
        this.enlaceAcortado = enlaceAcortado;
        this.fechaCreacion = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnlaceOriginal() {
        return enlaceOriginal;
    }

    public void setEnlaceOriginal(String enlaceOriginal) {
        this.enlaceOriginal = enlaceOriginal;
    }

    public String getEnlaceAcortado() {
        return enlaceAcortado;
    }

    public void setEnlaceAcortado(String enlaceAcortado) {
        this.enlaceAcortado = enlaceAcortado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
