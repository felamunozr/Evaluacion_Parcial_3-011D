package com.munozr.panaderiaypasteleria.model;

import java.io.IOException;
import java.util.List;

public class Pan extends Producto {
    public static final String TIPO = "Pan";
    private Boolean esIntegral = false;
    private String tipoPan = "";

    public Pan() {
        setTipo(TIPO);
    }

    public Pan(Long id, Double precio, String descripcion, Boolean esVegano, int stock) {
        super(id, precio, descripcion, esVegano, stock);
        setTipo(TIPO);
    }

    @Override
    public String getTipo() { return TIPO; }
    public Boolean getEsIntegral() { return esIntegral; }

    public void setEsIntegral(Boolean esIntegral) { this.esIntegral = esIntegral;}
    public String getTipoPan() { return tipoPan;}

    public void setTipoPan(String tipoPan) throws IOException {
        List<String> tipos = List.of("Marraqueta", "Hallulla", "Molde");

        if (tipoPan == null || !tipos.contains(tipoPan)) {
            throw new IOException("Ingrese un tipo de pan valido.");
        }
        this.tipoPan = tipoPan;
    }
}