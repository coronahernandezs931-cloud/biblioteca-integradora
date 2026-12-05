package com.biblioteca.multas.dto;

public class MultaResponse {
    private String seccion;
    private int diasAtraso;
    private double multaPorDia;
    private double multaTotal;

    public MultaResponse(String seccion, int diasAtraso, double multaPorDia, double multaTotal) {
        this.seccion = seccion;
        this.diasAtraso = diasAtraso;
        this.multaPorDia = multaPorDia;
        this.multaTotal = multaTotal;
    }

    public String getSeccion() {
        return seccion;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    public double getMultaPorDia() {
        return multaPorDia;
    }

    public double getMultaTotal() {
        return multaTotal;
    }
}
