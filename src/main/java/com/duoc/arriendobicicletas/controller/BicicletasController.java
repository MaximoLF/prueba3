package com.duoc.arriendobicicletas.controller;

import com.duoc.arriendobicicletas.model.Bicicleta;
import com.duoc.arriendobicicletas.model.BicicletaElectrica;
import com.duoc.arriendobicicletas.model.BicicletaMontana;
import com.duoc.arriendobicicletas.model.BicicletaRuta;
import com.duoc.arriendobicicletas.repository.BicicletasRepository;
import com.duoc.arriendobicicletas.repository.BicicletasRepositoryImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Optional;

public class BicicletasController {
    private Bicicleta bicicletaSeleccionada = null;
    private final BicicletasRepository repo;
    private final ObservableList<Bicicleta> masterData = FXCollections.observableArrayList();
    private FilteredList<Bicicleta> filteredData;

    public BicicletasController() {
        this.repo = new BicicletasRepositoryImpl();
    }

    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecioDia;
    @FXML private CheckBox chkUsada;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private Label lblSubtipo;
    @FXML private ComboBox<String> cmbSubtipo;
    @FXML private CheckBox chkEspecial;
    @FXML private HBox boxElectrica;
    @FXML private TextField txtAutonomia;
    @FXML private TextField txtBateriaWh;

    @FXML private Label lblModo;
    @FXML private Button btnGuardar;
    @FXML public Button btnEliminar;

    @FXML private TextField txtFiltroBusqueda;
    @FXML private ComboBox<String> cmbFiltroCategoria;
    @FXML private Label lblContador;

    @FXML private TableView<Bicicleta> tableBicicletas;
    @FXML private TableColumn<Bicicleta, Long> colId;
    @FXML private TableColumn<Bicicleta, String> colDescripcion;
    @FXML private TableColumn<Bicicleta, Integer> colAnio;
    @FXML private TableColumn<Bicicleta, String> colUsada;
    @FXML private TableColumn<Bicicleta, String> colDetalle;
    @FXML private TableColumn<Bicicleta, String> colPrecioDia;
    @FXML private TableColumn<Bicicleta, String> colPrecioSemanal;

