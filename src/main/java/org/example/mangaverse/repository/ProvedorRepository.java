package org.example.mangaverse.repository;

import org.example.mangaverse.conexion.ConexionBD;
import org.example.mangaverse.modelo.Provedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProvedorRepository {

    public List<Provedor> obtenerTodos() throws SQLException {
        List<Provedor> proveedores = new ArrayList<>();
        String sql = "SELECT * FROM proveedor";

        try (Connection cnx = ConexionBD.getConnection();
             Statement sentencia = cnx.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                Provedor p = new Provedor(
                        resultado.getInt("id"),
                        resultado.getString("rut"),
                        resultado.getString("nombre_empresa"),
                        resultado.getString("telefono"),
                        resultado.getString("correo"),
                        resultado.getString("direccion")
                );
                proveedores.add(p);
            }
        }
        return proveedores;
    }

    public void insertar(Provedor provedor) throws SQLException {
        String sql = "INSERT INTO proveedor (rut, nombre_empresa, telefono, correo, direccion) VALUES (?, ?, ?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setString(1, provedor.getRut());
            sentencia.setString(2, provedor.getNombreEmpresa());
            sentencia.setString(3, provedor.getTelefono());
            sentencia.setString(4, provedor.getCorreo());
            sentencia.setString(5, provedor.getDireccion());
            sentencia.executeUpdate();
        }
    }

}
