package cl.duoc.youride.controller;

import cl.duoc.youride.dao.PersistenciaException;
import cl.duoc.youride.model.Bicicleta;
import cl.duoc.youride.model.Cliente;
import cl.duoc.youride.model.EstadoEntrega;
import cl.duoc.youride.model.MedioTransporte;
import cl.duoc.youride.model.Scooter;
import cl.duoc.youride.model.ValidacionException;
import cl.duoc.youride.repository.YouRideRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.Locale;

public class FormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private CheckBox chkElectrico;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<Integer> cbGarantia;
    @FXML private ComboBox<EstadoEntrega> cbEstado;
    @FXML private ComboBox<Cliente> cbClientesExistentes;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private VBox boxBicicleta;
    @FXML private ComboBox<String> cbModeloBicicleta;
    @FXML private CheckBox chkForroRecambio;
    @FXML private VBox boxScooter;
    @FXML private CheckBox chkKitSeguridad;
    @FXML private CheckBox chkBotellaAgua;
    @FXML private Label lblResumenBase;
    @FXML private Label lblResumenElectrico;
    @FXML private Label lblResumenAccesorios;
    @FXML private Label lblPrecioFinal;

    private YouRideRepository repository;
    private MedioTransporte transporteEdicion;
    private boolean guardadoExitoso = false;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Bicicleta", "Scooter"));
        cbGarantia.setItems(FXCollections.observableArrayList(3, 6, 9, 12));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoEntrega.values()));
        cbModeloBicicleta.setItems(FXCollections.observableArrayList("Básico", "Pro"));

        cbTipo.setValue("Bicicleta");
        chkElectrico.setSelected(false);
        cbGarantia.setValue(6);
        cbEstado.setValue(EstadoEntrega.RESERVADA);
        cbModeloBicicleta.setValue("Básico");
        txtPrecioBase.setText("800000");

        actualizarCamposPorTipo("Bicicleta");
        actualizarResumenPrecio();

        // Actualizar formulario y recargo del 50% en tiempo real al seleccionar opciones
        cbTipo.valueProperty().addListener((obs, viejo, nuevo) -> {
            if (nuevo != null) {
                actualizarCamposPorTipo(nuevo);
                if (transporteEdicion == null) {
                    txtPrecioBase.setText("Bicicleta".equals(nuevo) ? "800000" : "600000");
                }
                actualizarResumenPrecio();
            }
        });

        chkElectrico.selectedProperty().addListener((obs, viejo, nuevo) -> actualizarResumenPrecio());
        txtPrecioBase.textProperty().addListener((obs, viejo, nuevo) -> actualizarResumenPrecio());
        cbModeloBicicleta.valueProperty().addListener((obs, viejo, nuevo) -> actualizarResumenPrecio());
        chkForroRecambio.selectedProperty().addListener((obs, viejo, nuevo) -> actualizarResumenPrecio());
        chkKitSeguridad.selectedProperty().addListener((obs, viejo, nuevo) -> actualizarResumenPrecio());
        chkBotellaAgua.selectedProperty().addListener((obs, viejo, nuevo) -> actualizarResumenPrecio());

        cbClientesExistentes.valueProperty().addListener((obs, viejo, seleccionado) -> {
            if (seleccionado != null) {
                txtRutCliente.setText(seleccionado.getRut());
                txtNombreCliente.setText(seleccionado.getNombre());
            }
        });
    }

    public void inicializarDatos(YouRideRepository repository, MedioTransporte editar) {
        this.repository = repository;
        this.transporteEdicion = editar;

        try {
            cbClientesExistentes.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los clientes existentes: " + e.getMessage());
        }

        if (editar != null) {
            lblTituloFormulario.setText("Editar Medio de Transporte (" + editar.getCodigo() + ")");
            txtCodigo.setText(editar.getCodigo());
            txtCodigo.setDisable(true);
            cbTipo.setValue(editar.getTipo());
            chkElectrico.setSelected("Eléctrico".equalsIgnoreCase(editar.getCondicion()));
            txtPrecioBase.setText(String.valueOf((int) editar.getPrecioBase()));
            cbGarantia.setValue(editar.getGarantiaMeses());
            cbEstado.setValue(editar.getEstado());
            txtRutCliente.setText(editar.getCliente().getRut());
            txtNombreCliente.setText(editar.getCliente().getNombre());

            if (editar instanceof Bicicleta) {
                Bicicleta bici = (Bicicleta) editar;
                cbModeloBicicleta.setValue(bici.getModelo());
                chkForroRecambio.setSelected(bici.isForroRecambio());
            } else if (editar instanceof Scooter) {
                Scooter scooter = (Scooter) editar;
                chkKitSeguridad.setSelected(scooter.isKitSeguridad());
                chkBotellaAgua.setSelected(scooter.isBotellaAgua());
            }
            actualizarResumenPrecio();
        } else {
            cbEstado.setDisable(true);
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esBicicleta = "Bicicleta".equalsIgnoreCase(tipo);
        boxBicicleta.setDisable(!esBicicleta);
        boxScooter.setDisable(esBicicleta);
    }

    private void actualizarResumenPrecio() {
        double precioBase = 0;
        String textoBase = (txtPrecioBase.getText() == null) ? "" : txtPrecioBase.getText().trim();
        if (!textoBase.isEmpty()) {
            try {
                precioBase = Double.parseDouble(textoBase);
            } catch (NumberFormatException e) {
                precioBase = 0;
            }
        }

        // Si el usuario marca la opcion Electrico, se suma un 50% al precio base
        double recargoElectrico = 0;
        if (chkElectrico.isSelected()) {
            recargoElectrico = precioBase * 0.50;
        }

        double montoAccesorios = 0;
        if ("Bicicleta".equalsIgnoreCase(cbTipo.getValue())) {
            if ("Pro".equalsIgnoreCase(cbModeloBicicleta.getValue())) {
                montoAccesorios += 100000;
            }
            if (chkForroRecambio.isSelected()) {
                montoAccesorios += 15000;
            }
        } else {
            if (chkKitSeguridad.isSelected()) {
                montoAccesorios += 40000;
            }
            if (chkBotellaAgua.isSelected()) {
                montoAccesorios += 10000;
            }
        }

        double totalFinal = precioBase + recargoElectrico + montoAccesorios;

        lblResumenBase.setText("Precio Base: " + formatoMoneda.format(precioBase));
        lblResumenElectrico.setText("Recargo Electrico (+50%): " + formatoMoneda.format(recargoElectrico));
        lblResumenAccesorios.setText("Modelo y Accesorios: " + formatoMoneda.format(montoAccesorios));
        lblPrecioFinal.setText("Precio Final a Pagar: " + formatoMoneda.format(totalFinal));
    }

    @FXML
    private void handleGuardar() {
        try {
            double precioBase;
            try {
                precioBase = Double.parseDouble(txtPrecioBase.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionException("El precio base debe ser un numero valido entre 600000 y 1500000.");
            }

            Cliente cliente = new Cliente(txtRutCliente.getText(), txtNombreCliente.getText());
            String codigo = txtCodigo.getText();
            String condicion = chkElectrico.isSelected() ? "Eléctrico" : "Tradicional";
            int garantia = cbGarantia.getValue();
            EstadoEntrega estado = cbEstado.getValue();

            MedioTransporte transporte;
            if ("Bicicleta".equalsIgnoreCase(cbTipo.getValue())) {
                transporte = new Bicicleta(
                        codigo, condicion, precioBase, garantia, estado, cliente,
                        cbModeloBicicleta.getValue(), chkForroRecambio.isSelected()
                );
            } else {
                transporte = new Scooter(
                        codigo, condicion, precioBase, garantia, estado, cliente,
                        chkKitSeguridad.isSelected(), chkBotellaAgua.isSelected()
                );
            }

            if (transporteEdicion == null) {
                repository.registrarTransporte(transporte);
            } else {
                repository.actualizarTransporte(transporte);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error de Validacion");
        alert.setHeaderText("Corrija los siguientes datos:");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
