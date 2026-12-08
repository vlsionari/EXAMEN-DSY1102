package cl.sellocraft.controladores;

import cl.sellocraft.excepciones.CodigoDuplicadoException;
import cl.sellocraft.excepciones.LimiteActivasExcedidoException;
import cl.sellocraft.excepciones.PersistenciaException;
import cl.sellocraft.modelos.*;
import cl.sellocraft.repositorio.SelloRepositorio;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ControladorFormulario {
    @FXML
    private Label lblTitulo, lblError;
    @FXML
    private TextField txtCodigo, txtDescripcion, txtCantidad;
    @FXML
    private ComboBox<EstadoSolicitud> cmbEstado;
    @FXML
    private ComboBox<Comprador> cmbComprador;
    @FXML
    private CheckBox chkNuevoComprador;
    @FXML
    private VBox boxNuevoComprador;
    @FXML
    private TextField txtCompCodigo, txtCompNombre, txtCompCorreo;
    @FXML
    private ComboBox<String> cmbTipo, cmbMaterial, cmbTamano, cmbTinta;
    @FXML
    private TextField txtCaracteres;

    private SelloRepositorio repository;
    private OrdenSello original;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("SelloManual", "SelloAutomatico");
        cmbMaterial.getItems().addAll("Goma", "Polimero");
        cmbTamano.getItems().addAll("pequeño", "Grande");
        cmbTinta.getItems().addAll("Negra", "Color");
        cmbEstado.getItems().addAll(EstadoSolicitud.values());

        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> ajustarCampos());
        chkNuevoComprador.setOnAction(e -> ajustarComprador());
        ajustarCampos();
        ajustarComprador();
    }

    private void ajustarCampos() {
        boolean manual = "SelloManual".equals(cmbTipo.getValue());
        boolean automatico = "SelloAutomatico".equals(cmbTipo.getValue());
        txtCaracteres.setDisable(!manual);
        cmbMaterial.setDisable(!manual);
        cmbTamano.setDisable(!automatico);
        cmbTinta.setDisable(!automatico);
    }

    private void ajustarComprador() {
        boolean nuevo = chkNuevoComprador.isSelected();
        cmbComprador.setDisable(nuevo);
        boxNuevoComprador.setDisable(!nuevo);
    }

    public void iniciar(SelloRepositorio repository, OrdenSello aEditar) {
        this.repository = repository;
        this.original = aEditar;
        try {
            cmbComprador.getItems().addAll(repository.listarCompradores());
        } catch (PersistenciaException e) {
            lblError.setText(e.getMessage());
        }

        if (aEditar == null) {
            lblTitulo.setText("Registrar solicitud");
            cmbEstado.setValue(EstadoSolicitud.PENDIENTE);
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar solicitud");
            precargar(aEditar);
        }
    }

    private void precargar(OrdenSello o) {
        txtCodigo.setText(o.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(o.getDescripcion());
        txtCantidad.setText(String.valueOf(o.getCantidadUnidades()));
        cmbEstado.setValue(o.getEstado());
        for (Comprador c : cmbComprador.getItems()) {
            if (c.getCodigo().equals(o.getComprador().getCodigo())) {
                cmbComprador.setValue(c);
            }
        }
        chkNuevoComprador.setDisable(true);
        cmbTipo.setDisable(true);
        if (o instanceof SelloManual m) {
            cmbTipo.setValue("SelloManual");
            txtCaracteres.setText(String.valueOf(m.getCaracteres()));
            cmbMaterial.setValue(m.getMaterial());
        } else {
            SelloAutomatico a = (SelloAutomatico) o;
            cmbTipo.setValue("SelloAutomatico");
            cmbTamano.setValue(a.getTamano());
            cmbTinta.setValue(a.getTinta());
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            OrdenSello orden = crearDesdeFormulario();
            if (original == null) {
                repository.registrar(orden, chkNuevoComprador.isSelected());
            } else {
                repository.actualizar(orden);
            }
            cerrar();
        } catch (NumberFormatException e) {
            lblError.setText("La cantidad y los caracteres deben ser números enteros.");
        } catch (IllegalArgumentException | CodigoDuplicadoException | LimiteActivasExcedidoException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alerta.setTitle("SelloCraft");
            alerta.setHeaderText("Error");
            alerta.getDialogPane().getStylesheets().add(getClass().getResource("/css/sellocraft.css").toExternalForm());
            alerta.getDialogPane().getStyleClass().add("dialogo");
            alerta.showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private OrdenSello crearDesdeFormulario() {
        Comprador comprador;
        if (chkNuevoComprador.isSelected()) {
            comprador = new Comprador(txtCompCodigo.getText(), txtCompNombre.getText(), txtCompCorreo.getText());
        } else {
            comprador = cmbComprador.getValue();
            if (comprador == null) {
                throw new IllegalArgumentException("Seleccione un comprador o registre uno nuevo.");
            }
        }

        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de sello.");
        }
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());

        OrdenSello orden;
        if (tipo.equals("SelloManual")) {
            int caracteres = Integer.parseInt(txtCaracteres.getText().trim());
            orden = new SelloManual(txtCodigo.getText(), txtDescripcion.getText(), cantidad,
                    comprador, caracteres, cmbMaterial.getValue());
        } else {
            orden = new SelloAutomatico(txtCodigo.getText(), txtDescripcion.getText(), cantidad,
                    comprador, cmbTamano.getValue(), cmbTinta.getValue());
        }
        orden.setEstado(cmbEstado.getValue());
        return orden;
    }

    private void cerrar() {
        Stage ventana = (Stage) lblError.getScene().getWindow();
        ventana.close();
    }
}
