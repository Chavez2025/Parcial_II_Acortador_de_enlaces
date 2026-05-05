package com.example.demo.domain.dto;

/**
 * DTO para respuestas de enlaces acortados.
 */
public class LinkResponse {

    private Long id;
    private String enlaceOriginal;
    private String enlaceAcortado;
    private String enlaceImagen;
    private String descripcion;

    // Constructores
    public LinkResponse() {
    }

    public LinkResponse(Long id, String enlaceOriginal, String enlaceAcortado,
                       String enlaceImagen, String descripcion) {
        this.id = id;
        this.enlaceOriginal = enlaceOriginal;
        this.enlaceAcortado = enlaceAcortado;
        this.enlaceImagen = enlaceImagen;
        this.descripcion = descripcion;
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
