package org.example.mangaverse.modelo;

public class BoxSet extends Producto{

    private int cantidadTomos;
    private boolean incluyePoster;
    private double porcentajeDescuento;

    public BoxSet() {

    }

    public BoxSet(int cantidadTomos, boolean incluyePoster, double porcentajeDescuento) {
        this.cantidadTomos = cantidadTomos;
        this.incluyePoster = incluyePoster;
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public BoxSet(int id, String codigo, String titulo, String autor, String editorial, double precioBase, int stock, Provedor provedor, int cantidadTomos, boolean incluyePoster, double porcentajeDescuento) {
        super(id, codigo, titulo, autor, editorial, precioBase, stock, provedor);
        setCantidadTomos(cantidadTomos);
        this.incluyePoster = incluyePoster;
        setPorcentajeDescuento(porcentajeDescuento);
    }


    public int getCantidadTomos() {
        return cantidadTomos;
    }

    public int setCantidadTomos(int cantidadTomos) {
        if(cantidadTomos < 2){
            throw new IllegalArgumentException("Un box debe traer al menos 2 tomos");
        }
        this.cantidadTomos = cantidadTomos;
        return cantidadTomos;
    }

    public boolean isIncluyePoster() {
        return incluyePoster;
    }

    public void setIncluyePoster(boolean incluyePoster) {
        this.incluyePoster = incluyePoster;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(double porcentajeDescuento) {
        if(porcentajeDescuento < 0 || porcentajeDescuento > 50){
            throw new IllegalArgumentException("El descuento debe ser entre un 0% y 50%");
        }
        this.porcentajeDescuento = porcentajeDescuento;
    }

    @Override
    public String getTipoProducto() {
        return "Box set";
    }

    @Override
    public double calcularPrecioVenta() {
        double precioConIva = getPrecioBase() * 1.19;
        double descuento = precioConIva * (porcentajeDescuento/100.0);
        return precioConIva-descuento;
    }
}
