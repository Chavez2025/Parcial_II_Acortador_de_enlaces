package com.example.demo.domain.dto;

/**
 * DTO para solicitudes de creación de enlaces.
 * Contiene validación de datos de entrada.
 */
public class CreateLinkRequest {

    private String enlaceOriginal;
    private String enlaceImagen;
    private String descripcion;

    // Constructores
    public CreateLinkRequest() {
    }

    public CreateLinkRequest(String enlaceOriginal, String enlaceImagen, String descripcion) {
        this.enlaceOriginal = enlaceOriginal;
        this.enlaceImagen = enlaceImagen;
        this.descripcion = descripcion;
    }

    // Getters y Setters
    public String getEnlaceOriginal() {
        return enlaceOriginal;
    }

    public void setEnlaceOriginal(String enlaceOriginal) {
        this.enlaceOriginal = enlaceOriginal;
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
