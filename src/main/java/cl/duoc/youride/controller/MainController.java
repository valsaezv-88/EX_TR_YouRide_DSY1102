package cl.duoc.youride.controller;

import cl.duoc.youride.dao.ClienteDAOImpl;
import cl.duoc.youride.dao.MedioTransporteDAOImpl;
import cl.duoc.youride.dao.PersistenciaException;
import cl.duoc.youride.model.Bicicleta;
import cl.duoc.youride.model.Garantizable;
import cl.duoc.youride.model.MedioTransporte;
import cl.duoc.youride.model.Scooter;
import cl.duoc.youride.repository.YouRideRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<MedioTransporte> tablaTransportes;
    @FXML private TableColumn<MedioTransporte, String> colCodigo;
    @FXML private TableColumn<MedioTransporte, String> colTipo;
    @FXML private TableColumn<MedioTransporte, String> colCondicion;
    @FXML private TableColumn<MedioTransporte, String> colCliente;
    @FXML private TableColumn<MedioTransporte, String> colDetalle;
    @FXML private TableColumn<MedioTransporte, String> colGarantia;
    @FXML private TableColumn<MedioTransporte, String> colEstado;
    @FXML private TableColumn<MedioTransporte, String> colValorFinal;
    @FXML private Label lblTotalRegistros;
    @FXML private Label lblSumaValores;

    private final YouRideRepository repository;
    private final ObservableList<MedioTransporte> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<MedioTransporte> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    public MainController() {
        this.repository = new YouRideRepository(new MedioTransporteDAOImpl(), new ClienteDAOImpl());
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Bicicleta", "Scooter"));
        cbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaTransportes.setItems(listaFiltrada);

        // Actualizar tabla en tiempo real al escribir o cambiar tipo
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());

        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colCondicion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCondicion()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().toString()));
        colDetalle.setCellValueFactory(data -> {
            MedioTransporte m = data.getValue();
            if (m instanceof Bicicleta) {
                Bicicleta b = (Bicicleta) m;
                String extra = b.isForroRecambio() ? " + Forro" : "";
                return new SimpleStringProperty("Modelo " + b.getModelo() + extra);
            } else if (m instanceof Scooter) {
                Scooter s = (Scooter) m;
                String extraKit = s.isKitSeguridad() ? "Kit Seg. " : "";
                String extraBotella = s.isBotellaAgua() ? "+ Botella" : "";
                return new SimpleStringProperty(extraKit + extraBotella);
            }
            return new SimpleStringProperty("");
        });
        colGarantia.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGarantiaMeses() + " meses"));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));
        colValorFinal.setCellValueFactory(data -> new SimpleStringProperty(formatoMoneda.format(data.getValue().calcularPrecioFinal())));
    }

    private void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(repository.listarTransportes());
            aplicarFiltros();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();

        listaFiltrada.setPredicate(item -> {
            boolean coincideTipo = (tipoSeleccionado == null || "Todos".equals(tipoSeleccionado))
                    || item.getTipo().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || item.getCodigo().toLowerCase().contains(texto)
                    || item.getCliente().getRut().toLowerCase().contains(texto)
                    || item.getCliente().getNombre().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });

        actualizarIndicadores();
    }

    private void actualizarIndicadores() {
        int cantidad = listaFiltrada.size();
        double suma = 0;
        for (MedioTransporte item : listaFiltrada) {
            suma += item.calcularPrecioFinal();
        }
        lblTotalRegistros.setText("Registros visibles: " + cantidad);
        lblSumaValores.setText("Total acumulado: " + formatoMoneda.format(suma));
    }

    @FXML
    private void handleNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditar() {
        MedioTransporte seleccionado = tablaTransportes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Seleccione un medio de transporte de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleVerGarantia() {
        MedioTransporte seleccionado = tablaTransportes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Seleccione un registro para consultar su detalle de garantia.");
            return;
        }
        Garantizable garantizable = seleccionado;
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Garantia", garantizable.generarDetalleGarantia());
    }

    @FXML
    private void handleEliminar() {
        MedioTransporte seleccionado = tablaTransportes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Seleccione un medio de transporte de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminacion");
        confirmacion.setHeaderText("Eliminar el medio de transporte " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta accion eliminara el registro de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarTransporte(seleccionado.getCodigo());
                cargarDatosDesdeBD();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Registro eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(MedioTransporte transporteEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/youride/view/form-view.fxml"));
            Parent root = loader.load();

            FormController controller = loader.getController();
            controller.inicializarDatos(repository, transporteEditar);

            Stage stage = new Stage();
            stage.setTitle(transporteEditar == null ? "Nuevo Transporte - YouRide" : "Editar Transporte - YouRide");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
