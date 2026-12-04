package com.munozr.panaderiaypasteleria.model;

import java.io.IOException;
import java.util.List;

public class Pastel extends Producto {
    public static final String TIPO = "Pastel";
    private Boolean tieneRelleno = false;
    private String sabor;

    public Pastel() {
        setTipo(TIPO);
    }

    public Pastel(Long id, Double precio, String descripcion, Boolean esVegano, int stock) {
        super(id, precio, descripcion, esVegano, stock);
        setTipo(TIPO);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    public Boolean getTieneRelleno() {
        return tieneRelleno;
    }

    public void setTieneRelleno(Boolean tieneRelleno) {
        this.tieneRelleno = tieneRelleno;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) throws IOException {
        List<String> tipos = List.of("Chocolate", "Vainilla", "Frutilla");
        if (sabor == null || !tipos.contains(sabor)) {
            throw new IOException("Ingrese un tipo de sabor valido.");
        }
        this.sabor = sabor;
    }
}