
package com.pm.pcmanager.model;

import com.google.firebase.firestore.DocumentId;

public class Componente {

    private String id;
    private String nombre;
    private String categoria;
    private String marca;
    private long precio;
    private String estado;

    // Constructor vacío para Firebase

    public Componente() {
    }

    // Constructor con datos

    public Componente(String id, String nombre,
                      String categoria, String marca,
                      long precio, String estado) {

        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.marca = marca;
        this.precio = precio;
        this.estado = estado;
    }

    // Getters y Setters

    @DocumentId
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public long getPrecio() {
        return precio;
    }

    public void setPrecio(long precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
