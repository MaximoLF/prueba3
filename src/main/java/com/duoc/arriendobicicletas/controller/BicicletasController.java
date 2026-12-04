package com.duoc.arriendobicicletas.controller;

import com.duoc.arriendobicicletas.model.Bicicleta;
import com.duoc.arriendobicicletas.model.BicicletaMontana;
import com.duoc.arriendobicicletas.model.BicicletaRuta;
import com.duoc.arriendobicicletas.repository.BicicletasRepository;
import com.duoc.arriendobicicletas.repository.BicicletasRepositoryImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;

public class BicicletasController {
    private Bicicleta bicicletaSeleccionada = null;
    private final BicicletasRepository repo;

    public BicicletasController() {
        this.repo = new BicicletasRepositoryImpl();
    }

    @FXML private TextField txtDescripcion;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecioDia;
    @FXML private CheckBox chkUsada;
    @FXML private ComboBox<String> cmbCategoria;
    @FXML private ComboBox<String> cmbSubtipo;
    @FXML private CheckBox chkEspecial;
    @FXML private Label lblModo;
    @FXML private Button btnGuardar;
    @FXML public Button btnEliminar;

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
        cargarTabla();

        tableBicicletas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarBicicletaEnFormulario(seleccionado);
            }
        });
    }

    private void configurarFormulario() {
        cmbCategoria.setItems(FXCollections.observableArrayList("Montaña", "Ruta"));

        cmbCategoria.valueProperty().addListener((obs, anterior, actual) -> {
            if ("Montaña".equals(actual)) {
                cmbSubtipo.setItems(FXCollections.observableArrayList("Cross Country", "Enduro", "Downhill"));
                cmbSubtipo.getSelectionModel().selectFirst();
                chkEspecial.setText("¿Tiene suspensión?");
                chkEspecial.setSelected(false);
            } else if ("Ruta".equals(actual)) {
                cmbSubtipo.setItems(FXCollections.observableArrayList("Ruta", "Gravel", "Urbana"));
                cmbSubtipo.getSelectionModel().selectFirst();
                chkEspecial.setText("¿Es eléctrica?");
                chkEspecial.setSelected(false);
            }
        });
        cmbCategoria.getSelectionModel().selectFirst();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anioFabricacion"));
        colPrecioDia.setCellValueFactory(cellData -> {
            double precio = cellData.getValue().getPrecioDia();
            return new SimpleStringProperty(String.format("$%.0f", precio));
        });

        colUsada.setCellValueFactory(cellData -> {
            boolean usada = cellData.getValue().isUsada();
            return new SimpleStringProperty(usada ? "Sí (10% dcto)" : "No (Nueva)");
        });

        colDetalle.setCellValueFactory(cellData -> {
            Bicicleta b = cellData.getValue();
            if (b instanceof BicicletaMontana) {
                BicicletaMontana bm = (BicicletaMontana) b;
                return new SimpleStringProperty("Montaña - " + bm.getTipoMontana() + " (" + (bm.isTieneSuspension() ? "Con suspensión" : "Rígida") + ")");
            } else if (b instanceof BicicletaRuta) {
                BicicletaRuta br = (BicicletaRuta) b;
                return new SimpleStringProperty("Ruta - " + br.getTipoRuta() + " (" + (br.isEsElectrica() ? "Eléctrica" : "Convencional") + ")");
            }
            return new SimpleStringProperty("Otro");
        });

        colPrecioSemanal.setCellValueFactory(cellData -> {
            double semanal = cellData.getValue().getPrecioSemanal();
            return new SimpleStringProperty(String.format("$%.0f", semanal));
        });
    }

    private void cargarBicicletaEnFormulario(Bicicleta bici) {
        this.bicicletaSeleccionada = bici;
        txtDescripcion.setText(bici.getDescripcion());
        txtAnio.setText(String.valueOf(bici.getAnioFabricacion()));
        txtPrecioDia.setText(String.valueOf(bici.getPrecioDia()));
        chkUsada.setSelected(bici.isUsada());

        if (bici instanceof BicicletaMontana) {
            BicicletaMontana bm = (BicicletaMontana) bici;
            cmbCategoria.setValue("Montaña");
            cmbSubtipo.setValue(bm.getTipoMontana());
            chkEspecial.setSelected(bm.isTieneSuspension());
        } else if (bici instanceof BicicletaRuta) {
            BicicletaRuta br = (BicicletaRuta) bici;
            cmbCategoria.setValue("Ruta");
            cmbSubtipo.setValue(br.getTipoRuta());
            chkEspecial.setSelected(br.isEsElectrica());
        }

        cmbCategoria.setDisable(true);
        lblModo.setText("Modo: Editando ID #" + bici.getId());
        btnGuardar.setText("Actualizar Bicicleta");
        btnEliminar.setDisable(false);
    }

    @FXML
    public void guardarBicicleta() {
        String resultadoReglas = this.reglasDeNegocio();
        if (!resultadoReglas.equals("")) {
            mostrarAlerta("Error de validación", resultadoReglas);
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
            } else {
                biciGuardar = new BicicletaRuta(id, usada, descripcion, anio, precioDia, flagEspecial, subtipo);
            }

            if (bicicletaSeleccionada == null) {
                repo.crearBicicleta(biciGuardar);
            } else {
                Alert confirmarActualizar = new Alert(Alert.AlertType.CONFIRMATION);
                confirmarActualizar.setTitle("Confirmar actualización");
                confirmarActualizar.setHeaderText("¿Estás seguro de actualizar la bicicleta ID #" + id + "?");
                confirmarActualizar.setContentText("Se guardarán los cambios en la base de datos.");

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
            mostrarAlerta("Dato inválido", e.getMessage());
        } catch (Exception e) {
            mostrarAlerta("Error", "Ocurrió un problema al guardar: " + e.getMessage());
        }
    }

    @FXML
    public void limpiarFormulario() {
        bicicletaSeleccionada = null;
        txtDescripcion.clear();
        txtAnio.clear();
        txtPrecioDia.clear();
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
            tableBicicletas.setItems(FXCollections.observableArrayList(lista));
        } catch (Exception e) {
            mostrarAlerta("Sin conexión a Oracle", "No se pudo cargar la tabla: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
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

    private String reglasDeNegocio() {
        String mensaje = "";
        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            mensaje += "La descripción no puede estar vacía.\n";
        }

        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            if (anio < 1950 || anio > 2027) {
                mensaje += "El año debe estar entre 1950 y 2027.\n";
            }
        } catch (NumberFormatException e) {
            mensaje += "El año de fabricación debe ser un número entero válido.\n";
        }

        try {
            double precio = Double.parseDouble(txtPrecioDia.getText().trim());
            if (precio <= 0) {
                mensaje += "El precio por día debe ser mayor a 0.\n";
            }
        } catch (NumberFormatException e) {
            mensaje += "El precio por día debe ser un número decimal válido.\n";
        }

        if (cmbCategoria.getValue() == null || cmbSubtipo.getValue() == null) {
            mensaje += "Debe seleccionar una categoría y un tipo de bicicleta.\n";
        }

        return mensaje;
    }
}