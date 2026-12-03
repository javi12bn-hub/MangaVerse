package org.example.mangaverse.modelo;

public class Provedor {

    private int id;
    private String rut;
    private String nombreEmpresa;
    private String telefono;
    private String correo;
    private String direccion;

    public Provedor() {
    }

    public Provedor(int id, String rut, String nombreEmpresa, String telefono, String correo, String direccion) {
        this.id = id;
        setRut(rut);
        setNombreEmpresa(nombreEmpresa);
        setTelefono(telefono);
        setCorreo(correo);
        setDireccion(direccion);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if(rut == null|| rut.trim().isEmpty()){
            throw new IllegalArgumentException("El rut no puede estar vacio ");
        }

        this.rut = rut.trim();
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        if(nombreEmpresa == null || nombreEmpresa.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre de la empresa no puede estar vacio");
        }
        this.nombreEmpresa = nombreEmpresa.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if(telefono == null || telefono.trim().isEmpty()){
            throw new IllegalArgumentException("El telefono es obligatorio");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if(correo == null || !correo.contains("@")){
            throw new IllegalArgumentException("Ingrese Un correo valido");
        }

        this.correo = correo.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if(direccion == null || direccion.trim().isEmpty()){
            throw new IllegalArgumentException("La direccion debe ser obligatoria");
        }
        this.direccion = direccion.trim();
    }


    @Override
    public String toString() {
        return nombreEmpresa + "(" +rut +")";
    }
}


