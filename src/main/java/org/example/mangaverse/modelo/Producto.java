package org.example.mangaverse.modelo;

public abstract class Producto implements Ivendible {

    private int id;
    private String codigo;
    private String titulo;
    private String autor;
    private String editorial;
    private double precioBase;
    private int stock;
    private Provedor provedor;

    public Producto(){

    }

    public Producto(int id, String codigo, String titulo, String autor, String editorial,
                    double precioBase, int stock, Provedor provedor)  {
        this.id = id;
        setCodigo(codigo);
        setTitulo(titulo);
        setAutor(autor);
        setEditorial(editorial);
        setPrecioBase(precioBase);
        setStock(stock);
        setProvedor(provedor);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id < 0){
            throw new IllegalArgumentException("El identificador no puede ser negativo");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if(codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El codigo no puede estar blanco");
        }
        this.codigo = codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if(titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("El codigo no puede estar vacio");
        }
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if(autor == null || autor.isBlank()){
            throw new IllegalArgumentException("El autor no puede estar vacio");
        }
        this.autor = autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        if(editorial == null || editorial.isBlank()){
            throw new IllegalArgumentException("La editorial la puede estar vacia");
        }
        this.editorial = editorial;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        if(precioBase<=0){
            throw new IllegalArgumentException("El precio base debe ser mayor que 0");
        }
        this.precioBase = precioBase;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if(stock<0){
            throw new IllegalArgumentException("El stock no puede ser un numero negativo");
        }
        this.stock = stock;
    }

    public Provedor getProvedor() {
        return provedor;
    }

    public void setProvedor(Provedor provedor) {
        if(provedor == null){
            throw new IllegalArgumentException("Debe ingresar un provedor valido");
        }
        this.provedor = provedor;
    }

    @Override
    public boolean estaDisponible() {
        return this.stock > 0;
    }

    public abstract String getTipoProducto();

    public double getPrecioFinal() {
        return calcularPrecioVenta();
    }

    @Override
    public String toString() {
        return "[" + codigo + "] " + titulo + " ($" + Math.round(calcularPrecioVenta()) + ")";
    }

}
