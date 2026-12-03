package org.example.mangaverse.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.mangaverse.modelo.BoxSet;
import org.example.mangaverse.modelo.MangaIndividual;
import org.example.mangaverse.modelo.Producto;
import org.example.mangaverse.modelo.Provedor;
import org.example.mangaverse.repository.ProductoRepository;
import org.example.mangaverse.repository.ProvedorRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de ProductoRepository y ProvedorRepository.
 */
public class MainController {

    private final ProductoRepository productoRepositorio = new ProductoRepository();
    private final ProvedorRepository provedorRepositorio = new ProvedorRepository();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TIPO_MANGA = "Manga Individual";
    private static final String TIPO_BOXSET = "Box set";

    // Datos comunes del producto
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtEditorial;
    @FXML private TextField txtPrecioBase;
    @FXML private TextField txtStock;
    @FXML private ComboBox<Provedor> cbProvedor;

    // Manga Individual
    @FXML private TextField txtNumeroTomo;
    @FXML private TextField txtGenero;
    @FXML private CheckBox chkEdicionEspecial;

    // Box Set
    @FXML private TextField txtCantidadTomos;
    @FXML private TextField txtPorcentajeDescuento;
    @FXML private CheckBox chkIncluyePoster;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // Panel lateral de Proveedor
    @FXML private TextField txtRutProvedor;
    @FXML private TextField txtEmpresaProvedor;
    @FXML private TextField txtTelefonoProvedor;
    @FXML private TextField txtCorreoProvedor;
    @FXML private TextField txtDireccionProvedor;

    // Tabla
    @FXML private TableView<Producto> tabla;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colCodigo;
    @FXML private TableColumn<Producto, String> colTitulo;
    @FXML private TableColumn<Producto, String> colAutor;
    @FXML private TableColumn<Producto, String> colProvedor;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, String> colPrecioVenta;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Producto enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(TIPO_MANGA, TIPO_BOXSET));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoProducto()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colAutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAutor()));
        colProvedor.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getProvedor() != null ? c.getValue().getProvedor().getNombreEmpresa() : "Sin proveedor"));
        colStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStock()));
        colPrecioVenta.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecioVenta())));
        tabla.setPlaceholder(new Label("No hay productos para mostrar."));

        limpiarFormulario();
        cargarProvedores();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        Producto producto;
        try {
            producto = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                productoRepositorio.insertar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " registrado correctamente.");
            } else {
                producto.setId(enEdicion.getId());
                productoRepositorio.actualizar(producto);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(producto) + " actualizado correctamente.");
            }
        } catch (SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipoProducto());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigo());
        txtTitulo.setText(seleccionado.getTitulo());
        txtAutor.setText(seleccionado.getAutor());
        txtEditorial.setText(seleccionado.getEditorial());
        txtPrecioBase.setText(String.valueOf(seleccionado.getPrecioBase()));
        txtStock.setText(String.valueOf(seleccionado.getStock()));

        if (seleccionado.getProvedor() != null) {
            for (Provedor p : cbProvedor.getItems()) {
                if (p.getId() == seleccionado.getProvedor().getId()) {
                    cbProvedor.setValue(p);
                    break;
                }
            }
        }

        if (seleccionado instanceof MangaIndividual manga) {
            txtNumeroTomo.setText(String.valueOf(manga.getNumeroTomo()));
            txtGenero.setText(manga.getGenero());
            chkEdicionEspecial.setSelected(manga.isEdicionEspecial());
        } else if (seleccionado instanceof BoxSet box) {
            txtCantidadTomos.setText(String.valueOf(box.getCantidadTomos()));
            txtPorcentajeDescuento.setText(String.valueOf(box.getPorcentajeDescuento()));
            chkIncluyePoster.setSelected(box.isIncluyePoster());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }
        try {
            productoRepositorio.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onGuardarProvedor() {
        Provedor nuevo;
        try {
            nuevo = new Provedor(
                    0,
                    txtRutProvedor.getText(),
                    txtEmpresaProvedor.getText(),
                    txtTelefonoProvedor.getText(),
                    txtCorreoProvedor.getText(),
                    txtDireccionProvedor.getText()
            );
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            provedorRepositorio.insertar(nuevo);
            cargarProvedores();
            limpiarFormularioProvedor();
            mostrarExito("Proveedor " + nuevo.getNombreEmpresa() + " registrado correctamente.");
        } catch (SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los productos desde la base de datos y los muestra en la tabla. */
    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(productoRepositorio.obtenerTodos()));
        } catch (SQLException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer los productos: " + e.getMessage());
        }
    }

    /** Vuelve a leer todos los proveedores desde la base de datos y los carga en el ComboBox. */
    private void cargarProvedores() {
        try {
            List<Provedor> lista = provedorRepositorio.obtenerTodos();
            cbProvedor.setItems(FXCollections.observableArrayList(lista));
        } catch (SQLException e) {
            cbProvedor.getItems().clear();
            mostrarError("Error al leer los proveedores: " + e.getMessage());
        }
    }

    private Producto crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        String autor = txtAutor.getText();
        String editorial = txtEditorial.getText();
        double precioBase = leerDecimal(txtPrecioBase.getText(), "Precio base: debe ser un número.");
        int stock = leerEntero(txtStock.getText(), "Stock: debe ser un número entero.");
        Provedor provedor = cbProvedor.getValue();

        if (TIPO_MANGA.equals(tipo)) {
            int numeroTomo = leerEntero(txtNumeroTomo.getText(), "N° de tomo: debe ser un número entero.");
            String genero = txtGenero.getText();
            boolean edicionEspecial = chkEdicionEspecial.isSelected();
            return new MangaIndividual(0, codigo, titulo, autor, editorial, precioBase, stock, provedor,
                    numeroTomo, genero, edicionEspecial);
        }

        int cantidadTomos = leerEntero(txtCantidadTomos.getText(), "Cantidad de tomos: debe ser un número entero.");
        double descuento = leerDecimal(txtPorcentajeDescuento.getText(), "Descuento (%): debe ser un número.");
        boolean incluyePoster = chkIncluyePoster.isSelected();
        return new BoxSet(0, codigo, titulo, autor, editorial, precioBase, stock, provedor,
                cantidadTomos, incluyePoster, descuento);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esTipo1 = TIPO_MANGA.equals(cbTipo.getValue());
        boolean esTipo2 = TIPO_BOXSET.equals(cbTipo.getValue());
        txtNumeroTomo.setDisable(!esTipo1);
        txtGenero.setDisable(!esTipo1);
        chkEdicionEspecial.setDisable(!esTipo1);
        txtCantidadTomos.setDisable(!esTipo2);
        txtPorcentajeDescuento.setDisable(!esTipo2);
        chkIncluyePoster.setDisable(!esTipo2);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtTitulo.clear();
        txtAutor.clear();
        txtEditorial.clear();
        txtPrecioBase.clear();
        txtStock.clear();
        cbProvedor.setValue(null);
        txtNumeroTomo.clear();
        txtGenero.clear();
        chkEdicionEspecial.setSelected(false);
        txtCantidadTomos.clear();
        txtPorcentajeDescuento.clear();
        chkIncluyePoster.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private void limpiarFormularioProvedor() {
        txtRutProvedor.clear();
        txtEmpresaProvedor.clear();
        txtTelefonoProvedor.clear();
        txtCorreoProvedor.clear();
        txtDireccionProvedor.clear();
    }

    private String describir(Producto registro) {
        return registro.getCodigo() + " (" + registro.getTipoProducto() + ")";
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}