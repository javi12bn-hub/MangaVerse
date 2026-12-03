package org.example.mangaverse.repository;

import org.example.mangaverse.conexion.ConexionBD;
import org.example.mangaverse.modelo.BoxSet;
import org.example.mangaverse.modelo.MangaIndividual;
import org.example.mangaverse.modelo.Producto;
import org.example.mangaverse.modelo.Provedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {

    public List<Producto> obtenerTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();

        String sql = "SELECT p.*, pr.rut, pr.nombre_empresa, pr.telefono, pr.correo, pr.direccion " +
                "FROM producto p " +
                "INNER JOIN proveedor pr ON p.id_proveedor = pr.id";

        try (Connection cnx = ConexionBD.getConnection();
             Statement sentencia = cnx.createStatement();
             ResultSet resultado = sentencia.executeQuery(sql)) {

            while (resultado.next()) {
                Provedor provedor = new Provedor(
                        resultado.getInt("id_proveedor"),
                        resultado.getString("rut"),
                        resultado.getString("nombre_empresa"),
                        resultado.getString("telefono"),
                        resultado.getString("correo"),
                        resultado.getString("direccion")
                );

                int id = resultado.getInt("id");
                String codigo = resultado.getString("codigo");
                String titulo = resultado.getString("titulo");
                String autor = resultado.getString("autor");
                String editorial = resultado.getString("editorial");
                double precioBase = resultado.getDouble("precio_base");
                int stock = resultado.getInt("stock");

                if (resultado.getInt("id_tipo") == 1) {
                    int numeroTomo = resultado.getInt("numero_tomo");
                    String genero = resultado.getString("genero");
                    boolean edicionEspecial = resultado.getBoolean("edicion_especial");

                    MangaIndividual manga = new MangaIndividual(
                            id, codigo, titulo, autor, editorial,
                            precioBase, stock, provedor,
                            numeroTomo, genero, edicionEspecial
                    );
                    productos.add(manga);

                } else if (resultado.getInt("id_tipo") == 2) {
                    int cantidadTomos = resultado.getInt("cantidad_tomos");
                    boolean incluyePoster = resultado.getBoolean("incluye_poster");
                    double porcentajeDescuento = resultado.getDouble("porcentaje_descuento");

                    BoxSet box = new BoxSet(
                            id, codigo, titulo, autor, editorial,
                            precioBase, stock, provedor,
                            cantidadTomos, incluyePoster, porcentajeDescuento
                    );
                    productos.add(box);
                }
            }
        }
        return productos;
    }

    public void insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO producto " +
                "(id_tipo, id_proveedor, codigo, titulo, autor, editorial, precio_base, stock, " +
                "numero_tomo, genero, edicion_especial, " +
                "cantidad_tomos, incluye_poster, porcentaje_descuento) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(2, producto.getProvedor().getId());
            sentencia.setString(3, producto.getCodigo());
            sentencia.setString(4, producto.getTitulo());
            sentencia.setString(5, producto.getAutor());
            sentencia.setString(6, producto.getEditorial());
            sentencia.setDouble(7, producto.getPrecioBase());
            sentencia.setInt(8, producto.getStock());

            if (producto instanceof MangaIndividual manga) {
                sentencia.setInt(1, 1);
                sentencia.setInt(9, manga.getNumeroTomo());
                sentencia.setString(10, manga.getGenero());
                sentencia.setBoolean(11, manga.isEdicionEspecial());
                sentencia.setNull(12, Types.INTEGER);
                sentencia.setNull(13, Types.BOOLEAN);
                sentencia.setNull(14, Types.DECIMAL);

            } else if (producto instanceof BoxSet box) {
                sentencia.setInt(1, 2);
                sentencia.setNull(9, Types.INTEGER);
                sentencia.setNull(10, Types.VARCHAR);
                sentencia.setNull(11, Types.BOOLEAN);
                sentencia.setInt(12, box.getCantidadTomos());
                sentencia.setBoolean(13, box.isIncluyePoster());
                sentencia.setDouble(14, box.getPorcentajeDescuento());

            } else {
                throw new IllegalArgumentException("Tipo de producto no válido.");
            }

            sentencia.executeUpdate();
        }
    }

    public void actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE producto SET " +
                "id_proveedor = ?, codigo = ?, titulo = ?, autor = ?, editorial = ?, precio_base = ?, stock = ?, " +
                "numero_tomo = ?, genero = ?, edicion_especial = ?, " +
                "cantidad_tomos = ?, incluye_poster = ?, porcentaje_descuento = ? " +
                "WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, producto.getProvedor().getId());
            sentencia.setString(2, producto.getCodigo());
            sentencia.setString(3, producto.getTitulo());
            sentencia.setString(4, producto.getAutor());
            sentencia.setString(5, producto.getEditorial());
            sentencia.setDouble(6, producto.getPrecioBase());
            sentencia.setInt(7, producto.getStock());

            if (producto instanceof MangaIndividual manga) {
                sentencia.setInt(8, manga.getNumeroTomo());
                sentencia.setString(9, manga.getGenero());
                sentencia.setBoolean(10, manga.isEdicionEspecial());
                sentencia.setNull(11, Types.INTEGER);
                sentencia.setNull(12, Types.BOOLEAN);
                sentencia.setNull(13, Types.DECIMAL);

            } else if (producto instanceof BoxSet box) {
                sentencia.setNull(8, Types.INTEGER);
                sentencia.setNull(9, Types.VARCHAR);
                sentencia.setNull(10, Types.BOOLEAN);
                sentencia.setInt(11, box.getCantidadTomos());
                sentencia.setBoolean(12, box.isIncluyePoster());
                sentencia.setDouble(13, box.getPorcentajeDescuento());

            } else {
                throw new IllegalArgumentException("Tipo de producto no válido.");
            }

            sentencia.setInt(14, producto.getId());
            sentencia.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM producto WHERE id = ?";

        try (Connection cnx = ConexionBD.getConnection();
             PreparedStatement sentencia = cnx.prepareStatement(sql)) {

            sentencia.setInt(1, id);
            sentencia.executeUpdate();

        }
    }
}