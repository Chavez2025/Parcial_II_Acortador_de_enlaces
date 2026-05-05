package com.example.demo.domain.entity;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

/**
 * Entidad de dominio para MongoDB que almacena metadatos de enlaces.
 * Contiene imagen y descripción del enlace acortado.
 */
@Document(collection = "link_metadata")
public class LinkMetadata {

    @MongoId
    private String id;

    private String enlaceAcortado;

    private String enlaceImagen;

    private String descripcion;

    // Constructores
    public LinkMetadata() {
    }

    public LinkMetadata(String enlaceAcortado, String enlaceImagen, String descripcion) {
        this.id = enlaceAcortado;
        this.enlaceAcortado = enlaceAcortado;
        this.enlaceImagen = enlaceImagen;
        this.descripcion = descripcion;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEnlaceAcortado() {
        return enlaceAcortado;
    }

    public void setEnlaceAcortado(String enlaceAcortado) {
        this.enlaceAcortado = enlaceAcortado;
    }

    public String getEnlaceImagen() {
        return enlaceImagen;
    }

    public void setEnlaceImagen(String enlaceImagen) {
        this.enlaceImagen = enlaceImagen;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