    @FXML
    public void initialize() {
        configurarFormulario();
        configurarColumnas();
        configurarFiltrosTabla();
        cargarTabla();

        tableBicicletas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarBicicletaEnFormulario(seleccionado);
            }
        });
    }

    private void configurarFormulario() {
        cmbCategoria.setItems(FXCollections.observableArrayList("Montaña", "Ruta", "Eléctrica"));

        cmbCategoria.valueProperty().addListener((obs, anterior, actual) -> {
            if ("Montaña".equals(actual)) {
                lblSubtipo.setText("Tipo montaña:");
                cmbSubtipo.setItems(FXCollections.observableArrayList("Cross Country", "Enduro", "Downhill"));
                cmbSubtipo.getSelectionModel().selectFirst();
                chkEspecial.setText("¿Tiene suspensión?");
                chkEspecial.setSelected(false);
                mostrarCamposElectrica(false);
            } else if ("Ruta".equals(actual)) {
                lblSubtipo.setText("Tipo ruta:");
                cmbSubtipo.setItems(FXCollections.observableArrayList("Ruta", "Gravel", "Urbana"));
                cmbSubtipo.getSelectionModel().selectFirst();
                chkEspecial.setText("¿Es eléctrica?");
                chkEspecial.setSelected(false);
                mostrarCamposElectrica(false);
            } else if ("Eléctrica".equals(actual)) {
                lblSubtipo.setText("Tipo motor:");
                cmbSubtipo.setItems(FXCollections.observableArrayList("Central", "Trasero"));
                cmbSubtipo.getSelectionModel().selectFirst();
                chkEspecial.setText("¿Incluye cargador?");
                chkEspecial.setSelected(true);
                mostrarCamposElectrica(true);
            }
        });
        cmbCategoria.getSelectionModel().selectFirst();
    }

    private void mostrarCamposElectrica(boolean visible) {
        boxElectrica.setVisible(visible);
        boxElectrica.setManaged(visible);
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioFabricacion"));
        colPrecioDia.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("$%.0f", cellData.getValue().getPrecioDia())));

        colUsada.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().isUsada() ? "Sí (10% dcto)" : "No (Nueva)"));

        colDetalle.setCellValueFactory(cellData -> {
            Bicicleta b = cellData.getValue();
            if (b instanceof BicicletaMontana bm) {
                return new SimpleStringProperty("Montaña - " + bm.getTipoMontana() +
                        " (" + (bm.isTieneSuspension() ? "Con suspensión" : "Rígida") + ")");
            } else if (b instanceof BicicletaRuta br) {
                return new SimpleStringProperty("Ruta - " + br.getTipoRuta() +
                        " (" + (br.isEsElectrica() ? "Eléctrica" : "Convencional") + ")");
            } else if (b instanceof BicicletaElectrica be) {
                return new SimpleStringProperty(String.format("Eléctrica - Motor %s | %d km | %.0f Wh (%s)",
                        be.getTipoMotor(), be.getAutonomiaKm(), be.getCapacidadBateriaWh(),
                        be.isIncluyeCargador() ? "Con cargador" : "Sin cargador"));
            }
            return new SimpleStringProperty("Otro");
        });

        colPrecioSemanal.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("$%.0f", cellData.getValue().getPrecioSemanal())));
    }

    private void configurarFiltrosTabla() {
        cmbFiltroCategoria.setItems(FXCollections.observableArrayList("Todas", "Montaña", "Ruta", "Eléctrica"));
        cmbFiltroCategoria.getSelectionModel().selectFirst();

        filteredData = new FilteredList<>(masterData, p -> true);

        txtFiltroBusqueda.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroCategoria.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        SortedList<Bicicleta> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableBicicletas.comparatorProperty());
        tableBicicletas.setItems(sortedData);
    }

    private void aplicarFiltros() {
        String texto = txtFiltroBusqueda.getText() == null ? "" : txtFiltroBusqueda.getText().trim().toLowerCase();
        String catFiltro = cmbFiltroCategoria.getValue();

        filteredData.setPredicate(bici -> {
            boolean coincideCategoria = true;
            if ("Montaña".equals(catFiltro)) {
                coincideCategoria = bici instanceof BicicletaMontana;
            } else if ("Ruta".equals(catFiltro)) {
                coincideCategoria = bici instanceof BicicletaRuta;
            } else if ("Eléctrica".equals(catFiltro)) {
                coincideCategoria = bici instanceof BicicletaElectrica;
            }

            if (!coincideCategoria) return false;
            if (texto.isEmpty()) return true;

            String infoExtra = "";
            if (bici instanceof BicicletaMontana bm) infoExtra = bm.getTipoMontana();
            else if (bici instanceof BicicletaRuta br) infoExtra = br.getTipoRuta();
            else if (bici instanceof BicicletaElectrica be) infoExtra = be.getTipoMotor() + " " + be.getAutonomiaKm();

            return bici.getDescripcion().toLowerCase().contains(texto)
                    || String.valueOf(bici.getAnioFabricacion()).contains(texto)
                    || String.valueOf(bici.getId()).equals(texto)
                    || infoExtra.toLowerCase().contains(texto);
        });

        actualizarContador();
    }

    private void actualizarContador() {
        lblContador.setText("Mostrando " + filteredData.size() + " de " + masterData.size() + " registros");
    }

    private void cargarBicicletaEnFormulario(Bicicleta bici) {
        limpiarEstilosError();
        this.bicicletaSeleccionada = bici;
        txtDescripcion.setText(bici.getDescripcion());
        txtAnio.setText(String.valueOf(bici.getAnioFabricacion()));
        txtPrecioDia.setText(String.valueOf(bici.getPrecioDia()));
        chkUsada.setSelected(bici.isUsada());

        if (bici instanceof BicicletaMontana bm) {
            cmbCategoria.setValue("Montaña");
            cmbSubtipo.setValue(bm.getTipoMontana());
            chkEspecial.setSelected(bm.isTieneSuspension());
        } else if (bici instanceof BicicletaRuta br) {
            cmbCategoria.setValue("Ruta");
            cmbSubtipo.setValue(br.getTipoRuta());
            chkEspecial.setSelected(br.isEsElectrica());
        } else if (bici instanceof BicicletaElectrica be) {
            cmbCategoria.setValue("Eléctrica");
            cmbSubtipo.setValue(be.getTipoMotor());
            chkEspecial.setSelected(be.isIncluyeCargador());
            txtAutonomia.setText(String.valueOf(be.getAutonomiaKm()));
            txtBateriaWh.setText(String.valueOf(be.getCapacidadBateriaWh()));
        }

        cmbCategoria.setDisable(true);
        lblModo.setText("Modo: Editando ID #" + bici.getId());
        btnGuardar.setText("Actualizar Bicicleta");
        btnEliminar.setDisable(false);
    }

    @FXML
    public void guardarBicicleta() {
        String resultadoReglas = this.reglasDeNegocio();
        if (!resultadoReglas.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Error de validación", resultadoReglas);
            return;
        }

        try {
            String descripcion = txtDescripcion.getText().trim();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            double precioDia = Double.parseDouble(txtPrecioDia.getText().trim());
            boolean usada = chkUsada.isSelected();
            String categoria = cmbCategoria.getValue();
            String subtipo = cmbSubtipo.getValue();
            boolean flagEspecial = chkEspecial.isSelected();

            long id = (bicicletaSeleccionada != null) ? bicicletaSeleccionada.getId() : 0;

            Bicicleta biciGuardar;
            if ("Montaña".equals(categoria)) {
                biciGuardar = new BicicletaMontana(id, usada, descripcion, anio, precioDia, flagEspecial, subtipo);
            } else if ("Ruta".equals(categoria)) {
                biciGuardar = new BicicletaRuta(id, usada, descripcion, anio, precioDia, flagEspecial, subtipo);
            } else {
                int autonomia = Integer.parseInt(txtAutonomia.getText().trim());
                double bateriaWh = Double.parseDouble(txtBateriaWh.getText().trim());
                biciGuardar = new BicicletaElectrica(id, usada, descripcion, anio, precioDia,
                        subtipo, flagEspecial, autonomia, bateriaWh);
            }

            if (bicicletaSeleccionada == null) {
                repo.crearBicicleta(biciGuardar);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "Bicicleta guardada correctamente.");
            } else {
                Alert confirmarActualizar = new Alert(Alert.AlertType.CONFIRMATION);
                confirmarActualizar.setTitle("Confirmar actualización");
                confirmarActualizar.setHeaderText("¿Estás seguro de actualizar la bicicleta ID #" + id + "?");
                confirmarActualizar.setContentText("Se guardarán los cambios en la base de datos Oracle.");

                Optional<ButtonType> resultado = confirmarActualizar.showAndWait();
                if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                    repo.actualizarBicicleta(id, biciGuardar);
                } else {
                    return;
                }
            }

            limpiarFormulario();
            cargarTabla();

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato inválido en modelo", e.getMessage());
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de persistencia", "Ocurrió un problema al guardar: " + e.getMessage());
        }
    }

    @FXML
    public void buscarPorId() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Búsqueda por ID en Oracle DB");
        dialog.setHeaderText("Consultar bicicleta por identificador único");
        dialog.setContentText("Ingrese el ID de la bicicleta:");

        Optional<String> resultado = dialog.showAndWait();
        if (resultado.isPresent()) {
            String input = resultado.get().trim();
            try {
                long idBuscado = Long.parseLong(input);
                if (idBuscado <= 0) {
                    mostrarAlerta(Alert.AlertType.WARNING, "ID inválido", "El ID debe ser un número entero positivo.");
                    return;
                }

                // Flujo completo: Controller -> Repository -> DAO -> Oracle DB
                Bicicleta encontrada = repo.obtenerBicicletaPorId(idBuscado);

                if (encontrada == null) {
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados",
                            "No existe ninguna bicicleta registrada con el ID #" + idBuscado + ".");
                } else {
                    String detalleEspecifico;
                    if (encontrada instanceof BicicletaMontana bm) {
                        detalleEspecifico = "Categoría: Montaña (" + bm.getTipoMontana() + ")\n" +
                                "Suspensión: " + (bm.isTieneSuspension() ? "Sí" : "No");
                    } else if (encontrada instanceof BicicletaRuta br) {
                        detalleEspecifico = "Categoría: Ruta (" + br.getTipoRuta() + ")\n" +
                                "Asistencia eléctrica: " + (br.isEsElectrica() ? "Sí" : "No");
                    } else if (encontrada instanceof BicicletaElectrica be) {
                        detalleEspecifico = "Categoría: Eléctrica (Motor " + be.getTipoMotor() + ")\n" +
                                "Autonomía: " + be.getAutonomiaKm() + " km | Batería: " + be.getCapacidadBateriaWh() + " Wh\n" +
                                "Cargador: " + (be.isIncluyeCargador() ? "Incluido" : "No incluido");
                    } else {
                        detalleEspecifico = "Categoría: Estándar";
                    }

                    String ficha = String.format(
                            "ID: #%d\nDescripción: %s\nAño: %d\nEstado: %s\n%s\nPrecio por día: $%.0f\nPrecio semanal: $%.0f",
                            encontrada.getId(),
                            encontrada.getDescripcion(),
                            encontrada.getAnioFabricacion(),
                            encontrada.isUsada() ? "Usada (10% dcto semanal)" : "Nueva",
                            detalleEspecifico,
                            encontrada.getPrecioDia(),
                            encontrada.getPrecioSemanal()
                    );

                    mostrarAlerta(Alert.AlertType.INFORMATION, "Ficha de Bicicleta #" + idBuscado, ficha);
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Formato inválido", "Debe ingresar un número entero válido para el ID.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de consulta", "Error al consultar Oracle DB: " + e.getMessage());
            }
        }
    }

    @FXML
    public void limpiarFormulario() {
        limpiarEstilosError();
        bicicletaSeleccionada = null;
        txtDescripcion.clear();
        txtAnio.clear();
        txtPrecioDia.clear();
        txtAutonomia.clear();
        txtBateriaWh.clear();
        chkUsada.setSelected(false);
        cmbCategoria.setDisable(false);
        cmbCategoria.getSelectionModel().selectFirst();
        chkEspecial.setSelected(false);
        tableBicicletas.getSelectionModel().clearSelection();

        lblModo.setText("Modo: Nueva Bicicleta");
        btnGuardar.setText("Guardar Bicicleta");
        btnEliminar.setDisable(true);
    }

    private void cargarTabla() {
        try {
            List<Bicicleta> lista = repo.obtenerBicicletas();
            masterData.setAll(lista);
            aplicarFiltros();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin conexión a Oracle", "No se pudo cargar la tabla: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public void eliminarBicicleta(ActionEvent actionEvent) {
        if (bicicletaSeleccionada == null) return;

        Alert eliminarAlerta = new Alert(Alert.AlertType.CONFIRMATION);
        eliminarAlerta.setTitle("Confirmar eliminación");
        eliminarAlerta.setHeaderText("¿Estás seguro de eliminar '" + bicicletaSeleccionada.getDescripcion() + "'?");
        eliminarAlerta.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = eliminarAlerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            repo.eliminarBicicletaPorId(bicicletaSeleccionada.getId());
            limpiarFormulario();
            cargarTabla();
        }
    }

    private void limpiarEstilosError() {
        String normal = "";
        txtDescripcion.setStyle(normal);
        txtAnio.setStyle(normal);
        txtPrecioDia.setStyle(normal);
        txtAutonomia.setStyle(normal);
        txtBateriaWh.setStyle(normal);
    }

    private void marcarError(Control control) {
        control.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 1.5px; -fx-border-radius: 3px;");
    }

    private String reglasDeNegocio() {
        limpiarEstilosError();
        StringBuilder mensaje = new StringBuilder();

        if (txtDescripcion.getText().trim().isEmpty()) {
            mensaje.append("• La descripción no puede estar vacía.\n");
            marcarError(txtDescripcion);
        }

        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 1950 || anio > 2027) {
                mensaje.append("• El año debe estar entre 1950 y 2027.\n");
                marcarError(txtAnio);
            }
        } catch (NumberFormatException e) {
            mensaje.append("• El año de fabricación debe ser un número entero válido.\n");
            marcarError(txtAnio);
        }

        try {
            double precio = Double.parseDouble(txtPrecioDia.getText().trim());
            if (precio <= 0) {
                mensaje.append("• El precio por día debe ser mayor a 0.\n");
                marcarError(txtPrecioDia);
            }
        } catch (NumberFormatException e) {
            mensaje.append("• El precio por día debe ser un número decimal válido.\n");
            marcarError(txtPrecioDia);
        }

        if (cmbCategoria.getValue() == null || cmbSubtipo.getValue() == null) {
            mensaje.append("• Debe seleccionar una categoría y un tipo de bicicleta.\n");
        }

        if ("Eléctrica".equals(cmbCategoria.getValue())) {
            try {
                int autonomia = Integer.parseInt(txtAutonomia.getText().trim());
                if (autonomia <= 0 || autonomia > 300) {
                    mensaje.append("• La autonomía debe estar entre 1 y 300 km.\n");
                    marcarError(txtAutonomia);
                }
            } catch (NumberFormatException e) {
                mensaje.append("• La autonomía (km) debe ser un número entero válido.\n");
                marcarError(txtAutonomia);
            }

            try {
                double bateria = Double.parseDouble(txtBateriaWh.getText().trim());
                if (bateria <= 0 || bateria > 2000) {
                    mensaje.append("• La capacidad de batería debe ser mayor a 0 y máximo 2000 Wh.\n");
                    marcarError(txtBateriaWh);
                }
            } catch (NumberFormatException e) {
                mensaje.append("• La capacidad de batería (Wh) debe ser un número decimal válido.\n");
                marcarError(txtBateriaWh);
            }
        }

        return mensaje.toString();
    }
}