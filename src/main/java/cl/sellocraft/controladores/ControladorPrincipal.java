package cl.sellocraft.controladores;

import cl.sellocraft.excepciones.PersistenciaException;
import cl.sellocraft.modelos.EstadoSolicitud;
import cl.sellocraft.modelos.OrdenSello;
import cl.sellocraft.modelos.SelloManual;
import cl.sellocraft.repositorio.SelloRepositorio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ControladorPrincipal {
    @FXML
    private TextField txtBusqueda;
    @FXML
    private TableView<OrdenSello> tablaOrdenes;
    @FXML
    private TableColumn<OrdenSello, String> colCodigo, colTipo, colComprador, colEstado, colValor;

    private final ObservableList<OrdenSello> ordenes = FXCollections.observableArrayList();
    private List<OrdenSello> todas = new ArrayList<>();
    private SelloRepositorio repository;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(nombreTipo(d.getValue())));
        colComprador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getComprador().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().toString()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty("$" + d.getValue().calcularValor()));
        tablaOrdenes.setItems(ordenes);

        txtBusqueda.textProperty().addListener((obs, anterior, actual) -> filtrar());

        colorearFilasPorEstado();
    }

    private String nombreTipo(OrdenSello orden) {
        if (orden instanceof SelloManual) {
            return "SelloManual";
        }
        return "SelloAutomatico";
    }

    private void colorearFilasPorEstado() {
        tablaOrdenes.setRowFactory(tabla -> new TableRow<OrdenSello>() {
            @Override
            protected void updateItem(OrdenSello orden, boolean vacia) {
                super.updateItem(orden, vacia);
                getStyleClass().removeAll("fila-pendiente", "fila-proceso", "fila-finalizada");
                if (!vacia && orden != null) {
                    if (orden.getEstado() == EstadoSolicitud.PENDIENTE) {
                        getStyleClass().add("fila-pendiente");
                    } else if (orden.getEstado() == EstadoSolicitud.EN_PROCESO) {
                        getStyleClass().add("fila-proceso");
                    } else {
                        getStyleClass().add("fila-finalizada");
                    }
                }
            }
        });
    }

    public void setRepository(SelloRepositorio repository) {
        this.repository = repository;
        cargar();
    }

    private void cargar() {
        try {
            todas = repository.listar();
            filtrar();
        } catch (PersistenciaException e) {
            mostrar(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    private void filtrar() {
        String texto = txtBusqueda.getText().trim().toLowerCase();
        ordenes.clear();
        for (OrdenSello o : todas) {
            boolean coincide = texto.isEmpty()
                    || o.getCodigo().toLowerCase().contains(texto)
                    || o.getComprador().getNombre().toLowerCase().contains(texto);
            if (coincide) {
                ordenes.add(o);
            }
        }
    }

    @FXML
    private void onRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrar(Alert.AlertType.INFORMATION, "Seleccione una solicitud de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenSello seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrar(Alert.AlertType.INFORMATION, "Seleccione una solicitud de la tabla para eliminarla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la solicitud " + seleccionada.getCodigo() + "?", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("SelloCraft");
        confirmacion.setHeaderText("Confirmar eliminación");
        estilizar(confirmacion);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getCodigo());
                cargar();
            } catch (PersistenciaException e) {
                mostrar(Alert.AlertType.ERROR, e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenSello aEditar) {
        try {
            // OJO: ajustar la ruta si el FXML del formulario se llama distinto
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/VistaFormulario.fxml"));
            Parent raiz = loader.load();

            ControladorFormulario formulario = loader.getController();
            formulario.iniciar(repository, aEditar);

            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "Registrar solicitud" : "Editar solicitud");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            cargar();
        } catch (IOException e) {
            mostrar(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void estilizar(Alert alerta) {
        DialogPane panel = alerta.getDialogPane();
        panel.getStylesheets().add(getClass().getResource("/css/sellocraft.css").toExternalForm());
        panel.getStyleClass().add("dialogo");
    }

    private void mostrar(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje);
        alerta.setTitle("SelloCraft");
        alerta.setHeaderText(tipo == Alert.AlertType.ERROR ? "Error" : "Aviso");
        estilizar(alerta);
        alerta.showAndWait();
    }
}