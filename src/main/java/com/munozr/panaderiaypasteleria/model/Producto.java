package com.munozr.panaderiaypasteleria.model;

public abstract class Producto {
    private Long id;

    private Double precio;
    private String descripcion = "";

    private Boolean esVegano = false;
    private Integer stock;

    public static String TIPO = "";

    public Producto(){}

    public Producto(Long id, Double precio, String descripcion, Boolean esVegano, Integer stock) {
        this.id = id;
        this.precio = precio;
        this.descripcion = descripcion;
        this.esVegano = esVegano;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {this.id = id;}

    public Double getPrecio() {
        return precio;
    }
    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Boolean getEsVegano() {
        return esVegano;
    }
    public void setEsVegano(Boolean esVegano) {
        this.esVegano = esVegano;
    }

    public int getStock() {
        return stock;
    }
    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getTipo() {return TIPO; }
    public void setTipo(String tipoProducto) { TIPO = tipoProducto; }
}