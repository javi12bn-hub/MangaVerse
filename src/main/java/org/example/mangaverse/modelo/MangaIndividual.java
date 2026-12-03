package org.example.mangaverse.modelo;

public class MangaIndividual extends Producto{

    private int numeroTomo;
    private String genero;
    private boolean edicionEspecial;

    public MangaIndividual(){

    }

    public MangaIndividual(int numeroTomo, String genero, boolean edicionEspecial) {
        this.numeroTomo = numeroTomo;
        this.genero = genero;
        this.edicionEspecial = edicionEspecial;
    }

    public MangaIndividual(int id, String codigo, String titulo, String autor, String editorial, double precioBase, int stock, Provedor provedor, int numeroTomo, String genero, boolean edicionEspecial) {
        super(id, codigo, titulo, autor, editorial, precioBase, stock, provedor);
        this.numeroTomo = numeroTomo;
        this.genero = genero;
        this.edicionEspecial = edicionEspecial;
    }

    public int getNumeroTomo() {
        return numeroTomo;
    }

    public void setNumeroTomo(int numeroTomo) {
        if(numeroTomo < 0){
            throw new IllegalArgumentException("El numero de tomo debe ser mayor a 0");
        }

        this.numeroTomo = numeroTomo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if(genero == null || genero.trim().isEmpty()){
            throw new IllegalArgumentException("El genero es obligatorio ");
        }
        this.genero = genero;
    }

    public boolean isEdicionEspecial() {
        return edicionEspecial;
    }

    public void setEdicionEspecial(boolean edicionEspecial) {
        this.edicionEspecial = edicionEspecial;
    }

    @Override
    public String getTipoProducto() {
        return "manga individual";

    }

    @Override
    public double calcularPrecioVenta() {
        double precioConIva = getPrecioBase() * 1.19;
        return edicionEspecial ? precioConIva*1.15: precioConIva;
    }
}
